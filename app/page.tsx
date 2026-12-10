import { FEATURED_LINKS } from "@/data/links";
import CircuitBackground from "./components/CircuitBackground";
import Footer from "./components/footer";
import ClosingSection from "./components/landing/ClosingSection";
import Hero from "./components/landing/Hero";
import LabCard from "./components/landing/LabCard";
import LinkCards from "./components/landing/LinkCards";
import ProjectWall from "./components/landing/ProjectWall";
import Section from "./components/landing/Section";
import TeamSelect from "./components/landing/TeamSelect";
import SpaceWorld from "./components/landing/space/SpaceWorld";

export default function Home() {
  return (
    <div className="relative isolate bg-background">
      <div className="flat-circuit">
        <CircuitBackground />
      </div>
      <SpaceWorld />
      <main className="relative z-10 overflow-x-clip">
        <Hero />
        <ProjectWall />
        <Section heading="More to explore">
          <LinkCards links={FEATURED_LINKS} />
        </Section>
        <Section heading="From the lab">
          <LabCard />
        </Section>
        <TeamSelect />
        <ClosingSection />
      </main>
      <Footer />
    </div>
  );
}
