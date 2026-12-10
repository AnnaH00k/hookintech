import fs from "fs";
import path from "path";

const APP_FOLDER = path.resolve(process.cwd(), "app");
/** Pages that exist but are not listed. */
const HIDDEN_PAGES = ["fabapp", "externalProjects"];
const EXCLUDED_FOLDERS = ["components", ...HIDDEN_PAGES];

/** A folder of the app. Without `href` it only holds other pages. */
export interface PageNode {
  name: string;
  href?: string;
  children: PageNode[];
}

/** All pages below a folder. Dynamic [segments] have no address of their own and are left out. */
function readPages(folder: string, address: string): PageNode[] {
  return fs
    .readdirSync(folder, { withFileTypes: true })
    .filter(
      (entry) =>
        entry.isDirectory() && !entry.name.startsWith("[") && !EXCLUDED_FOLDERS.includes(entry.name)
    )
    .map(({ name }) => {
      const subfolder = path.join(folder, name);
      const href = `${address}/${name}`;
      const isPage = fs.existsSync(path.join(subfolder, "page.tsx"));
      return { name, href: isPage ? href : undefined, children: readPages(subfolder, href) };
    })
    .filter(({ href, children }) => href || children.length > 0);
}

const countPages = (nodes: PageNode[]): number =>
  nodes.reduce((sum, { href, children }) => sum + (href ? 1 : 0) + countPages(children), 0);

export default function getPageTree(): { count: number; pages: PageNode[] } {
  const pages = [{ name: "home", href: "/", children: [] }, ...readPages(APP_FOLDER, "")];
  return { count: countPages(pages), pages };
}
