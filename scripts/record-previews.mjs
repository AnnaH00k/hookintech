/**
 * Records the project websites as slow desktop scrolls for the previews on the site.
 *
 *   npm install --prefix <any folder> playwright ffmpeg-static
 *   node scripts/record-previews.mjs <that folder> [name ...]
 *
 * The tools stay out of package.json on purpose: the website itself does not need them.
 */
import { createRequire } from "node:module";
import { spawn } from "node:child_process";
import { mkdirSync, statSync, unlinkSync } from "node:fs";
import path from "node:path";

const [toolFolder, ...onlyNames] = process.argv.slice(2);
if (!toolFolder) throw new Error("Say where playwright and ffmpeg-static are installed.");
const require = createRequire(path.resolve(toolFolder, "package.json"));
const { chromium } = require("playwright");
const ffmpeg = require("ffmpeg-static");

const OUTPUT = path.resolve("public/videos");
const VIEWPORT = { width: 1440, height: 900 };
const FPS = 30;
const PIXELS_PER_SECOND = 210;
const MAX_SECONDS = 40;
const REST_SECONDS = 1.5;

/** `seconds` is for sites that fit on one screen: a clip of their animation. */
const SITES = [
  { name: "azubiothek", url: "https://azubiothek.app", colorScheme: "dark" },
  { name: "challengor", url: "https://challengor.app" },
  { name: "co2-zone", url: "https://annah00k.github.io/co2-zone/en" },
  { name: "counting-site", url: "https://annah00k.github.io/CountingSite/", seconds: 10 },
];

const run = (args) => {
  const child = spawn(ffmpeg, ["-y", "-loglevel", "error", ...args], {
    stdio: ["pipe", "inherit", "inherit"],
  });
  const done = new Promise((resolve, reject) =>
    child.on("close", (code) => (code ? reject(new Error(`ffmpeg ended with ${code}`)) : resolve()))
  );
  return { stdin: child.stdin, done };
};

/** Even speed, with a soft start and stop. */
const soften = (t) => {
  const edge = 0.06;
  const full = 1 - edge;
  if (t < edge) return (t * t) / (2 * edge) / full;
  if (t > 1 - edge) return 1 - ((1 - t) * (1 - t)) / (2 * edge) / full;
  return (t - edge / 2) / full;
};

/** Advances CSS animations by hand, so they run at normal speed however long a screenshot takes. */
const showFrame = ({ top, step }) => {
  window.scrollTo({ top, behavior: "instant" });
  for (const animation of document.getAnimations()) {
    if (animation.timeline !== document.timeline) continue;
    const isOver = animation.playState === "finished" || animation.playState === "idle";
    if (isOver) continue;
    animation.pause();
    const end = animation.effect?.getComputedTiming().endTime ?? Infinity;
    const next = Number(animation.currentTime ?? 0) + step;
    if (next >= end) animation.finish();
    else animation.currentTime = next;
  }
};

async function record(browser, { name, url, seconds, colorScheme }) {
  const page = await browser.newPage({ viewport: VIEWPORT, colorScheme });
  await page.clock.install();
  await page.goto(url, { waitUntil: "load", timeout: 60000 });
  await page.waitForTimeout(3000);
  for (const label of ["Ablehnen", "Decline"]) {
    const button = page.getByRole("button", { name: label, exact: true });
    if (await button.isVisible().catch(() => false)) await button.click();
  }
  await page.waitForTimeout(2500);

  const file = (extension) => path.join(OUTPUT, `${name}.${extension}`);
  const png = await page.screenshot();
  const poster = run(["-f", "image2pipe", "-i", "-", "-vf", "scale=1280:-2", "-quality", "82", file("webp")]);
  poster.stdin.end(png);
  await poster.done;

  const distance = await page.evaluate(() => document.documentElement.scrollHeight - innerHeight);
  const scrollSeconds = seconds ?? Math.min(MAX_SECONDS, distance / PIXELS_PER_SECOND);
  const travel = seconds ? 0 : Math.min(distance, scrollSeconds * PIXELS_PER_SECOND);
  const total = Math.round((scrollSeconds + (travel ? 2 * REST_SECONDS : 0)) * FPS);
  const lossless = file("mkv");
  const { stdin, done } = run([
    "-f", "image2pipe", "-c:v", "mjpeg", "-framerate", String(FPS), "-i", "-",
    "-vf", "scale=1280:800:flags=lanczos", "-c:v", "libx264", "-crf", "8", "-preset", "veryfast", lossless,
  ]);

  await page.clock.pauseAt(new Date(Date.now() + 60000));
  for (let frame = 0; frame < total; frame++) {
    const elapsed = frame / FPS - (travel ? REST_SECONDS : 0);
    const progress = Math.min(1, Math.max(0, elapsed / scrollSeconds));
    await page.evaluate(showFrame, { top: travel * soften(progress), step: 1000 / FPS });
    await page.clock.runFor(Math.round(1000 / FPS));
    const jpeg = await page.screenshot({ type: "jpeg", quality: 92 });
    if (!stdin.write(jpeg)) await new Promise((resolve) => stdin.once("drain", resolve));
  }
  stdin.end();
  await done;
  await page.close();

  // Fade at both ends, so the loop starts over without a jump.
  const length = total / FPS;
  const fade = `fade=in:st=0:d=0.5,fade=out:st=${(length - 0.5).toFixed(2)}:d=0.5,format=yuv420p`;
  const bitrate = Math.floor((2.8 * 8 * 1024) / length);
  const cap = ["-maxrate", `${bitrate}k`, "-bufsize", `${bitrate * 2}k`];
  await run(["-i", lossless, "-vf", fade, "-c:v", "libx264", "-crf", "25", ...cap, "-preset", "slow",
    "-movflags", "+faststart", "-an", file("mp4")]).done;
  await run(["-i", lossless, "-vf", fade, "-c:v", "libvpx-vp9", "-crf", "34", "-b:v", `${bitrate}k`,
    "-row-mt", "1", "-cpu-used", "2", "-an", file("webm")]).done;
  unlinkSync(lossless);
  const size = (extension) => `${(statSync(file(extension)).size / 1e6).toFixed(1)} MB`;
  console.log(`${name}: ${length.toFixed(0)} s, mp4 ${size("mp4")}, webm ${size("webm")}`);
}

mkdirSync(OUTPUT, { recursive: true });
const browser = await chromium.launch();
for (const site of SITES) {
  if (onlyNames.length && !onlyNames.includes(site.name)) continue;
  await record(browser, site).catch((error) => console.error(`${site.name}: ${error.message}`));
}
await browser.close();
