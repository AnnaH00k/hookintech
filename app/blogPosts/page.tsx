import Link from "next/link";
import { FolderIcon } from "@heroicons/react/24/outline";
import { getAllArticles, getContentTree, type ContentTree } from "@/utils/contentUtils";
import ArticlesSection from "../components/ArticlesSection";
import PageShell from "../components/PageShell";

/** Removes the numeric prefix, "1.KnowledgeAccess" becomes "KnowledgeAccess". */
const cleanDirectoryName = (name: string) => name.replace(/^\d+\./, "");

function getTopics(tree: ContentTree): string[] {
  return (tree.children ?? [])
    .filter(({ type }) => type === "directory")
    .map(({ name }) => cleanDirectoryName(name));
}

function formatTopicName(name: string): string {
  return name
    .split("-")
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
    .join(" ");
}

export default async function BlogPosts() {
  const topics = getTopics(await getContentTree("articles"));
  const articles = await getAllArticles();

  return (
    <PageShell title="Blog" intro="Welcome to our journey in the tech industry.">
      <section>
        <h2 className="mb-6 font-display text-3xl font-bold text-cream">Topics</h2>
        <ul className="flex flex-wrap gap-3">
          {topics.map((topic) => (
            <li key={topic} className="max-w-full">
              <Link
                href={`/articles/${topic}`}
                className="inline-flex min-h-12 max-w-full items-center gap-2 rounded-full border border-edge bg-panel px-5 font-medium text-cream transition-colors hover:border-greeny hover:bg-lighterBackground focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-cream"
              >
                <FolderIcon aria-hidden className="h-5 w-5 shrink-0 text-spring" />
                <span className="truncate">{formatTopicName(topic)}</span>
              </Link>
            </li>
          ))}
        </ul>
      </section>
      <section className="mt-16">
        <h2 className="mb-6 font-display text-3xl font-bold text-cream">All articles</h2>
        <ArticlesSection articles={articles} isComplete />
      </section>
    </PageShell>
  );
}
