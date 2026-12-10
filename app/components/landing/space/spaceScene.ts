import * as THREE from "three";
import { CubeTree } from "./cubeTree";
import { FlyingCubes, type Source } from "./flyingCubes";

const FOV = 40;
const TREE_HEIGHT = 5.2;
/** Share of the window's width that the tree may take. */
const TREE_SHARE = 0.92;
/** And of its box's height, since the top leans towards the eye. */
const TREE_RISE = 0.93;
/** The tree is seen a little from above, and turns a little with the pointer. */
const LEAN = 0.13;
const TURN = 0.08;
const FOLLOW_SPEED = 3;
const MAX_PIXEL_RATIO = 1.75;
/** Cubes in a small window and in a large one. */
const CUBES = { small: 30, large: 80 };
const PIXELS_PER_CUBE = 16000;
/** Cubes leave the tree once it has grown, in seconds. */
const FIRST_CUBE = 2.2;
/** Cubes that a click on the tree shoots out. */
const BURST = 45;
/** Other cubes keep away from the tree: the size of that ellipse by the tree's size, and pixels around it. */
const ZONE_SHARE = 1.22;
const ZONE_MARGIN = 14;
const COLORS = [0x8f9678, 0x76844f, 0xa9ad92, 0x66704f].map((hex) => new THREE.Color(hex));

const { clamp, degToRad, randFloatSpread } = THREE.MathUtils;
const VISIBLE = 2 * Math.tan(degToRad(FOV / 2));

/** Place on the page, without the effects of transforms. */
function pageBox(element: HTMLElement): DOMRect {
  let x = 0;
  let y = 0;
  for (let e: HTMLElement | null = element; e; e = e.offsetParent as HTMLElement | null) {
    x += e.offsetLeft;
    y += e.offsetTop;
  }
  return new DOMRect(x, y, element.offsetWidth, element.offsetHeight);
}

/**
 * The 3D behind a page: cubes that float around the window. On the home page they fly out of the
 * cube tree, which fills the box #hero-tree. Returns a cleanup function.
 */
