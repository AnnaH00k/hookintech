import { getContentTree, ContentTree } from "@/utils/contentUtils";
import Link from "next/link";
import ArticleCard from "../../components/ArticleCard";
import PageShell from "../../components/PageShell";

interface TopicPageProps {
  params: {
    topic: string;
  };
}

function cleanDirectoryName(name: string): string {
  // Remove numeric prefix (e.g., "1.KnowledgeAccess" -> "KnowledgeAccess")
  return name.replace(/^\d+\./, "");
}

export async function generateStaticParams() {
  const topicTree = await getContentTree("articles");
  const topics =
    topicTree.children
      ?.filter((child) => child.type === "directory")
      .map((child) => ({
        topic: cleanDirectoryName(child.name),
      })) || [];
  return topics;
}

function formatTopicName(name: string): string {
  return name
    .split("-")
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
    .join(" ");
}

function getArticlesFromTree(tree: ContentTree): ContentTree[] {
  if (!tree || !tree.children) return [];
  return tree.children.filter(
    (child) => child.type === "file" && child.name.endsWith(".md")
  );
}

const HomeLink = () => (
  <Link href="/" className="inline-block py-2 text-spring transition-colors hover:text-cream">
    ← Back to Home
  </Link>
);

export default async function TopicPage({ params }: TopicPageProps) {
  const { topic } = params;
  const topicTree = await getContentTree("articles");

  // Find the specific topic directory using the clean name
  const topicDir = topicTree.children?.find(
    (child) => cleanDirectoryName(child.name) === topic
  );

  if (!topicDir) {
    return (
      <PageShell title="Topic Not Found" intro="The requested topic could not be found.">
        <HomeLink />
      </PageShell>
    );
  }

  const articles = getArticlesFromTree(topicDir);

  return (
    <PageShell title={formatTopicName(topic)}>
      {articles.length === 0 && <p className="text-lg">No articles found in this topic yet.</p>}
      <ul className="grid gap-4 md:grid-cols-2">
        {articles.map(({ path, name, meta }) => {
          const slug = name.replace(/\.md$/, "");
          return (
            <li key={path}>
              <ArticleCard
                title={meta?.title || slug}
                description={meta?.description}
                tags={meta?.tags}
                href={`/articles/${topic}/${slug}`}
              />
            </li>
          );
        })}
      </ul>
      <div className="mt-10">
        <HomeLink />
      </div>
    </PageShell>
  );
}
