import { ReactNode } from "react";
import CircuitBackground from "./CircuitBackground";
import Footer from "./footer";
import CubeWorld from "./landing/space/CubeWorld";

/** The frame of every quiet page: flying cubes, heading, content, footer. */
export default function PageShell({
  title,
  intro,
  children,
}: {
  title: ReactNode;
  intro?: ReactNode;
  children: ReactNode;
}) {
  return (
    <div className="relative isolate flex min-h-screen flex-col bg-background text-moss">
      <div className="flat-circuit">
        <CircuitBackground />
      </div>
      <CubeWorld />
      <main className="relative z-10 mx-auto w-full max-w-6xl flex-1 px-6 pb-24 pt-32 sm:pt-40">
        <header className="orb mb-12 sm:mb-16">
          <h1 className="font-display text-4xl font-bold leading-tight text-cream text-balance break-words sm:text-6xl">
            {title}
          </h1>
          {intro && <p className="mt-5 max-w-[60ch] text-lg leading-relaxed sm:text-xl">{intro}</p>}
        </header>
        {children}
      </main>
      <Footer />
    </div>
  );
}
