import { getContentTree, ContentTree } from "@/utils/contentUtils";
import remarkGfm from "remark-gfm";
import { compileMDX } from "next-mdx-remote/rsc";
import { readFile } from "fs/promises";
import { join } from "path";
import PageShell from "../../components/PageShell";

interface PageProps {
  params: {
    type: string;
    slug: string[];
  };
}

interface ContentMeta {
  title: string;
  date: string;
  description?: string;
  tags?: string[];
}

function cleanDirectoryName(name: string): string {
  // Remove numeric prefix (e.g., "1.KnowledgeAccess" -> "KnowledgeAccess")
  return name.replace(/^\d+\./, "");
}

function getOriginalDirectoryName(
  tree: ContentTree,
  cleanName: string
): string | null {
  // Find the original directory name (with numeric prefix) from the clean name
  return (
    tree.children?.find((child) => cleanDirectoryName(child.name) === cleanName)
      ?.name || null
  );
}

function getAllMarkdownPaths(
  tree: ContentTree,
  currentPath: string[] = []
): { type: string; slug: string[] }[] {
  if (!tree) return [];

  // If it's a markdown file
  if (tree.type === "file" && tree.name.endsWith(".md")) {
    const type = currentPath[0] || "";
    const topic = currentPath[1] || "";
    // Clean the topic name for the URL but keep the article name as is
    const cleanTopic = cleanDirectoryName(topic);
    const article = tree.name.replace(/\.md$/, "");
    return [
      {
        type,
        slug: [cleanTopic, article],
      },
    ];
  }

  if (!tree.children) return [];

  return tree.children.reduce(
    (paths: { type: string; slug: string[] }[], child) => {
      // For the root level, use the tree name as the type
      const newPath =
        currentPath.length === 0
          ? [tree.name, child.name]
          : [...currentPath, child.name];

      return [...paths, ...getAllMarkdownPaths(child, newPath)];
    },
    []
  );
}

export async function generateStaticParams() {
  const paths: { type: string; slug: string[] }[] = [];

  // Only handle articles since other directories no longer exist
  try {
    const contentTree = await getContentTree("articles");
    paths.push(...getAllMarkdownPaths(contentTree));
  } catch (error) {
    console.error("Error processing articles:", error);
  }

  return paths;
}

async function getContent(
  type: "articles" | "tutorials" | "docs",
  slug: string[]
): Promise<{ meta: ContentMeta; content: string }> {
  try {
    // Get the content tree to find the original directory name with numeric prefix
    const contentTree = await getContentTree(type);
    const [topicClean, articleName] = slug;

    // Find the original directory name with numeric prefix
    const originalTopicDir = getOriginalDirectoryName(contentTree, topicClean);
    if (!originalTopicDir) {
      throw new Error(`Topic directory not found: ${topicClean}`);
    }

    // Construct the correct file path
    const contentPath = join(
      process.cwd(),
      "public",
      "content",
      type,
      originalTopicDir,
      `${articleName}.md`
    );
    const fileContents = await readFile(contentPath, "utf8");

    // Parse frontmatter and content
    const { data, content } = await import("gray-matter").then((mod) =>
      mod.default(fileContents)
    );

    const meta: ContentMeta = {
      title: data.title || articleName,
      date: data.date || new Date().toISOString(),
      description: data.description,
      tags: data.tags,
    };

    return { meta, content };
  } catch (error) {
    console.error(`Error reading content:`, error);
    return {
      meta: {
        title: "Not Found",
        date: new Date().toISOString(),
        description: "Content not found",
        tags: [],
      },
      content: "# Content Not Found\nThe requested content could not be found.",
    };
  }
}

export default async function ContentPage({ params }: PageProps) {
  const { type, slug } = params;
  const { meta, content } = await getContent(
    type as "articles" | "tutorials" | "docs",
    slug
  );

  const { content: mdxContent } = await compileMDX({
    source: content,
    options: {
      mdxOptions: {
        remarkPlugins: [remarkGfm],
        format: "mdx",
      },
    },
  });

  return (
    <PageShell title={meta.title} intro={meta.description}>
      {meta.tags && meta.tags.length > 0 && (
        <ul className="-mt-6 mb-12 flex flex-wrap gap-2">
          {meta.tags.map((tag) => (
            <li key={tag} className="rounded-full bg-lighterBackground px-3 py-1 text-sm text-moss">
              {tag}
            </li>
          ))}
        </ul>
      )}
      <article className="orb prose prose-lg prose-invert max-w-[70ch] break-words prose-headings:font-display prose-headings:text-cream prose-p:text-moss prose-a:text-spring prose-strong:text-cream prose-code:text-cream prose-li:text-moss">
        {mdxContent}
      </article>
    </PageShell>
  );
}
