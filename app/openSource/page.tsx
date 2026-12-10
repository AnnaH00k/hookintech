import Card, { CardTitle } from "../components/Card";
import PageShell from "../components/PageShell";

const PROJECTS = [
  "Nice to have icons",
  "Stockphotos I wish I had",
  "Button designs to copy (Tailwind)",
];

export default function OpenSource() {
  return (
    <PageShell
      title="Open Source"
      intro="Here are all open source projects with things I wished I had for free."
    >
      <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {PROJECTS.map((title) => (
          <li key={title}>
            <Card>
              <CardTitle>{title}</CardTitle>
              <p className="mt-1 text-moss">Coming soon</p>
            </Card>
          </li>
        ))}
      </ul>
    </PageShell>
  );
}
