"use client";

import { Pause, Play } from "@phosphor-icons/react/dist/ssr";
import { useEffect, useRef, useState } from "react";
import type { Preview } from "@/data/previews";
import SiteScreen from "./SiteScreen";

/** Share of the video that must be in view before it plays. */
const IN_VIEW = 0.35;

/** A website in a browser frame, scrolling slowly as a silent video. A click opens the site. */
export default function SitePreview({ preview }: { preview: Preview }) {
  const { name, url, address } = preview;
  const videoRef = useRef<HTMLVideoElement>(null);
  const [isPlaying, setIsPlaying] = useState(false);
  /** Set once the visitor used the button. Their choice then beats autoplay. */
  const choice = useRef<"play" | "pause" | null>(null);

  useEffect(() => {
    const video = videoRef.current;
    if (!video) return;
    video.muted = true;
    const prefersStill = window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    const observer = new IntersectionObserver(
      ([{ isIntersecting }]) => {
        const mayPlay = choice.current ? choice.current === "play" : !prefersStill;
        if (isIntersecting && mayPlay) video.play().catch(() => undefined);
        else video.pause();
      },
      { threshold: IN_VIEW }
    );
    observer.observe(video);
    return () => observer.disconnect();
  }, []);

  const toggle = () => {
    const video = videoRef.current;
    if (!video) return;
    choice.current = video.paused ? "play" : "pause";
    if (video.paused) video.play().catch(() => undefined);
    else video.pause();
  };

  const Icon = isPlaying ? Pause : Play;

  return (
    <div className="trace-card rounded-xl border border-edge bg-lighterBackground shadow-2xl shadow-black transition-colors hover:border-greeny">
      <a
        href={url}
        target="_blank"
        rel="noopener"
        aria-label={`Open ${name}`}
        className="block focus-visible:outline focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-cream"
      >
        <span className="block truncate px-4 py-2 text-center text-sm text-moss">{address}</span>
        <span className="relative block aspect-[16/10]">
          <SiteScreen preview={preview} videoRef={videoRef} onPlayingChange={setIsPlaying} />
        </span>
      </a>
      <button
        type="button"
        onClick={toggle}
        aria-label={`${isPlaying ? "Pause" : "Play"} the ${name} video`}
        className="absolute bottom-3 right-3 grid h-11 w-11 place-items-center rounded-full bg-background/80 text-cream transition-colors hover:bg-background focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream"
      >
        <Icon size={20} weight="fill" />
      </button>
    </div>
  );
}
