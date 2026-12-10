import { RefObject } from "react";
import type { Preview } from "@/data/previews";
import { getAssetPath } from "@/utils/pathUtils";

/** A website as a silent, slowly scrolling video. Fills its parent. */
export default function SiteScreen({
  preview: { file },
  videoRef,
  onPlayingChange,
}: {
  preview: Preview;
  videoRef: RefObject<HTMLVideoElement>;
  onPlayingChange?: (isPlaying: boolean) => void;
}) {
  const path = `/videos/${file}`;
  return (
    <video
      ref={videoRef}
      className="absolute inset-0 h-full w-full object-cover"
      poster={getAssetPath(`${path}.webp`)}
      preload="none"
      muted
      loop
      playsInline
      onPlay={() => onPlayingChange?.(true)}
      onPause={() => onPlayingChange?.(false)}
    >
      <source src={getAssetPath(`${path}.webm`)} type="video/webm" />
      <source src={getAssetPath(`${path}.mp4`)} type="video/mp4" />
    </video>
  );
}
