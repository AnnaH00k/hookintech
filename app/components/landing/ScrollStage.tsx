"use client";

import { ReactNode, useEffect, useRef } from "react";

const SMOOTHING = 0.12;
const SETTLED = 0.001;

const easeOut = (t: number) => 1 - (1 - t) ** 3;

/** 0 when the element's top touches the bottom of the window, 1 once it has risen by 60% of it. */
function entranceProgress(element: HTMLElement): number {
  const distance = window.innerHeight - element.getBoundingClientRect().top;
  return Math.min(1, Math.max(0, distance / (window.innerHeight * 0.6)));
}

/** Exposes its scroll entrance to descendants as the CSS variable `--enter` (0 to 1). */
export default function ScrollStage({
  children,
  className = "",
}: {
  children: ReactNode;
  className?: string;
}) {
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const element = ref.current;
    if (!element || window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;

    let current = entranceProgress(element);
    let frame = 0;

    const apply = () => element.style.setProperty("--enter", easeOut(current).toFixed(4));
    const step = () => {
      const remaining = entranceProgress(element) - current;
      const settled = Math.abs(remaining) < SETTLED;
      current += settled ? remaining : remaining * SMOOTHING;
      apply();
      frame = settled ? 0 : requestAnimationFrame(step);
    };
    const wake = () => {
      frame ||= requestAnimationFrame(step);
    };

    apply();
    window.addEventListener("scroll", wake, { passive: true });
    window.addEventListener("resize", wake);
    return () => {
      cancelAnimationFrame(frame);
      window.removeEventListener("scroll", wake);
      window.removeEventListener("resize", wake);
    };
  }, []);

  return (
    <div ref={ref} className={className}>
      {children}
    </div>
  );
}
