import Card, { CardTitle } from "../components/Card";
import PageShell from "../components/PageShell";

const PLANS = [
  { href: "/studys", title: "Studies" },
  { href: "/worldChange", title: "Change the World for the Better" },
  { href: "/start", title: "Go back" },
];

export default function UnrealisticPlans() {
  return (
    <PageShell title="Unrealistic Plans">
      <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {PLANS.map(({ href, title }) => (
          <li key={href}>
            <Card href={href}>
              <CardTitle>{title}</CardTitle>
            </Card>
          </li>
        ))}
      </ul>
    </PageShell>
  );
}
