import { COMPANY } from "@/data/company";
import TreeCircuit from "../circuit/TreeCircuit";
import ButtonLink from "./ButtonLink";

export default function Hero() {
  return (
    <section className="hero-ground relative flex min-h-[100svh] flex-col items-center justify-center px-6 py-16 text-center">
      {/* The 3D tree stands in this box too. */}
      <div id="hero-tree" className="relative h-[min(27svh,38vw)] self-stretch">
        <TreeCircuit isGrowing />
      </div>
      <div className="orb mt-3 flex [--orb-top:2.5rem] flex-col items-center">
        <h1 className="font-display text-[clamp(1.75rem,min(6.5vw,5svh),3.5rem)] font-bold leading-none text-bark">
          {COMPANY.nameParts.map(({ text, isBright }) => (
            <span key={text} className={isBright ? "text-cream" : ""}>
              {text}
            </span>
          ))}
        </h1>
        <p className="mt-2 max-w-[42ch] text-lg leading-snug text-moss text-balance sm:text-xl">
          {COMPANY.tagline}
        </p>
        <div className="mt-5">
          <ButtonLink href="#projects" variant="primary">
            See what&apos;s growing
          </ButtonLink>
        </div>
      </div>
    </section>
  );
}
