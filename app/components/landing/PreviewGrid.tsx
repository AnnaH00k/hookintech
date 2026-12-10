import type { Preview } from "@/data/previews";
import SitePreview from "./SitePreview";

/** Smaller projects, two in a row. */
export default function PreviewGrid({ previews }: { previews: Preview[] }) {
  return (
    <ul className="grid gap-x-8 gap-y-10 sm:grid-cols-2">
      {previews.map((preview) => (
        <li key={preview.file}>
          <SitePreview preview={preview} />
          <h3 className="mt-4 text-xl font-semibold text-cream">{preview.name}</h3>
          <p className="text-moss">{preview.description}</p>
        </li>
      ))}
    </ul>
  );
}
