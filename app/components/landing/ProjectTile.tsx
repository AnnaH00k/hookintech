"use client";

import { useEffect, useRef } from "react";
import type { Showcase } from "@/data/showcases";
import SiteScreen from "./SiteScreen";

/** One project of the carousel. */
export default function ProjectTile({
  project,
  isPlaying,
  onOpen,
}: {
  project: Showcase;
  isPlaying: boolean;
  onOpen: (tile: HTMLElement) => void;
}) {
  const videoRef = useRef<HTMLVideoElement>(null);
  const canvasRef = useRef<HTMLCanvasElement>(null);

  useEffect(() => {
    const video = videoRef.current;
    if (!video) return;
    video.muted = true;
    if (isPlaying) video.play().catch(() => undefined);
    else video.pause();
  }, [isPlaying]);

  // With several videos on a page, Chrome slows everything down to their 30 frames per second.
  // So a canvas shows the frames, and the video itself is hidden.
  useEffect(() => {
    const video = videoRef.current;
    const canvas = canvasRef.current;
    const context = canvas?.getContext("2d");
    if (
      !video ||
      !canvas ||
      !context ||
      !("requestVideoFrameCallback" in video)
    )
      return;
    const draw = () => {
      if (canvas.width !== video.videoWidth) {
        canvas.width = video.videoWidth;
        canvas.height = video.videoHeight;
      }
      context.drawImage(video, 0, 0);
      video.style.visibility = "hidden";
      request = video.requestVideoFrameCallback(draw);
    };
    let request = video.requestVideoFrameCallback(draw);
    return () => {
      video.cancelVideoFrameCallback(request);
      video.style.visibility = "";
    };
  }, []);

  return (
    <button
      type="button"
      aria-haspopup="dialog"
      onClick={({ currentTarget }) => onOpen(currentTarget)}
      className="wall-tile group block w-full select-none text-left focus-visible:outline-none"
    >
      <span className="relative block aspect-[16/10] overflow-hidden rounded-lg border border-edge bg-lighterBackground transition-colors group-hover:border-moss group-focus-visible:border-shimmer">
        <SiteScreen preview={project.preview} videoRef={videoRef} />
        <canvas
          ref={canvasRef}
          className="absolute inset-0 h-full w-full object-cover"
        />
      </span>
      <span className="orb mt-3 block w-fit">
        <span className="block font-display text-lg font-bold leading-tight text-cream group-hover:text-shimmer group-focus-visible:text-shimmer sm:text-xl">
          {project.name}
        </span>
        <span className="block text-sm leading-snug text-moss">
          {project.preview.description}
        </span>
      </span>
    </button>
  );
}
