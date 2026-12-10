import type { ContentTree } from "@/utils/contentUtils";
import ArticleCard from "./ArticleCard";

const SHOWN = 3;

/** Removes the numeric prefix, "1.KnowledgeAccess" becomes "KnowledgeAccess". */
const cleanDirectoryName = (name: string) => name.replace(/^\d+\./, "");

/** The first articles, or all of them with `isComplete`. */
export default function ArticlesSection({
  articles,
  isComplete = false,
}: {
  articles: ContentTree[];
  isComplete?: boolean;
}) {
  return (
    <ul className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
      {articles.slice(0, isComplete ? undefined : SHOWN).map(({ path, name, meta }) => (
        <li key={path}>
          <ArticleCard
            title={meta?.title ?? name}
            description={meta?.description}
            tags={meta?.tags}
            href={`/articles/${cleanDirectoryName(meta?.topic ?? "")}/${meta?.slug}`}
          />
        </li>
      ))}
    </ul>
  );
}
