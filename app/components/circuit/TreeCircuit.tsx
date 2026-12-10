"use client";

import { useEffect, useRef } from "react";
import { TREE_HEIGHT, TREE_PATH, TREE_WIDTH } from "./treePath";
import { TREE_PADS, TREE_TRACES } from "./treeTraces";

/** How far the traces follow the mouse, in pixels. */
const DRIFT = 5;

function Picture({ traceClass, treeClass }: { traceClass: string; treeClass: string }) {
  return (
    <svg
      viewBox={`0 0 ${TREE_WIDTH} ${TREE_HEIGHT}`}
      className="absolute inset-0 h-full w-full overflow-visible"
    >
      <g
        className={`tree-traces ${traceClass}`}
        fill="none"
        strokeWidth="1.5"
        strokeLinejoin="round"
      >
        {TREE_TRACES.map((path) => (
          <path key={path} d={path} pathLength="100" className="tree-trace" />
        ))}
        {TREE_PADS.map(([x, y]) => (
          <circle key={`${x} ${y}`} cx={x} cy={y} r="4" className="tree-pad fill-greeny" />
        ))}
      </g>
      <path d={TREE_PATH} fillRule="evenodd" className={treeClass} />
    </svg>
  );
}

/** The logo tree, grown into a circuit board. Fills its parent; `isGrowing` draws it once on load. */
export default function TreeCircuit({ isGrowing = false }: { isGrowing?: boolean }) {
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const canMove = window.matchMedia("(hover: hover) and (prefers-reduced-motion: no-preference)");
    if (!canMove.matches) return;
    const drift = (event: PointerEvent) => {
      const x = (0.5 - event.clientX / window.innerWidth) * 2 * DRIFT;
      const y = (0.5 - event.clientY / window.innerHeight) * 2 * DRIFT;
      ref.current?.style.setProperty("--drift", `${x.toFixed(1)}px, ${y.toFixed(1)}px`);
    };
    window.addEventListener("pointermove", drift, { passive: true });
    return () => window.removeEventListener("pointermove", drift);
  }, []);

  return (
    <div
      ref={ref}
      aria-hidden
      className={`tree-circuit pointer-events-none absolute inset-0 overflow-hidden ${isGrowing ? "tree-growing" : ""}`}
    >
      <Picture traceClass="stroke-shimmer/20" treeClass="tree-body fill-bark" />
    </div>
  );
}
