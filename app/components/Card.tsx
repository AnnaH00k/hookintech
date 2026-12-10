import Link from "next/link";
import { ReactNode } from "react";

const BASE = "block h-full rounded-xl border border-edge bg-panel p-6";

/** A box on the circuit board. With `href` it is a link and lights up. */
export default function Card({
  href,
  className = "",
  children,
}: {
  href?: string;
  className?: string;
  children: ReactNode;
}) {
  if (!href) return <div className={`${BASE} ${className}`}>{children}</div>;
  return (
    <Link
      href={href}
      {...(href.startsWith("http") && { target: "_blank", rel: "noopener" })}
      className={`${BASE} trace-card transition-colors hover:border-greeny hover:bg-lighterBackground focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-cream ${className}`}
    >
      {children}
    </Link>
  );
}

export const CardTitle = ({ children }: { children: ReactNode }) => (
  <h3 className="text-lg font-semibold text-cream break-words">{children}</h3>
);
