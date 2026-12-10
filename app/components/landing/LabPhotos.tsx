import Image from "next/image";
import { LAB_PHOTOS } from "@/data/showcases";

/** A row of small photos. */
export default function LabPhotos() {
  return (
    <section className="px-6 py-16">
      <h2 className="orb mx-auto w-fit text-center font-display text-2xl font-bold text-cream sm:text-3xl">
        Workplace shenanigans
      </h2>
      <ul className="mx-auto mt-6 grid max-w-xs grid-cols-2 gap-3 sm:max-w-2xl sm:grid-cols-4">
        {LAB_PHOTOS.map(({ src, alt }) => (
          <li key={src}>
            <Image
              src={src}
              alt={alt}
              width={560}
              height={560}
              className="aspect-square w-full rounded-lg object-cover brightness-[.85]"
            />
          </li>
        ))}
      </ul>
    </section>
  );
}
