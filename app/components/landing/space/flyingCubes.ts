import * as THREE from "three";

/** Sizes and distances in pixels, speeds in pixels per second. */
const SIZE = { min: 4, max: 9 };
const SPEED = { min: 14, max: 34 };
/** How fast cubes leave the tree, and leave each other after they met. */
const LAUNCH = 170;
const BOUNCE = 2.2;
/** Cubes meet a little before they touch. */
const MEETING = 2.6;
/** Connected cubes gather at about this distance from each other. */
const REST = { min: 36, max: 78 };
/** How strongly a connection pulls, and at most, and how quickly its cubes take on one direction. */
const PULL = 1.6;
const MAX_PULL = 260;
const ALIGN = 1.4;
/** Cubes do not connect to more than this, so that clusters stay airy. */
const MAX_NEIGHBORS = 3;
const MAX_LINKS = 400;
/** The mouse's reach and push. */
const MOUSE_REACH = 110;
const MOUSE_PUSH = 1500;
const MAX_SPEED = 1100;
/** How quickly a cube gets back to its own speed, and how much it wanders. */
const CALM = 0.9;
const WANDER = 0.5;
/** How fast cubes at least leave the protected zone. */
const LEAVE = 70;
const GROW_SECONDS = 1.6;
/** How long a cube lives on average, and how long it takes to vanish. */
const LIFE = 75;
/** Cubes of a burst are faster, and vanish sooner. */
const BURST_LIFE = 14;
const BURST_LAUNCH = 4.5;
const BURST_PER_FRAME = 4;
const FADE_SECONDS = 2.5;
/** In front of the tree, so that cubes come off its front. */
const DEPTH = 26;

const LINK_COLOR = new THREE.Color(0x4f7a45);
const LINK_STRENGTH = 0.32;
/** Flying cubes are darker than where they come from. */
const SHADE = 0.4;
const ORIGIN = new THREE.Vector2();
const { clamp, randFloat, randFloatSpread, smoothstep } = THREE.MathUtils;

/** Where a cube comes from. */
export interface Source {
  position: THREE.Vector2;
  color: THREE.Color;
  size: number;
  /** Direction in which it leaves. */
  angle: number;
}

interface Cube extends Omit<Source, "angle"> {
  velocity: THREE.Vector2;
  /** Size it grows to, and its usual speed. */
  fullSize: number;
  speed: number;
  /** How many cubes it is connected to. */
  neighbors: number;
  age: number;
  life: number;
  spin: THREE.Vector3;
  turn: THREE.Vector3;
}

/** Two cubes that have met. */
interface Link {
  a: Cube;
  b: Cube;
  /** Length it wants to have. */
  rest: number;
}

/** 0 to 1: falls at the end of a cube's life. */
const presence = ({ age, life }: Cube) => clamp((life - age) / FADE_SECONDS, 0, 1);
const isAlive = ({ age, life }: Cube) => age < life;

/** Cubes that float around the window. Those that meet get connected, and float on as a cluster. */
export class FlyingCubes {
  readonly group = new THREE.Group();
  private cubes: Cube[] = [];
  private links: Link[] = [];
  private readonly mesh: THREE.InstancedMesh<THREE.BoxGeometry, THREE.MeshLambertMaterial>;
  private readonly lines: THREE.LineSegments<THREE.BufferGeometry, THREE.LineBasicMaterial>;
  private readonly places = new THREE.BufferAttribute(new Float32Array(MAX_LINKS * 6), 3);
  private readonly shades = new THREE.BufferAttribute(new Float32Array(MAX_LINKS * 8), 4);
  private readonly dummy = new THREE.Object3D();
  private readonly gap = new THREE.Vector2();
  private untilNext = 0;
  /** Cubes of a burst that still have to come. */
  private pending = 0;
  private burstSource?: () => Source | undefined;
  /** An ellipse that cubes bounce off. */
  zone?: { center: THREE.Vector2; radius: THREE.Vector2 };
  private halfWidth = 1;
  private halfHeight = 1;

