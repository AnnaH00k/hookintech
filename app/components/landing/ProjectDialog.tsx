"use client";

import { X } from "@phosphor-icons/react/dist/ssr";
import { useEffect, useRef } from "react";
import type { Showcase } from "@/data/showcases";
import ButtonLink from "./ButtonLink";
import SitePreview from "./SitePreview";
import Story from "./Story";

/** The large view of a project. Grows out of its tile, if it was opened from one. */
export default function ProjectDialog({
  project,
  tile,
  onClose,
}: {
  project: Showcase;
  tile?: HTMLElement;
  onClose: () => void;
}) {
  const ref = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const dialog = ref.current;
    if (!dialog) return;
    if (!dialog.open) dialog.showModal();
    if (!tile || window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;
    const from = tile.getBoundingClientRect();
    const to = dialog.getBoundingClientRect();
    const x = from.left + from.width / 2 - to.left - to.width / 2;
    const y = from.top + from.height / 2 - to.top - to.height / 2;
    dialog.animate(
      [
        { transform: `translate(${x}px, ${y}px) scale(${from.width / to.width})`, opacity: 0.4 },
        { transform: "none", opacity: 1 },
      ],
      { duration: 420, easing: "cubic-bezier(0.2, 0.8, 0.2, 1)" }
    );
  }, [tile]);

  const { name, links, preview } = project;
  return (
    <dialog
      ref={ref}
      aria-label={name}
      onClose={onClose}
      onClick={({ target, currentTarget }) => target === currentTarget && currentTarget.close()}
      className="m-auto max-h-[92svh] w-[min(1280px,94vw)] max-w-none overflow-y-auto overscroll-contain rounded-xl border border-edge bg-background text-moss backdrop:bg-background/85"
    >
      <div className="grid items-center gap-8 p-5 pt-16 sm:p-10 sm:pt-16 lg:grid-cols-[3fr_2fr] lg:gap-12">
        <SitePreview preview={preview} />
        <div>
          <Story {...project} />
          <div className="mt-8 flex flex-wrap gap-3">
            {links.map(({ label, href }, index) => (
              <ButtonLink key={href} href={href} variant={index === 0 ? "primary" : "outline"}>
                {label}
              </ButtonLink>
            ))}
          </div>
        </div>
      </div>
      <button
        type="button"
        onClick={() => ref.current?.close()}
        aria-label="Close"
        className="absolute right-3 top-3 grid h-11 w-11 place-items-center rounded-full text-cream transition-colors hover:bg-lighterBackground focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream"
      >
        <X size={22} weight="bold" />
      </button>
    </dialog>
  );
}
