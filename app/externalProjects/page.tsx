import { PREVIEWS } from "@/data/previews";
import PageShell from "../components/PageShell";
import PreviewGrid from "../components/landing/PreviewGrid";

export default function ExternalProjects() {
  return (
    <PageShell title="External Projects">
      <PreviewGrid previews={[PREVIEWS.co2Zone]} />
    </PageShell>
  );
}