  constructor(private readonly capacity: number) {
    this.mesh = new THREE.InstancedMesh(
      new THREE.BoxGeometry(1, 1, 1),
      new THREE.MeshLambertMaterial(),
      capacity
    );
    this.mesh.frustumCulled = false;
    this.mesh.count = 0;
    const geometry = new THREE.BufferGeometry();
    geometry.setAttribute("position", this.places);
    geometry.setAttribute("color", this.shades);
    this.lines = new THREE.LineSegments(
      geometry,
      new THREE.LineBasicMaterial({ vertexColors: true, transparent: true, depthWrite: false })
    );
    this.lines.frustumCulled = false;
    this.group.position.z = DEPTH;
    this.group.add(this.lines, this.mesh);
  }

  /** Lets a lot of cubes out at once. The oldest make room for them. */
  burst(amount: number, source: () => Source | undefined) {
    this.pending = amount;
    this.burstSource = source;
    const excess = Math.max(0, this.cubes.length + amount - this.capacity);
    for (const cube of this.cubes.slice(0, excess)) {
      cube.life = Math.min(cube.life, cube.age + randFloat(0, 0.3));
    }
  }

  resize(width: number, height: number) {
    this.halfWidth = width / 2;
    this.halfHeight = height / 2;
  }

  /**
   * New cubes keep coming at random intervals while old ones vanish, so that there are about
   * `count` of them. `next` says where a new one comes from.
   * `mouse` is in pixels from the window's middle.
   */
  advance(delta: number, count: number, next: () => Source | undefined, mouse?: THREE.Vector2) {
    this.untilNext -= delta;
    if (this.untilNext <= 0 && this.cubes.length < this.capacity) {
      this.untilNext = -Math.log(1 - Math.random()) * (LIFE / count);
      const source = next();
      if (source) this.launch(source);
    }
    for (let i = 0; i < BURST_PER_FRAME && this.pending > 0; i++) {
      this.pending--;
      const source = this.cubes.length < this.capacity ? this.burstSource?.() : undefined;
      if (source) this.launch(source, true);
    }
    for (const link of this.links) this.pull(link, delta);
    for (const cube of this.cubes) this.move(cube, delta, mouse);
    this.cubes = this.cubes.filter(isAlive);
    this.meet();
    this.draw();
  }

  private launch({ angle, ...source }: Source, isBurst = false) {
    this.cubes.push({
      ...source,
      color: source.color.clone().multiplyScalar(SHADE),
      velocity: new THREE.Vector2(Math.cos(angle), Math.sin(angle)).multiplyScalar(
        LAUNCH * randFloat(0.5, 1.2) * (isBurst ? BURST_LAUNCH : 1)
      ),
      fullSize: randFloat(SIZE.min, SIZE.max),
      speed: randFloat(SPEED.min, SPEED.max),
      neighbors: 0,
      age: 0,
      life: (isBurst ? BURST_LIFE : LIFE) * randFloat(0.7, 1.3),
      spin: new THREE.Vector3(randFloatSpread(1), randFloatSpread(1), randFloatSpread(0.6)),
      turn: new THREE.Vector3(),
    });
  }

  private move(cube: Cube, delta: number, mouse?: THREE.Vector2) {
    const { position, velocity, speed, fullSize } = cube;
    cube.age += delta;
    velocity.rotateAround(ORIGIN, randFloatSpread(2) * WANDER * Math.sqrt(delta));
    if (mouse) {
      this.gap.subVectors(position, mouse);
      const distance = Math.max(this.gap.length(), 0.01);
      const push = Math.max(0, 1 - distance / MOUSE_REACH) * MOUSE_PUSH;
      velocity.addScaledVector(this.gap, (push * delta) / distance);
    }
    this.avoidZone(cube);
    const now = Math.max(velocity.length(), 0.01);
    const calmed = now + (speed - now) * (1 - Math.exp(-CALM * delta));
    velocity.multiplyScalar(Math.min(calmed, MAX_SPEED) / now);
    position.addScaledVector(velocity, delta);
    cube.turn.addScaledVector(cube.spin, delta * (0.4 + calmed / 90));

    // The window's edges send it back.
    const x = this.halfWidth - fullSize;
    const y = this.halfHeight - fullSize;
    if (Math.abs(position.x) > x) velocity.x = -Math.sign(position.x) * Math.abs(velocity.x);
    if (Math.abs(position.y) > y) velocity.y = -Math.sign(position.y) * Math.abs(velocity.y);
    // Cubes may fly in from outside, but none gets lost there when the window becomes smaller.
    const outside = 60;
    position.set(
      clamp(position.x, -x - outside, x + outside),
      clamp(position.y, -y - outside, y + outside)
    );
  }