export function mountSpace(
  container: HTMLElement,
  onReady: () => void,
  treeImage?: HTMLImageElement
): () => void {
  const renderer = new THREE.WebGLRenderer({ alpha: true, antialias: true });
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, MAX_PIXEL_RATIO));
  container.appendChild(renderer.domElement);

  // The camera stands so that one unit is one pixel, and the window's middle is the origin.
  const camera = new THREE.PerspectiveCamera(FOV, 1, 1, 10000);
  const sun = new THREE.DirectionalLight(0xffffff, 1.9);
  sun.position.set(-0.4, 0.6, 2);
  const cubes = new FlyingCubes(CUBES.large * 2.5);
  const scene = new THREE.Scene().add(new THREE.AmbientLight(0xffffff, 1.5), sun, cubes.group);
  const ground = document.getElementById("hero-tree");
  const tree = treeImage && ground ? new CubeTree(treeImage, TREE_HEIGHT) : undefined;
  if (tree) scene.add(tree.group);

  const clock = new THREE.Clock();
  const raycaster = new THREE.Raycaster();
  const pointer = new THREE.Vector2();
  const mouse = new THREE.Vector2();
  const sway = new THREE.Vector2();
  const spot = new THREE.Vector3();
  let hasPointer = false;
  let width = 1;
  let height = 1;
  let count = CUBES.small;
  let time = 0;
  /** The tree's lower end on the page. */
  let treeBottom = 0;
  /** Half of its width, in pixels. */
  let treeReach = 0;
  /** From its lower end up to its middle. */
  let treeMiddle = 0;
  const zone = { center: new THREE.Vector2(), radius: new THREE.Vector2() };

  const measurePage = () => {
    if (!tree || !ground) return;
    const box = pageBox(ground);
    const { max } = tree.bounds;
    const scale = Math.min(
      (box.height * TREE_RISE) / max.y,
      (Math.min(box.width, width) * TREE_SHARE) / (max.x * 2)
    );
    tree.group.scale.setScalar(scale);
    treeBottom = box.bottom;
    treeReach = max.x * scale;
    zone.radius
      .set(treeReach, (max.y * scale) / 2)
      .multiplyScalar(ZONE_SHARE)
      .addScalar(ZONE_MARGIN);
    treeMiddle = (max.y * scale) / 2;
  };

  const layOut = () => {
    width = container.clientWidth;
    height = container.clientHeight;
    renderer.setSize(width, height);
    camera.aspect = width / height;
    camera.position.z = height / VISIBLE;
    camera.updateProjectionMatrix();
    camera.updateMatrixWorld();
    cubes.resize(width, height);
    count = clamp(Math.round((width * height) / PIXELS_PER_CUBE), CUBES.small, CUBES.large);
    measurePage();
  };

  const fromEdge = (): Source => {
    const side = Math.random() < 0.5 ? -1 : 1;
    return {
      position: new THREE.Vector2(side * (width / 2 + 20), randFloatSpread(height)),
      color: COLORS[Math.floor(Math.random() * COLORS.length)],
      size: 6,
      angle: (side > 0 ? Math.PI : 0) + randFloatSpread(1),
    };
  };
  const nextCube = (): Source | undefined => {
    if (time < (tree ? FIRST_CUBE : 0.5)) return;
    if (!tree || window.scrollY > treeBottom * 0.8) return fromEdge();
    const { x, y, color, angle } = tree.randomTip();
    tree.group.localToWorld(spot.set(x, y, 0));
    return {
      position: new THREE.Vector2(spot.x, spot.y),
      color,
      size: tree.pitch * tree.group.scale.x,
      angle: angle + randFloatSpread(0.6),
    };
  };

  const renderFrame = () => {
    const delta = Math.min(clock.getDelta(), 0.1);
    time += delta;
    sway.lerp(pointer, 1 - Math.exp(-FOLLOW_SPEED * delta));
    if (tree) {
      tree.group.visible = window.scrollY < treeBottom;
      tree.group.position.y = height / 2 - treeBottom + window.scrollY;
      zone.center.y = tree.group.position.y + treeMiddle;
      cubes.zone = tree.group.visible ? zone : undefined;
      tree.group.rotation.set(LEAN - sway.y * TURN * 0.5, sway.x * TURN, 0);
      tree.group.updateMatrixWorld();
      raycaster.setFromCamera(pointer, camera);
      if (tree.group.visible) tree.advance(delta, hasPointer ? raycaster.ray : undefined);
    }
    mouse.set((pointer.x * width) / 2, (pointer.y * height) / 2);
    cubes.advance(delta, count, nextCube, hasPointer ? mouse : undefined);
    renderer.render(scene, camera);
  };

  const followPointer = ({ clientX, clientY }: PointerEvent) => {
    hasPointer = true;
    pointer.set((clientX / width) * 2 - 1, 1 - (clientY / height) * 2);
  };
  const leave = () => {
    hasPointer = false;
    pointer.set(0, 0);
  };
  const lift = ({ pointerType }: PointerEvent) => {
    if (pointerType !== "mouse") leave();
  };

  const isOnTree = ({ clientX }: MouseEvent) => Math.abs(clientX - width / 2) < treeReach;
  const showHand = (event: PointerEvent) => {
    if (ground) ground.style.cursor = isOnTree(event) ? "pointer" : "";
  };
  /** A click hits the tree there: its cubes fly away, and free ones shoot out. */
  const hitTree = (event: MouseEvent) => {
    if (!tree || !isOnTree(event) || time < FIRST_CUBE) return;
    const x = event.clientX - width / 2;
    const y = height / 2 - event.clientY;
    raycaster.setFromCamera(new THREE.Vector2((x * 2) / width, (y * 2) / height), camera);
    tree.impact(raycaster.ray);
    cubes.burst(BURST, () => {
      const angle = randFloatSpread(Math.PI * 2);
      return {
        position: new THREE.Vector2(x + Math.cos(angle) * 8, y + Math.sin(angle) * 8),
        color: tree.randomTip().color,
        size: tree.pitch * tree.group.scale.x,
        angle,
      };
    });
  };

  const resizeObserver = new ResizeObserver(layOut);
  resizeObserver.observe(container);
  const pageObserver = new ResizeObserver(measurePage);
  if (ground) pageObserver.observe(ground);
  layOut();
  if (tree) {
    ground?.addEventListener("pointermove", showHand);
    ground?.addEventListener("click", hitTree);
  }
  const root = document.documentElement;
  window.addEventListener("pointermove", followPointer, { passive: true });
  window.addEventListener("pointerup", lift);
  window.addEventListener("pointercancel", lift);
  root.addEventListener("pointerleave", leave);
  renderer.setAnimationLoop(renderFrame);
  onReady();

  return () => {
    window.removeEventListener("pointermove", followPointer);
    window.removeEventListener("pointerup", lift);
    window.removeEventListener("pointercancel", lift);
    root.removeEventListener("pointerleave", leave);
    ground?.removeEventListener("pointermove", showHand);
    ground?.removeEventListener("click", hitTree);
    resizeObserver.disconnect();
    pageObserver.disconnect();
    renderer.setAnimationLoop(null);
    cubes.dispose();
    tree?.dispose();
    renderer.dispose();
    renderer.domElement.remove();
  };
}
