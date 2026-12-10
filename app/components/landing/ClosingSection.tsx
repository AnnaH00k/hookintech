import { COMPANY } from "@/data/company";
import HiddenStartButton from "../HiddenStartButton";
import ButtonLink from "./ButtonLink";

export default function ClosingSection() {
  return (
    <section className="flex flex-col items-center px-6 pb-20 pt-16 text-center sm:pb-28 sm:pt-24">
      <div className="orb flex flex-col items-center">
        <h2 className="font-display text-4xl font-bold leading-tight text-cream text-balance sm:text-5xl">
          Every tree starts with one seed.
        </h2>
        <p className="mt-4 max-w-[46ch] text-lg leading-relaxed text-moss">
          Tell us about yours. One developer reads every email. The other three
          sit on the keyboard.
        </p>
        <div className="mt-7">
          <ButtonLink href={`mailto:${COMPANY.email}`} variant="primary">
            Write to us
          </ButtonLink>
        </div>
      </div>
      <HiddenStartButton />
    </section>
  );
}