  private avoidZone({ position, velocity }: Cube) {
    if (!this.zone) return;
    const { center, radius } = this.zone;
    const { gap } = this;
    gap.subVectors(position, center).divide(radius);
    if (gap.lengthSq() > 1) return;
    const outwards = gap.divide(radius).normalize();
    const speed = velocity.dot(outwards);
    if (speed < LEAVE) velocity.addScaledVector(outwards, Math.max(LEAVE, -speed) - speed);
  }

  private meet() {
    const { cubes, gap } = this;
    for (let i = 0; i < cubes.length; i++) {
      const a = cubes[i];
      if (a.age < GROW_SECONDS) continue;
      for (let j = 0; j < i; j++) {
        const b = cubes[j];
        if (b.age < GROW_SECONDS) continue;
        gap.subVectors(a.position, b.position);
        const near = ((a.fullSize + b.fullSize) / 2) * MEETING;
        if (gap.lengthSq() > near * near) continue;
        const approach =
          (a.velocity.x - b.velocity.x) * gap.x + (a.velocity.y - b.velocity.y) * gap.y;
        if (approach >= 0) continue;
        const away = Math.atan2(gap.y, gap.x);
        this.send(a, away);
        this.send(b, away + Math.PI);
        this.connect(a, b);
      }
    }
    this.links = this.links.filter(({ a, b }) => {
      if (isAlive(a) && isAlive(b)) return true;
      a.neighbors--;
      b.neighbors--;
      return false;
    });
  }

  private connect(a: Cube, b: Cube) {
    if (a.neighbors >= MAX_NEIGHBORS || b.neighbors >= MAX_NEIGHBORS) return;
    const isLinked = this.links.some(
      (link) => (link.a === a && link.b === b) || (link.a === b && link.b === a)
    );
    if (isLinked || this.links.length >= MAX_LINKS) return;
    this.links.push({ a, b, rest: randFloat(REST.min, REST.max) });
    a.neighbors++;
    b.neighbors++;
  }

  /** Brings two connected cubes to their distance, and lets them fly the same way. */
  private pull({ a, b, rest }: Link, delta: number) {
    const { gap } = this;
    gap.subVectors(b.position, a.position);
    const distance = Math.max(gap.length(), 0.01);
    const force = clamp((distance - rest) * PULL, -MAX_PULL, MAX_PULL);
    gap.multiplyScalar((force * delta) / distance);
    a.velocity.add(gap);
    b.velocity.sub(gap);
    gap.subVectors(b.velocity, a.velocity).multiplyScalar(Math.min(0.5, (ALIGN * delta) / 2));
    a.velocity.add(gap);
    b.velocity.sub(gap);
  }

  private send({ velocity, speed }: Cube, towards: number) {
    const angle = towards + randFloatSpread(1.6);
    velocity.set(Math.cos(angle), Math.sin(angle)).multiplyScalar(speed * BOUNCE);
  }

  private draw() {
    const { dummy, mesh, links, places, shades, lines } = this;
    mesh.count = this.cubes.length;
    this.cubes.forEach((cube, i) => {
      const { position, turn, size, fullSize, color } = cube;
      const grown = smoothstep(cube.age, 0, GROW_SECONDS);
      dummy.position.set(position.x, position.y, 0);
      dummy.rotation.set(turn.x, turn.y, turn.z);
      dummy.scale.setScalar((size + (fullSize - size) * grown) * presence(cube));
      dummy.updateMatrix();
      mesh.setMatrixAt(i, dummy.matrix);
      mesh.setColorAt(i, color);
    });
    mesh.instanceMatrix.needsUpdate = true;
    if (mesh.instanceColor) mesh.instanceColor.needsUpdate = true;

    links.forEach(({ a, b }, i) => {
      const alpha = LINK_STRENGTH * presence(a) * presence(b);
      [a, b].forEach(({ position }, end) => {
        places.setXYZ(i * 2 + end, position.x, position.y, 0);
        shades.setXYZW(i * 2 + end, LINK_COLOR.r, LINK_COLOR.g, LINK_COLOR.b, alpha);
      });
    });
    places.needsUpdate = shades.needsUpdate = true;
    lines.geometry.setDrawRange(0, links.length * 2);
  }

  dispose() {
    for (const { geometry, material } of [this.mesh, this.lines]) {
      geometry.dispose();
      material.dispose();
    }
    this.mesh.dispose();
  }
}
