"use client";

import { CaretLeft, CaretRight } from "@phosphor-icons/react/dist/ssr";
import { KeyboardEvent, useEffect, useRef } from "react";
import { TEAM } from "@/data/team";
import Abilities from "../roster/Abilities";
import DeveloperFile from "../roster/DeveloperFile";
import PortraitStage from "../roster/PortraitStage";
import { useDeveloper } from "../roster/useDeveloper";

const ARROW =
  "grid h-12 w-12 shrink-0 place-items-center rounded-full border border-greeny text-cream transition-colors hover:bg-lighterBackground focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-cream";

/** Pick a developer like a character in a game. */
export default function TeamSelect() {
  const sectionRef = useRef<HTMLElement>(null);
  const { selected, select } = useDeveloper();
  const { id, name, role, line } = TEAM[selected];

  // An address like #maddox picks that developer.
  useEffect(() => {
    const followAddress = () => {
      const index = TEAM.findIndex(
        (developer) => `#${developer.id}` === window.location.hash,
      );
      if (index < 0) return;
      select(index);
      sectionRef.current?.scrollIntoView({ behavior: "instant" });
    };
    followAddress();
    window.addEventListener("hashchange", followAddress);
    return () => window.removeEventListener("hashchange", followAddress);
  }, [select]);

  const turnWithArrows = ({ key, altKey, ctrlKey, metaKey }: KeyboardEvent) => {
    if (altKey || ctrlKey || metaKey) return;
    if (key === "ArrowLeft") select(selected - 1);
    if (key === "ArrowRight") select(selected + 1);
  };

  return (
    <section
      ref={sectionRef}
      id="team"
      aria-labelledby="choose"
      onKeyDown={turnWithArrows}
      className="relative scroll-mt-16 px-6 py-12 sm:py-16"
    >
      <h2
        id="choose"
        className="orb mx-auto mb-6 w-fit text-center font-display text-3xl font-bold text-cream sm:text-5xl"
      >
        Choose your developer
      </h2>
      <div className="mx-auto grid max-w-7xl grid-cols-1 items-center gap-y-6 lg:grid-cols-[1fr_auto_1fr]">
        <div className="orb flex h-[max(33svh,260px)] justify-center sm:px-36 lg:order-2">
          <PortraitStage team={TEAM} selected={selected} areaRef={sectionRef} />
          <button
            type="button"
            className={`${ARROW} absolute bottom-0 left-0 z-10 sm:left-6`}
            aria-label="Previous developer"
            onClick={() => select(selected - 1)}
          >
            <CaretLeft size={22} weight="bold" />
          </button>
          <button
            type="button"
            className={`${ARROW} absolute bottom-0 right-0 z-10 sm:right-6`}
            aria-label="Next developer"
            onClick={() => select(selected + 1)}
          >
            <CaretRight size={22} weight="bold" />
          </button>
        </div>

        <div
          aria-live="polite"
          className="orb mx-auto w-fit text-center lg:order-1 lg:mx-0 lg:text-left"
        >
          <div className="relative z-10">
            <p className="font-semibold text-spring">{role}</p>
            <h3 className="font-display text-4xl font-bold leading-none text-cream">
              {name}
            </h3>
            <p className="mt-2 text-moss text-balance">{line}</p>
          </div>
        </div>

        <div
          key={id}
          className="orb mx-auto w-full max-w-sm lg:order-3 lg:mr-0"
        >
          <div className="relative z-10">
            <Abilities {...TEAM[selected]} />
          </div>
        </div>
      </div>
      <div className="orb mx-auto mt-12 max-w-7xl">
        <div className="relative z-10">
          <DeveloperFile {...TEAM[selected]} />
        </div>
      </div>
    </section>
  );
}
