import * as THREE from "three";
import { Wind } from "./wind";

export interface CloudImages {
  image: HTMLImageElement;
  /** Brightness is nearness. */
  depth: HTMLImageElement;
  /** Dark fur gets more and brighter points, so its details stay readable. */
  isDark?: boolean;
  /** More points, for pictures with soft contrasts. */
  isFine?: boolean;
}

/** Space around the picture, so drifting and turned points are not cut off. */
const MARGIN = 1.12;
/** Distance from the deepest to the nearest point, as a share of the picture's width. */
const RELIEF = 0.3;
/** Smallest gap between two points, as a share of the picture's width. */
const SPACING = 1 / 156;
const FINE_SPACING = 1 / 206;
/** Share of an S-curve, which tells light from dark fur more clearly, and the brightness after it. */
const DARK_CONTRAST = 0.2;
const DARK_GAIN = 1.35;
/** Always drawn at double size, because the tiny balls would flicker and turn to noise otherwise. */
const PIXEL_RATIO = 2;
/** Tries per point. More tries fill the picture more evenly. */
const TRIES = 12;
/** The turntable. Positions and sizes are shares of the front portrait's width. */
const TABLE_RADIUS = 0.72;
const BACK_SCALE = 0.36;
const BACK_BRIGHTNESS = 0.5;
const BACK_RISE = 0.1;
/** Portraits farther back than this are hidden behind the front one. */
const HIDDEN_BEHIND = -0.6;
const TABLE_SPEED = 5;
const TURN = 0.12;
const TURN_SPEED = 0.5;
/** Radius of the gust around the pointer, as a share of the picture's width. */
const GUST_RADIUS = 0.05;

const vertexShader = /* glsl */ `
  const vec3 BACKGROUND = vec3(0.039, 0.067, 0.035);
  attribute vec3 tint;
  attribute vec4 seed;
  attribute vec3 blown;
  uniform float time;
  uniform float pixelsPerUnit;
  uniform float size;
  uniform float gap;
  uniform float brightness;
  uniform float contrast;
  uniform float gain;
  varying vec3 vTint;

  void main() {
    // Gather: every point starts in a loose cloud and settles into the portrait.
    float gathered = clamp((time - seed.w * 0.9) / 1.8, 0.0, 1.0);
    gathered = 1.0 - pow(1.0 - gathered, 3.0);

    // Nearly still in the middle, so the face keeps its shape; looser towards the hair.
    float looseness = smoothstep(0.28, 0.5, length(position.xy) / size);
    float drift = size * (0.0004 + 0.022 * looseness * looseness * seed.z * seed.z);
    vec3 home = position + sin(time * (0.4 + seed.xyz * 0.5) + seed.yzx * 6.28) * drift;
    vec3 cloud = home * 1.1 + (seed.xyz - 0.5) * size * 0.3;

    vec3 clear = mix(tint, tint * tint * (3.0 - 2.0 * tint), contrast);
    vTint = mix(BACKGROUND, min(clear * gain, 1.0), brightness);
    vec4 place = modelViewMatrix * vec4(mix(cloud, home, gathered), 1.0);
    place.xy += vec2(blown.x, -blown.y);
    gl_Position = projectionMatrix * place;
    gl_PointSize = (0.86 + seed.x * 0.14) * gap * pixelsPerUnit;
  }
`;

// Each point is drawn as a tiny ball, lit from the upper left.
const fragmentShader = /* glsl */ `
  varying vec3 vTint;

  void main() {
    vec2 p = gl_PointCoord * 2.0 - 1.0;
    float r2 = dot(p, p);
    if (r2 > 1.0) discard;
    float light = dot(vec3(p, sqrt(1.0 - r2)), normalize(vec3(-0.5, -0.6, 0.8)));
    gl_FragColor = vec4(vTint * (0.62 + 0.5 * max(light, 0.0)), 1.0);
  }
`;

function readPixels(image: HTMLImageElement): Uint8ClampedArray {
  const canvas = document.createElement("canvas");
  canvas.width = image.width;
  canvas.height = image.height;
  const context = canvas.getContext("2d");
  if (!context) throw new Error("No 2D canvas available");
  context.drawImage(image, 0, 0);
  return context.getImageData(0, 0, image.width, image.height).data;
}

