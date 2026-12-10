import { ReactNode } from "react";

/**
 * Lets a soft band of light glide over its children, which should be a bright copy of what lies below.
 * Only transforms move (the band one way, its content the other), so the browser never has to repaint.
 */
export default function Shimmer({ children }: { children: ReactNode }) {
  return (
    <div aria-hidden className="absolute inset-0 overflow-hidden">
      <div className="shimmer-band absolute inset-0">
        <div className="shimmer-content absolute inset-0">{children}</div>
      </div>
    </div>
  );
}
