import { ReactNode } from "react";
import ScrollStage from "./ScrollStage";

/** A plain section of the home page that rises from the board. */
export default function Section({ heading, children }: { heading: string; children: ReactNode }) {
  return (
    <section className="px-6 py-16 sm:py-24">
      <ScrollStage className="rise-in mx-auto max-w-6xl">
        <h2 className="orb mb-8 w-fit font-display text-4xl font-bold text-cream sm:text-5xl">{heading}</h2>
        {children}
      </ScrollStage>
    </section>
  );
}