/** Random spots that keep their distance from each other, so every point stays visible on its own. */
function scatter(width: number, height: number, gap: number): [number, number][] {
  const columns = Math.ceil(width / gap);
  const rows = Math.ceil(height / gap);
  const cells: ([number, number] | undefined)[] = new Array(columns * rows);
  const spots: [number, number][] = [];

  const isFree = (x: number, y: number) => {
    const column = Math.floor(x / gap);
    const row = Math.floor(y / gap);
    for (let r = Math.max(0, row - 1); r <= Math.min(rows - 1, row + 1); r++) {
      for (let c = Math.max(0, column - 1); c <= Math.min(columns - 1, column + 1); c++) {
        const spot = cells[r * columns + c];
        if (spot && Math.hypot(spot[0] - x, spot[1] - y) < gap) return false;
      }
    }
    return true;
  };

  for (let i = 0; i < columns * rows * TRIES; i++) {
    const x = Math.random() * width;
    const y = Math.random() * height;
    if (!isFree(x, y)) continue;
    const spot: [number, number] = [x, y];
    cells[Math.floor(y / gap) * columns + Math.floor(x / gap)] = spot;
    spots.push(spot);
  }
  return spots;
}

/** Scatters points over the image. Alpha is the chance that one exists, the depth image moves it forward. */
function createGeometry({ image, depth }: CloudImages, spacing: number) {
  const { width, height } = image;
  const colors = readPixels(image);
  const depths = readPixels(depth);
  const positions: number[] = [];
  const tints: number[] = [];
  const seeds: number[] = [];

  for (const [x, y] of scatter(width, height, width * spacing)) {
    const i = (Math.floor(y) * width + Math.floor(x)) * 4;
    if (colors[i + 3] / 255 <= Math.random()) continue;

    const z = (depths[i] / 255 - 0.5) * RELIEF * width;
    positions.push(x - width / 2, height / 2 - y, z);
    tints.push(colors[i] / 255, colors[i + 1] / 255, colors[i + 2] / 255);
    seeds.push(Math.random(), Math.random(), Math.random(), Math.random());
  }

  return new THREE.BufferGeometry()
    .setAttribute("position", new THREE.Float32BufferAttribute(positions, 3))
    .setAttribute("tint", new THREE.Float32BufferAttribute(tints, 3))
    .setAttribute("seed", new THREE.Float32BufferAttribute(seeds, 4));
}

/** One portrait of the turntable: a cloud of points with its own air. */
class Cloud {
  readonly points: THREE.Points<THREE.BufferGeometry, THREE.ShaderMaterial>;
  private readonly wind: Wind;
  private readonly homes: ArrayLike<number>;
  private readonly count: number;
  private readonly homeX: Float32Array;
  private readonly homeY: Float32Array;
  private readonly blown: THREE.BufferAttribute;
  private readonly width: number;

  constructor(images: CloudImages) {
    this.width = images.image.width;
    const { isDark, isFine } = images;
    const spacing = isDark || isFine ? FINE_SPACING : SPACING;
    const geometry = createGeometry(images, spacing);
    const { array, count } = geometry.getAttribute("position");
    this.homes = array;
    this.count = count;
    this.homeX = new Float32Array(count);
    this.homeY = new Float32Array(count);
    const offsets = new Float32Array(count * 3);
    this.wind = new Wind(offsets);
    this.blown = new THREE.BufferAttribute(offsets, 3).setUsage(THREE.DynamicDrawUsage);
    geometry.setAttribute("blown", this.blown);

    const uniforms = {
      time: { value: 0 },
      pixelsPerUnit: { value: 1 },
      size: { value: this.width },
      gap: { value: this.width * spacing },
      contrast: { value: isDark ? DARK_CONTRAST : 0 },
      gain: { value: isDark ? DARK_GAIN : 1 },
      brightness: { value: 1 },
    };
    this.points = new THREE.Points(
      geometry,
      new THREE.ShaderMaterial({ uniforms, vertexShader, fragmentShader })
    );
    this.points.frustumCulled = false;
  }

  /** Puts the cloud at its place. `size` is the portrait's width in CSS pixels. */
  place(x: number, y: number, z: number, size: number, brightness: number, pixelRatio: number) {
    const scale = size / (this.width * MARGIN);
    const { uniforms } = this.points.material;
    this.points.position.set(x, y, z);
    this.points.scale.setScalar(scale);
    uniforms.pixelsPerUnit.value = scale * pixelRatio;
    uniforms.brightness.value = brightness;
  }

