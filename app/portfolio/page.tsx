"use client";

import { useEffect } from "react";
import PageShell from "../components/PageShell";
import SectionLink from "../components/SectionLink";
import { getAssetPath } from "@/utils/pathUtils";

/** The portfolio is a section of the home page now. Old links are sent there. */
export default function Portfolio() {
  useEffect(() => {
    window.location.replace(getAssetPath(`/${window.location.hash || "#team"}`));
  }, []);

  return (
    <PageShell title="The team has moved">
      <SectionLink id="team" className="text-lg text-cream underline underline-offset-4">
        Choose your developer on the home page
      </SectionLink>
    </PageShell>
  );
}
