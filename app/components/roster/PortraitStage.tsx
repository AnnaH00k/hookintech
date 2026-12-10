"use client";

import Shimmer from "../circuit/Shimmer";
import Image from "next/image";
import { RefObject, useEffect, useRef, useState } from "react";
import type { Developer } from "@/data/team";
import { getAssetPath } from "@/utils/pathUtils";
import type { Roster } from "./rosterScene";

const portrait = (id: string) => `/images/points/${id}.png`;
const depth = (id: string) => `/images/points/${id}-depth.png`;

async function load(path: string): Promise<HTMLImageElement> {
  const image = new window.Image();
  image.src = getAssetPath(path);
  await image.decode();
  return image;
}

/** The circuit board the portrait stands on. */
function Pedestal() {
  return (
    <div
      aria-hidden
      className="absolute bottom-[-7%] left-1/2 aspect-[4/1] w-[92%] -translate-x-1/2"
    >
      <svg viewBox="0 0 400 100" fill="none" className="absolute inset-0">
        <ellipse cx="200" cy="50" rx="190" ry="44" className="stroke-edge" />
        <ellipse
          cx="200"
          cy="50"
          rx="150"
          ry="33"
          className="stroke-edge"
          strokeDasharray="2 5"
          strokeWidth="3"
        />
        <ellipse cx="200" cy="50" rx="112" ry="23" className="stroke-edge" />
      </svg>
      <Shimmer>
        <svg viewBox="0 0 400 100" fill="none" className="stroke-shimmer">
          <ellipse cx="200" cy="50" rx="190" ry="44" />
          <ellipse cx="200" cy="50" rx="112" ry="23" />
        </svg>
      </Shimmer>
    </div>
  );
}

/** The turntable. Shows the plain portrait without WebGL and for reduced motion. */
export default function PortraitStage({
  team,
  selected,
  areaRef,
}: {
  team: Developer[];
  selected: number;
  /** The particles stay in this element. */
  areaRef: RefObject<HTMLElement>;
}) {
  const stageRef = useRef<HTMLDivElement>(null);
  const rosterRef = useRef<Roster>();
  const selectedRef = useRef(selected);
  const [isLive, setIsLive] = useState(false);

  useEffect(() => {
    selectedRef.current = selected;
    rosterRef.current?.select(selected);
  }, [selected]);

  useEffect(() => {
    const stage = stageRef.current;
    const area = areaRef.current;
    if (!stage || !area || window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;
    const abort = new AbortController();

    const start = async () => {
      const { mountRoster } = await import("./rosterScene");
      if (abort.signal.aborted) return;
      const loaders = team.map(({ id, isDark, isFine }) => async () => {
        const [image, depthImage] = await Promise.all([load(portrait(id)), load(depth(id))]);
        return { image, depth: depthImage, isDark, isFine };
      });
      const roster = await mountRoster(
        stage,
        area,
        loaders,
        selectedRef.current,
        () => setIsLive(true),
        abort.signal
      );
      if (abort.signal.aborted) return roster?.dispose();
      rosterRef.current = roster;
      roster?.select(selectedRef.current);
    };
    start().catch(() => setIsLive(false));

    return () => {
      abort.abort();
      rosterRef.current?.dispose();
      rosterRef.current = undefined;
    };
  }, [team, areaRef]);

  const { id, alt } = team[selected];
  return (
    <div className="relative aspect-square h-full max-h-full">
      <Pedestal />
      <Image
        src={portrait(id)}
        alt={alt}
        width={320}
        height={320}
        className={`absolute inset-0 m-auto w-[88%] ${isLive ? "opacity-0" : ""}`}
      />
      <div ref={stageRef} aria-hidden className="absolute inset-0" />
    </div>
  );
}
