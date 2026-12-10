"use client";

import { ArrowUpRight, Pause, Play } from "@phosphor-icons/react/dist/ssr";
import Link from "next/link";
import { useEffect, useRef, useState } from "react";
import { PROJECT_LINKS } from "@/data/links";
import { PROJECTS, type Showcase } from "@/data/showcases";
import Carousel from "./Carousel";
import ProjectDialog from "./ProjectDialog";
import ProjectTile from "./ProjectTile";

/** All projects in a moving carousel. A click opens the large view. */
export default function ProjectWall() {
  const sectionRef = useRef<HTMLElement>(null);
  const [opened, setOpened] = useState<{
    project: Showcase;
    tile?: HTMLElement;
  }>();
  const [moves, setMoves] = useState(false);
  const [isInView, setIsInView] = useState(false);
  const [isPaused, setIsPaused] = useState(false);

  // Cards move and videos run while the section is in view.
  useEffect(() => {
    const section = sectionRef.current;
    if (
      !section ||
      window.matchMedia("(prefers-reduced-motion: reduce)").matches
    )
      return;
    setMoves(true);
    const observer = new IntersectionObserver(([{ isIntersecting }]) =>
      setIsInView(isIntersecting),
    );
    observer.observe(section);
    return () => observer.disconnect();
  }, []);

  const isRunning = isInView && !isPaused && !opened;

  // An address like #azubiothek opens that project.
  useEffect(() => {
    const openFromAddress = () => {
      const project = PROJECTS.find(
        ({ id }) => id === window.location.hash.slice(1),
      );
      if (!project) return;
      sectionRef.current?.scrollIntoView({ behavior: "instant" });
      setOpened({ project });
    };
    openFromAddress();
    window.addEventListener("hashchange", openFromAddress);
    return () => window.removeEventListener("hashchange", openFromAddress);
  }, []);

  const close = () => {
    if (opened && window.location.hash === `#${opened.project.id}`) {
      history.replaceState(history.state, "", "#projects");
    }
    setOpened(undefined);
  };

  const PauseIcon = isPaused ? Play : Pause;

  return (
    <section
      ref={sectionRef}
      id="projects"
      className="scroll-mt-16 py-10 sm:py-14"
    >
      <div className="orb mx-auto flex w-fit items-center justify-center gap-3">
        <h2 className="font-display text-3xl font-bold leading-tight text-cream sm:text-5xl">
          Projects
        </h2>
        {moves && (
          <button
            type="button"
            onClick={() => setIsPaused(!isPaused)}
            aria-label={isPaused ? "Move the projects" : "Pause the projects"}
            className="grid h-11 w-11 place-items-center rounded-full text-moss transition-colors hover:text-cream focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream"
          >
            <PauseIcon size={22} weight="fill" />
          </button>
        )}
      </div>
      <Carousel moves={moves} isHalted={!isRunning}>
        {PROJECTS.map((project) => (
          <li key={project.id}>
            <ProjectTile
              project={project}
              isPlaying={isRunning}
              onOpen={(tile) => setOpened({ project, tile })}
            />
          </li>
        ))}
      </Carousel>
      <ul className="orb mx-auto flex w-fit flex-wrap justify-center gap-x-6 sm:gap-x-10">
        {PROJECT_LINKS.map(({ title, description, href }) => (
          <li key={href}>
            <Link
              href={href}
              target="_blank"
              rel="noopener"
              title={description}
              className="flex min-h-11 items-center gap-1.5 text-sm font-semibold text-moss underline decoration-greeny decoration-1 underline-offset-8 transition-colors hover:text-shimmer hover:decoration-shimmer focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream sm:text-base"
            >
              {title}
              <ArrowUpRight size={16} aria-hidden />
            </Link>
          </li>
        ))}
      </ul>
      {/* Without JavaScript the large views do not open, so their links stand here. */}
      <noscript>
        <ul className="px-6 pb-8 text-center text-moss">
          {PROJECTS.flatMap(({ links }) => links).map(({ label, href }) => (
            <li key={href}>
              <a href={href}>{label}</a>
            </li>
          ))}
        </ul>
      </noscript>
      {opened && (
        <ProjectDialog
          project={opened.project}
          tile={opened.tile}
          onClose={close}
        />
      )}
    </section>
  );
}
