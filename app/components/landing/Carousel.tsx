"use client";

import { PointerEvent, ReactNode, useEffect, useRef } from "react";

/** Pixels per second. */
const SPEED = 32;
const EASE = 4;
/** Pixels the pointer moves before it counts as dragging. */
const DRAG_START = 6;
/** How far the cards at the sides turn (degrees) and step back (pixels). */
const TURN = 16;
const BACK = 90;

/**
 * Cards that glide from right to left without end. Each must be at least a third of the window
 * wide, so that the one that leaves on the left is free to come in on the right. Until `moves` is
 * set it is a row to scroll sideways.
 */
export default function Carousel({
  moves,
  isHalted,
  children,
}: {
  moves: boolean;
  isHalted: boolean;
  children: ReactNode;
}) {
  const ref = useRef<HTMLUListElement>(null);
  const halted = useRef(isHalted);
  const drag = useRef({ isDown: false, isDragging: false, x: 0, speed: 0, time: 0 });
  const offset = useRef(0);

  useEffect(() => {
    halted.current = isHalted;
  }, [isHalted]);

  useEffect(() => {
    const list = ref.current;
    if (!list || !moves) return;
    list.scrollLeft = 0;
    const cards = Array.from(list.children) as HTMLElement[];
    // Without a mouse, the last tapped card would count as hovered for good.
    const canHover = window.matchMedia("(hover: hover)").matches;
    let speed = 0;
    let last = performance.now();
    let frame = 0;
    let width = 1;
    let cardWidth = 1;
    let step = 1;
    let start = 0;
    let home: number[] = [];
    const measure = () => {
      width = list.clientWidth;
      cardWidth = cards[0].offsetWidth;
      home = cards.map(({ offsetLeft }) => offsetLeft);
      step = home[1] - home[0];
      // The first card begins in the middle.
      start = (width - cardWidth) / 2 - home[0];
    };
    /** A card's left edge now. */
    const placeOf = (index: number) => {
      const loop = step * cards.length;
      const place = home[index] + start - offset.current + step;
      return (((place % loop) + loop) % loop) - step;
    };

    const render = (now: number) => {
      const delta = Math.min((now - last) / 1000, 0.1);
      last = now;
      const held = drag.current;
      if (held.isDragging) {
        speed = held.speed;
      } else {
        const rests =
          held.isDown ||
          halted.current ||
          list.querySelector(canHover ? ".wall-tile:is(:hover, :focus-visible)" : ":focus-visible");
        speed += ((rests ? 0 : SPEED) - speed) * (1 - Math.exp(-EASE * delta));
        offset.current += speed * delta;
      }
      cards.forEach((card, index) => {
        const place = placeOf(index);
        const side = Math.max(-1.5, Math.min(1.5, (place + cardWidth / 2) / (width / 2) - 1));
        const x = (place - home[index]).toFixed(2);
        const z = (-Math.min(side * side, 2) * BACK).toFixed(1);
        const turn = (-side * TURN).toFixed(2);
        card.style.transform = `translateX(${x}px) perspective(1400px) translateZ(${z}px) rotateY(${turn}deg)`;
      });
      frame = requestAnimationFrame(render);
    };

    // A card that gets the keyboard's focus comes to the middle.
    const center = ({ target }: FocusEvent) => {
      if (!(target instanceof HTMLElement) || !target.matches(":focus-visible")) return;
      const index = cards.findIndex((card) => card.contains(target));
      if (index >= 0) offset.current += placeOf(index) - (width - cardWidth) / 2;
    };

    const observer = new ResizeObserver(measure);
    observer.observe(list);
    measure();
    list.addEventListener("focusin", center);
    frame = requestAnimationFrame(render);
    return () => {
      cancelAnimationFrame(frame);
      observer.disconnect();
      list.removeEventListener("focusin", center);
      for (const card of cards) card.style.transform = "";
    };
  }, [moves]);

  const press = ({ clientX, button }: PointerEvent) => {
    if (button !== 0) return;
    const time = performance.now();
    drag.current = { isDown: true, isDragging: false, x: clientX, speed: 0, time };
  };
  const pull = ({ clientX, buttons, pointerId, currentTarget }: PointerEvent) => {
    const held = drag.current;
    if (!moves || !held.isDown) return;
    if (buttons === 0) {
      held.isDown = false;
      return;
    }
    const by = held.x - clientX;
    if (!held.isDragging) {
      if (Math.abs(by) < DRAG_START) return;
      held.isDragging = true;
      currentTarget.setPointerCapture(pointerId);
    }
    const now = performance.now();
    held.speed = (by / Math.max(now - held.time, 4)) * 1000;
    held.time = now;
    held.x = clientX;
    offset.current += by;
  };
  const release = () => {
    const held = drag.current;
    held.isDown = false;
    if (!held.isDragging) return;
    // A finger that stopped before it let go does not throw the cards.
    if (performance.now() - held.time > 80) held.speed = 0;
    // The click that follows still has to see that this was a drag.
    setTimeout(() => (held.isDragging = false), 30);
  };

  return (
    <ul
      ref={ref}
      data-moves={moves || undefined}
      onPointerDown={press}
      onPointerMove={pull}
      onPointerUp={release}
      onPointerCancel={release}
      onClickCapture={(event) => {
        if (!drag.current.isDragging) return;
        event.preventDefault();
        event.stopPropagation();
      }}
      className="carousel"
    >
      {children}
    </ul>
  );
}
