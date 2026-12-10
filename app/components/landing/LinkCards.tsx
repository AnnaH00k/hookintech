import type { LinkCard } from "@/data/links";
import Card, { CardTitle } from "../Card";

/** Cards in rows, the last row as wide as the others. Without a section of its own. */
export default function LinkCards({ links }: { links: LinkCard[] }) {
  return (
    <ul className="flex flex-wrap gap-4">
      {links.map(({ title, description, href }) => (
        <li key={href} className="grow basis-full sm:basis-[45%] lg:basis-[22%]">
          <Card href={href}>
            <CardTitle>{title}</CardTitle>
            <p className="mt-1 text-moss">{description}</p>
          </Card>
        </li>
      ))}
    </ul>
  );
}
