"use client";

import { X } from "@phosphor-icons/react/dist/ssr";
import Image from "next/image";
import { useRef, useState } from "react";
import { LAB_PHOTOS } from "@/data/showcases";

/** A row of small photos. A click shows one of them large. */
export default function LabPhotos() {
  const dialogRef = useRef<HTMLDialogElement>(null);
  const [opened, setOpened] = useState(LAB_PHOTOS[0]);
  const [wasOpened, setWasOpened] = useState(false);

  const open = (photo: (typeof LAB_PHOTOS)[number]) => {
    setOpened(photo);
    setWasOpened(true);
    dialogRef.current?.showModal();
  };

  return (
    <section className="px-6 py-16">
      <h2 className="orb mx-auto w-fit text-center font-display text-2xl font-bold text-cream sm:text-3xl">
        Workplace shenanigans
      </h2>
      <ul className="mx-auto mt-6 grid max-w-xs grid-cols-2 gap-3 sm:max-w-2xl sm:grid-cols-4">
        {LAB_PHOTOS.map((photo) => (
          <li key={photo.src}>
            <button
              type="button"
              aria-haspopup="dialog"
              onClick={() => open(photo)}
              className="block w-full cursor-zoom-in rounded-lg brightness-[.85] transition-[filter] hover:brightness-100 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-cream"
            >
              <Image
                src={photo.src}
                alt={photo.alt}
                width={560}
                height={560}
                className="aspect-square w-full rounded-lg object-cover"
              />
            </button>
          </li>
        ))}
      </ul>
      {/* A click anywhere closes it, as does the Escape key. */}
      <dialog
        ref={dialogRef}
        aria-label={opened.alt}
        onClick={() => dialogRef.current?.close()}
        className="m-auto w-[min(92vw,88svh,1000px)] max-w-none cursor-zoom-out overflow-hidden rounded-xl bg-transparent p-0 backdrop:bg-background/90"
      >
        {wasOpened && (
          <Image
            key={opened.src}
            src={opened.src.replace(".webp", "-large.webp")}
            alt={opened.alt}
            width={1200}
            height={1200}
            className="aspect-square w-full"
          />
        )}
        <button
          type="button"
          aria-label="Close"
          className="absolute right-3 top-3 grid h-11 w-11 place-items-center rounded-full bg-background/80 text-cream transition-colors hover:bg-background focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream"
        >
          <X size={22} weight="bold" />
        </button>
      </dialog>
    </section>
  );
}
