import * as THREE from "three";

interface Pixel {
  x: number;
  y: number;
  color: THREE.Color;
  /** Seconds before this pixel starts to appear. */
  delay: number;
}

const CUBE_SIZE = 0.9;
const GROW_SECONDS = 2;
const APPEAR_SECONDS = 0.5;
const RETURN_SPEED = 7;
/** Pointer reach and push, as a share of the picture's width. */
const REACH = 0.11;
const PUSH = 0.05;
const OPAQUE = 128;
const FULLY_GROWN = GROW_SECONDS + APPEAR_SECONDS + 1;
/** Offsets below this, in pixels of the picture, count as back home. */
const AT_HOME = 0.005;
/** An impact: its reach as a share of the picture's width, how fast it throws cubes and shakes the rest, in pixels per second. */
const IMPACT_REACH = 0.24;
const THROW = 430;
const SHOCK = 9;
/** How thrown cubes come back: a soft spring, and what slows them down. */
const SPRING = 15;
const DRAG = 4.2;

const { PI } = Math;
/** The ends of the branches in the picture: column, row, and the direction they point in. */
const TIPS = [
  [32, 0, PI / 2],
  [54, 1, PI / 2],
  [76, 2, PI / 2],
  [90, 16, PI / 2],
  [70, 16, PI / 2],
  [2, 30, PI],
  [0, 54, PI],
  [17, 71, -PI / 2],
  [108, 34, 0],
  [110, 54, 0],
  [94, 69, -PI / 2],
];

const easeOutBack = (t: number) => 1 + 2.7 * (t - 1) ** 3 + 1.7 * (t - 1) ** 2;

function readPixels(image: HTMLImageElement): Pixel[] {
  const { width, height } = image;
  const canvas = document.createElement("canvas");
  canvas.width = width;
  canvas.height = height;
  const context = canvas.getContext("2d");
  if (!context) return [];
  context.drawImage(image, 0, 0);
  const { data } = context.getImageData(0, 0, width, height);

  // The picture grows from the middle of its bottom edge, like a tree from its trunk.
  const farthest = Math.hypot(width / 2, height);
  const pixels: Pixel[] = [];
  for (let row = 0; row < height; row++) {
    for (let column = 0; column < width; column++) {
      const i = (row * width + column) * 4;
      if (data[i + 3] < OPAQUE) continue;
      const x = column - (width - 1) / 2;
      pixels.push({
        x,
        y: (height - 1) / 2 - row,
        color: new THREE.Color().setRGB(
          data[i] / 255,
          data[i + 1] / 255,
          data[i + 2] / 255,
          THREE.SRGBColorSpace
        ),
        delay: (Math.hypot(x, height - row) / farthest) * GROW_SECONDS + Math.random() * 0.15,
      });
    }
  }
  return pixels;
}

/** The logo tree, built from one small cube per pixel. The cubes part around the pointer. */
export class CubeTree {
  /** The tree stands on the ground at the group's position. */
  readonly group = new THREE.Group();
  private readonly pixels: Pixel[];
  private readonly cubes: THREE.InstancedMesh<THREE.BoxGeometry, THREE.MeshLambertMaterial>;
  private readonly tips: { x: number; y: number; color: THREE.Color; angle: number }[];
  private readonly offsets: Float32Array;
  private readonly picture = new THREE.Group();
  private readonly reach: number;
  private readonly push: number;
  private readonly cube = new THREE.Object3D();
  private readonly pointer = new THREE.Vector3();
  private readonly plane = new THREE.Plane(new THREE.Vector3(0, 0, 1));
  private age = 0;
  private isResting = false;
  /** How far an impact has thrown each cube, and how fast it moves. */
  private readonly thrown: Float32Array;
  private readonly speeds: Float32Array;
  private isThrown = false;

  constructor(image: HTMLImageElement, height: number) {
    this.pixels = readPixels(image);
    this.tips = TIPS.map(([column, row, angle]) => {
      const x = column - (image.width - 1) / 2;
      const y = (image.height - 1) / 2 - row;
      const pixel = this.pixels.find((p) => p.x === x && p.y === y);
      return { x, y, color: pixel?.color ?? new THREE.Color(0xd7e0c5), angle };
    });
    this.offsets = new Float32Array(this.pixels.length * 3);
    this.thrown = new Float32Array(this.pixels.length * 3);
    this.speeds = new Float32Array(this.pixels.length * 3);
    this.reach = image.width * REACH;
    this.push = image.width * PUSH;
    this.cubes = new THREE.InstancedMesh(
      new THREE.BoxGeometry(CUBE_SIZE, CUBE_SIZE, CUBE_SIZE),
      new THREE.MeshLambertMaterial(),
      this.pixels.length
    );
    this.cubes.frustumCulled = false;
    this.pixels.forEach(({ color }, index) => this.cubes.setColorAt(index, color));

    const lowest = Math.min(...this.pixels.map(({ y }) => y)) - 0.5;
    const scale = height / image.height;
    this.picture.scale.setScalar(scale);
    this.picture.position.y = -lowest * scale;
    this.picture.add(this.cubes);
    this.group.add(this.picture);
  }

