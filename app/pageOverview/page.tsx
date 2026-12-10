import Link from "next/link";
import getPageTree, { type PageNode } from "@/lib/getPageLinks";
import PageShell from "../components/PageShell";

function Branch({ nodes }: { nodes: PageNode[] }) {
  return (
    <ul className="space-y-1 border-l-2 border-edge pl-5">
      {nodes.map(({ name, href, children }) => (
        <li key={name} className="break-words">
          {href ? (
            <Link
              href={href}
              className="inline-block py-1.5 text-lg text-cream transition-colors hover:text-spring focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream"
            >
              {name}
            </Link>
          ) : (
            <span className="inline-block py-1.5 text-lg text-bark">{name}</span>
          )}
          {children.length > 0 && <Branch nodes={children} />}
        </li>
      ))}
    </ul>
  );
}

export default function PageOverview() {
  const { count, pages } = getPageTree();

  return (
    <PageShell
      title={`Overview of all ${count} Pages`}
      intro="Here you can find all the pages we have created so far."
    >
      <Branch nodes={pages} />
    </PageShell>
  );
}
