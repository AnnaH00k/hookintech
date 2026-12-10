import type { LinkCard } from "@/data/links";
import Card, { CardTitle } from "../Card";

/** A grid of cards, without a section of its own. */
export default function LinkCards({ links }: { links: LinkCard[] }) {
  return (
    <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
      {links.map(({ title, description, href }) => (
        <li key={href}>
          <Card href={href}>
            <CardTitle>{title}</CardTitle>
            <p className="mt-1 text-moss">{description}</p>
          </Card>
        </li>
      ))}
    </ul>
  );
}
