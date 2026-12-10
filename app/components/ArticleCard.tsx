import Card, { CardTitle } from "./Card";

interface ArticleCardProps {
  title: string;
  description?: string;
  tags?: string[];
  href: string;
}

export default function ArticleCard({ title, description, tags = [], href }: ArticleCardProps) {
  return (
    <Card href={href}>
      <CardTitle>{title}</CardTitle>
      {description && <p className="mt-1 break-words text-moss">{description}</p>}
      {tags.length > 0 && (
        <ul className="mt-4 flex flex-wrap gap-2">
          {tags.map((tag) => (
            <li key={tag} className="rounded-full bg-lighterBackground px-2.5 py-1 text-sm text-moss">
              {tag}
            </li>
          ))}
        </ul>
      )}
    </Card>
  );
}
