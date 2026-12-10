"use client";

import { useEffect, useRef } from "react";

/** The corner and the side pieces of the circuit, each on a 300 by 300 board: lines, then dots. */
const CORNER = {
  lines: [
    "M0 150 L100 150 L150 100 L200 100",
    "M0 100 L50 100 L100 50 L150 50",
    "M50 200 L100 200 L150 150 L200 150",
    "M0 250 L50 250 L100 200",
  ],
  dots: [
    [100, 150],
    [150, 100],
    [50, 100],
    [100, 200],
    [150, 150],
  ],
};
const SIDE = {
  lines: [
    "M0 150 L80 150 L120 120 L180 120",
    "M40 180 L100 180 L140 150 L200 150",
    "M20 120 L60 120 L100 80 L160 80",
  ],
  dots: [
    [80, 150],
    [120, 120],
    [100, 180],
    [60, 120],
  ],
};

/** The light that slides through a line: where its three colours start and end, and how strong they are. */
const LIGHT = [
  { from: -1, to: 2, offset: "0%", opacity: 0.2 },
  { from: -0.5, to: 2.5, offset: "50%", opacity: 0.6 },
  { from: 0, to: 3, offset: "100%", opacity: 0.2 },
];

function Piece({ lines, dots, className }: typeof CORNER & { className: string }) {
  return (
    <svg
      viewBox="0 0 300 300"
      fill="none"
      className={`absolute left-0 h-[300px] w-[300px] ${className}`}
    >
      {lines.map((d) => (
        <path key={d} d={d} stroke="url(#shimmer)" strokeWidth="1" />
      ))}
      {dots.map(([x, y]) => (
        <circle key={`${x} ${y}`} cx={x} cy={y} r="2.5" className="fill-greeny" />
      ))}
    </svg>
  );
}

function Margin({ className }: { className: string }) {
  return (
    <div
      className={`absolute inset-y-0 w-[clamp(12px,calc(50vw_-_35rem),300px)] overflow-hidden opacity-50 ${className}`}
    >
      <Piece {...CORNER} className="top-0" />
      <Piece {...SIDE} className="top-1/2 -translate-y-1/2" />
      <Piece {...CORNER} className="bottom-0 -scale-y-100" />
    </div>
  );
}

/** Thin shimmering lines and dots in the margins beside the content. */
export default function CircuitBackground() {
  const ref = useRef<SVGSVGElement>(null);

  useEffect(() => {
    const isCalm = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (isCalm) ref.current?.pauseAnimations();
  }, []);

  return (
    <div aria-hidden className="pointer-events-none fixed inset-0 z-0 overflow-hidden">
      <svg ref={ref} width="0" height="0" className="absolute">
        <defs>
          <linearGradient id="shimmer">
            {LIGHT.map(({ from, to, offset, opacity }) => (
              <stop key={offset} offset={offset} stopColor="#90EE90" stopOpacity={opacity}>
                <animate
                  attributeName="offset"
                  values={`${from}; ${to}`}
                  dur="3s"
                  repeatCount="indefinite"
                />
              </stop>
            ))}
          </linearGradient>
        </defs>
      </svg>
      <Margin className="left-0" />
      <Margin className="right-0 -scale-x-100" />
    </div>
  );
}