  resizeAir(screenWidth: number, screenHeight: number, size: number) {
    this.wind.resize(screenWidth, screenHeight, size * GUST_RADIUS);
  }

  age(delta: number) {
    const { time } = this.points.material.uniforms;
    time.value += delta;
    this.points.rotation.y = Math.sin(time.value * TURN_SPEED) * TURN;
  }

  blow(delta: number) {
    const { homes, homeX, homeY, points } = this;
    const scale = points.scale.x;
    const cos = Math.cos(points.rotation.y) * scale;
    const sin = Math.sin(points.rotation.y) * scale;
    for (let index = 0; index < this.count; index++) {
      homeX[index] = points.position.x + homes[index * 3] * cos + homes[index * 3 + 2] * sin;
      homeY[index] = -points.position.y - homes[index * 3 + 1] * scale;
    }
    this.wind.advance(delta, homeX, homeY);
    this.blown.needsUpdate = true;
  }

  pointerMoved(x: number, y: number) {
    this.wind.pointerMoved(x, y);
  }

  pointerLeft() {
    this.wind.pointerLeft();
  }

  /** Puts every point back in its place at once. */
  settle() {
    this.wind.reset();
    this.blown.needsUpdate = true;
  }

  /** Lets the points gather again from a loose cloud. */
  restart() {
    this.settle();
    this.points.material.uniforms.time.value = 0;
  }

  dispose() {
    this.points.geometry.dispose();
    this.points.material.dispose();
  }
}

export interface Roster {
  select(index: number): void;
  dispose(): void;
}

/**
 * A turntable of portraits. Each one is a 3D cloud of small balls; the front one drifts in the
 * wind of the pointer, anywhere in `area`. `loaders` are called one by one, the selected portrait first.
 */
