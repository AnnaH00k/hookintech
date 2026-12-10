"use client";

import { getAssetPath } from "@/utils/pathUtils";
import SpaceLayer, { type Mount } from "./SpaceLayer";

async function load(): Promise<Mount> {
  const image = new window.Image();
  image.src = getAssetPath("/images/points/tree.png");
  const [{ mountSpace }] = await Promise.all([import("./spaceScene"), image.decode()]);
  return (container, onReady) => mountSpace(container, onReady, image);
}

/** The tree and its flying cubes behind the home page. */
export default function SpaceWorld() {
  return <SpaceLayer load={load} />;
}
