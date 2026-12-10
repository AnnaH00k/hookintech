"use client";

import { useEffect, useRef } from "react";

/** Draws into the container, calls `onReady` when there is something to see, and returns a cleanup function. */
export type Mount = (container: HTMLElement, onReady: () => void) => () => void;

/**
 * A layer for 3D behind the page. `load` must stay the same function. Without WebGL or with reduced
 * motion the flat circuit stays instead.
 */
export default function SpaceLayer({ load }: { load: () => Promise<Mount> }) {
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const container = ref.current;
    if (!container || window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;
    const root = document.documentElement;
    let unmount: (() => void) | undefined;
    let isCancelled = false;

    load()
      .then((mount) => {
        if (!isCancelled) unmount = mount(container, () => (root.dataset.space = "live"));
      })
      .catch(() => undefined);

    return () => {
      isCancelled = true;
      unmount?.();
      delete root.dataset.space;
    };
  }, [load]);

  return (
    <div ref={ref} aria-hidden className="pointer-events-none fixed inset-x-0 top-0 z-0 h-screen" />
  );
}
