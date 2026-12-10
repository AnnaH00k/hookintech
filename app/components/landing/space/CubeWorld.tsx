"use client";

import SpaceLayer from "./SpaceLayer";

const load = async () => {
  const { mountSpace } = await import("./spaceScene");
  return (container: HTMLElement, onReady: () => void) => mountSpace(container, onReady);
};

/** The flying cubes behind the quiet pages. */
export default function CubeWorld() {
  return <SpaceLayer load={load} />;
}
