import Image from "next/image";
import { VR_LIBRARY } from "@/data/showcases";

/** The VR library, as the small experiment it is. */
export default function LabCard() {
  const { id, name, description, image } = VR_LIBRARY;
  return (
    <div
      id={id}
      className="grid scroll-mt-24 items-center gap-6 overflow-hidden rounded-xl border border-edge bg-panel sm:grid-cols-[1fr_2fr]"
    >
      <Image src={image.src} alt={image.alt} width={1600} height={900} className="h-full w-full object-cover" />
      <div className="p-6 pt-0 sm:pl-0 sm:pt-6">
        <h3 className="text-lg font-semibold text-cream">{name}</h3>
        <p className="mt-1 max-w-[55ch] text-moss">{description}</p>
      </div>
    </div>
  );
}