export async function mountRoster(
  container: HTMLElement,
  area: HTMLElement,
  loaders: (() => Promise<CloudImages>)[],
  selected: number,
  onReady: () => void,
  signal: AbortSignal
): Promise<Roster | undefined> {
  const clouds: (Cloud | undefined)[] = loaders.map(() => undefined);
  const first = await loaders[selected]();
  if (signal.aborted) return undefined;

  const renderer = new THREE.WebGLRenderer({ alpha: true });
  renderer.outputColorSpace = THREE.LinearSRGBColorSpace;
  renderer.setPixelRatio(PIXEL_RATIO);
  const canvas = renderer.domElement;
  Object.assign(canvas.style, { position: "absolute", pointerEvents: "none" });
  container.appendChild(canvas);

  const scene = new THREE.Scene();
  // Orthographic: no perspective, so the proportions of the pictures stay exact. One unit is one CSS pixel.
  const camera = new THREE.OrthographicCamera();
  const clock = new THREE.Clock();
  const center = new THREE.Vector2();
  let stageWidth = 1;
  let screenWidth = 1;
  let screenHeight = 1;
  let front = selected;
  /** Where the table stands and where it turns to, in portraits. Not wrapped, so it takes the short way. */
  let position = selected;
  let target = selected;

  const placeClouds = () => {
    const radius = Math.min(stageWidth * TABLE_RADIUS, screenWidth * 0.4);
    const isSettled = Math.abs(target - position) < 0.02;
    clouds.forEach((cloud, index) => {
      if (!cloud) return;
      const angle = ((index - position) / clouds.length) * Math.PI * 2;
      const nearness = Math.cos(angle);
      // Cubed, so portraits shrink quickly once they leave the front.
      const share = ((nearness + 1) / 2) ** 3;
      cloud.points.visible = nearness > HIDDEN_BEHIND;
      cloud.place(
        center.x + Math.sin(angle) * radius,
        center.y + (1 - share) * stageWidth * BACK_RISE,
        nearness * stageWidth,
        stageWidth * (BACK_SCALE + (1 - BACK_SCALE) * share),
        BACK_BRIGHTNESS + (1 - BACK_BRIGHTNESS) * share,
        renderer.getPixelRatio()
      );
    });
    return isSettled;
  };

  /** Spreads the canvas over the area, with the table at its place in it. */
  const layOut = () => {
    const bounds = container.getBoundingClientRect();
    const origin = area.getBoundingClientRect();
    const left = bounds.left - origin.left;
    const top = bounds.top - origin.top;
    screenWidth = area.clientWidth;
    screenHeight = area.clientHeight;
    stageWidth = bounds.width;

    canvas.style.left = `${-left}px`;
    canvas.style.top = `${-top}px`;
    renderer.setSize(screenWidth, screenHeight);
    camera.left = -screenWidth / 2;
    camera.right = screenWidth / 2;
    camera.top = screenHeight / 2;
    camera.bottom = -screenHeight / 2;
    camera.near = -stageWidth * 4;
    camera.far = stageWidth * 4;
    camera.updateProjectionMatrix();
    center.set(
      left + bounds.width / 2 - screenWidth / 2,
      screenHeight / 2 - top - bounds.height / 2
    );
    clouds.forEach((cloud) => cloud?.resizeAir(screenWidth, screenHeight, stageWidth));
    placeClouds();
  };

  const addCloud = (index: number, images: CloudImages) => {
    const cloud = new Cloud(images);
    cloud.resizeAir(screenWidth, screenHeight, stageWidth);
    clouds[index] = cloud;
    scene.add(cloud.points);
  };

  const renderFrame = () => {
    const delta = Math.min(clock.getDelta(), 0.1);
    position += (target - position) * (1 - Math.exp(-TABLE_SPEED * delta));
    const isSettled = placeClouds();
    clouds.forEach((cloud) => cloud?.age(delta));
    if (isSettled) clouds[front]?.blow(delta);
    renderer.render(scene, camera);
  };

  /** Runs while visible. Out of sight, the portraits are put together again. */
  const showOrRest = ([entry]: IntersectionObserverEntry[]) => {
    renderer.setAnimationLoop(entry.isIntersecting ? renderFrame : null);
    if (!entry.isIntersecting) clouds.forEach((cloud) => cloud?.restart());
  };

  const followPointer = ({ clientX, clientY }: PointerEvent) => {
    const { left, top, width, height } = canvas.getBoundingClientRect();
    clouds[front]?.pointerMoved(clientX - left - width / 2, clientY - top - height / 2);
  };
  const leave = () => clouds[front]?.pointerLeft();
  const releasePointer = ({ pointerType }: PointerEvent) => {
    if (pointerType !== "mouse") leave();
  };

  addCloud(selected, first);
  layOut();
  const resizeObserver = new ResizeObserver(layOut);
  const visibilityObserver = new IntersectionObserver(showOrRest);
  resizeObserver.observe(container);
  visibilityObserver.observe(canvas);
  window.addEventListener("resize", layOut);
  window.addEventListener("pointermove", followPointer, { passive: true });
  window.addEventListener("pointerdown", followPointer, { passive: true });
  window.addEventListener("pointerup", releasePointer);
  window.addEventListener("pointercancel", releasePointer);
  document.documentElement.addEventListener("pointerleave", leave);
  onReady();

  const loadOthers = async () => {
    for (let step = 1; step < loaders.length; step++) {
      const index = (selected + step) % loaders.length;
      const images = await loaders[index]();
      // Building a cloud takes a moment, so it waits until the page is idle.
      await new Promise((resolve) => setTimeout(resolve, 120));
      if (signal.aborted) return;
      addCloud(index, images);
    }
  };
  loadOthers().catch(() => undefined);

  return {
    select(index) {
      if (index === front) return;
      leave();
      clouds[front]?.settle();
      const count = loaders.length;
      let distance = (((index - target) % count) + count) % count;
      if (distance > count / 2) distance -= count;
      target += distance;
      front = index;
    },
    dispose() {
      window.removeEventListener("resize", layOut);
      window.removeEventListener("pointermove", followPointer);
      window.removeEventListener("pointerdown", followPointer);
      window.removeEventListener("pointerup", releasePointer);
      window.removeEventListener("pointercancel", releasePointer);
      document.documentElement.removeEventListener("pointerleave", leave);
      resizeObserver.disconnect();
      visibilityObserver.disconnect();
      renderer.setAnimationLoop(null);
      clouds.forEach((cloud) => cloud?.dispose());
      renderer.dispose();
      canvas.remove();
    },
  };
}