  /** Something hits the tree where the line of sight meets it: cubes there are thrown away, and come back. */
  impact(ray: THREE.Ray) {
    this.plane.constant = -this.group.position.z;
    const point = ray.intersectPlane(this.plane, new THREE.Vector3());
    if (!point) return;
    this.picture.worldToLocal(point);
    const reach = this.reach * (IMPACT_REACH / REACH);
    this.pixels.forEach(({ x, y }, index) => {
      const dx = x - point.x;
      const dy = y - point.y;
      const distance = Math.max(Math.hypot(dx, dy), 0.5);
      const near = Math.max(0, 1 - distance / reach) ** 1.4;
      const speed = near * THROW * (0.35 + Math.random() * 0.95) + SHOCK * Math.random();
      const angle = Math.atan2(dy, dx) + (Math.random() - 0.5) * 0.9;
      const o = index * 3;
      this.speeds[o] += Math.cos(angle) * speed;
      this.speeds[o + 1] += Math.sin(angle) * speed;
      this.speeds[o + 2] += near * THROW * Math.random() * 0.8;
    });
    this.isThrown = true;
  }

  /** Returns how far one coordinate of a thrown cube is from home. */
  private fly(i: number, delta: number): number {
    const { thrown, speeds } = this;
    speeds[i] -= (SPRING * thrown[i] + DRAG * speeds[i]) * delta;
    thrown[i] += speeds[i] * delta;
    return Math.abs(thrown[i]) + Math.abs(speeds[i]);
  }

  /** The end of a random branch, in the group's units, and the direction it points in. */
  randomTip() {
    const { picture, tips } = this;
    const { x, y, color, angle } = tips[Math.floor(Math.random() * tips.length)];
    const scale = picture.scale.x;
    return { x: x * scale, y: y * scale + picture.position.y, color, angle };
  }

  /** Distance between two cubes, in the group's units. */
  get pitch() {
    return this.picture.scale.x;
  }

  /** `ray` is the pointer's line of sight, if there is a pointer. */
  advance(delta: number, ray?: THREE.Ray) {
    const wasGrown = this.age > FULLY_GROWN;
    this.age += delta;
    if (wasGrown && this.isResting && !ray && !this.isThrown) return;

    if (this.isThrown) {
      const step = Math.min(delta, 0.04);
      let away = 0;
      for (let i = 0; i < this.thrown.length; i++) away = Math.max(away, this.fly(i, step));
      this.isThrown = away > AT_HOME;
    }

    let isPushed = false;
    if (ray) {
      this.plane.constant = -this.group.position.z;
      isPushed = ray.intersectPlane(this.plane, this.pointer) !== null;
      if (isPushed) this.picture.worldToLocal(this.pointer);
    }
    const returnEase = 1 - Math.exp(-RETURN_SPEED * delta);
    let farthest = 0;
    for (let index = 0; index < this.pixels.length; index++) {
      farthest = Math.max(farthest, this.placeCube(index, returnEase, isPushed));
    }
    this.isResting = farthest < AT_HOME;
    this.cubes.instanceMatrix.needsUpdate = true;
  }

  /** Returns how far the cube is from home. */
  private placeCube(index: number, returnEase: number, isPushed: boolean): number {
    const { offsets, cube, pointer, reach, push } = this;
    const { x, y, delay } = this.pixels[index];
    const dx = x - pointer.x;
    const dy = y - pointer.y;
    const distance = Math.hypot(dx, dy);
    const force = isPushed && distance < reach ? (1 - distance / reach) ** 2 * push : 0;
    const away = force / Math.max(distance, 0.001);

    const o = index * 3;
    offsets[o] += (dx * away - offsets[o]) * returnEase;
    offsets[o + 1] += (dy * away - offsets[o + 1]) * returnEase;
    offsets[o + 2] += (force * 2 - offsets[o + 2]) * returnEase;

    const appeared = THREE.MathUtils.clamp((this.age - delay) / APPEAR_SECONDS, 0, 1);
    const size = appeared === 0 ? 0 : easeOutBack(appeared);
    const { thrown } = this;
    const right = offsets[o] + thrown[o];
    const up = offsets[o + 1] + thrown[o + 1];
    cube.position.set(x + right, y + up, offsets[o + 2] + thrown[o + 2]);
    cube.rotation.set(up * 0.15, right * 0.15, 0);
    cube.scale.setScalar(size);

    cube.updateMatrix();
    this.cubes.setMatrixAt(index, cube.matrix);
    return Math.abs(offsets[o + 2]);
  }

  /** The tree's box in its group's units. */
  get bounds() {
    const { picture, pixels } = this;
    const scale = picture.scale.x;
    const xs = pixels.map(({ x }) => x * scale);
    const ys = pixels.map(({ y }) => y * scale + picture.position.y);
    return new THREE.Box2(
      new THREE.Vector2(Math.min(...xs) - scale / 2, Math.min(...ys) - scale / 2),
      new THREE.Vector2(Math.max(...xs) + scale / 2, Math.max(...ys) + scale / 2)
    );
  }

  dispose() {
    this.cubes.geometry.dispose();
    this.cubes.material.dispose();
    this.cubes.dispose();
  }
}
