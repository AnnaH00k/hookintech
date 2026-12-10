/**
 * Records the project websites as slow desktop scrolls, or as a click through their pages, for the previews on the site.
 *
 *   npm install --prefix <any folder> playwright ffmpeg-static
 *   node scripts/record-previews.mjs <that folder> [name ...]
 *
 * The tools stay out of the build on purpose: the website itself does not need them.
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

const OUTPUT = path.resolve("web/src/jsMain/resources/videos");
const VIEWPORT = { width: 1440, height: 900 };
const FPS = 30;
const PIXELS_PER_SECOND = 210;
const MAX_SECONDS = 40;
const REST_SECONDS = 1.5;

const counter = (n) => `button:has-text("Einfahrend") >> nth=${n}`;
const counterOut = (n) => `button:has-text("Ausfahrend") >> nth=${n}`;
const BACK = 'a[href$="/CountingSite"]';

/**
 * A site scrolls from top to bottom, unless it has `clicks`: elements a drawn mouse pointer clicks
 * on, one after the other. Links lead to the next page of the clip.
 */
const SITES = [
  { name: "azubiothek", url: "https://azubiothek.app", colorScheme: "dark" },
  { name: "challengor", url: "https://challengor.app" },
  { name: "fabapp", url: "https://annah00k.github.io/fabapp-website/" },
  { name: "co2-zone", url: "https://annah00k.github.io/co2-zone/en" },
  { name: "counting-site", url: "https://annah00k.github.io/CountingSite/",
    clicks: [
      'a[href$="/streetCounter"]', counter(2), counter(2), counterOut(2), counter(0), counterOut(3), BACK,
      'a[href$="/easyCounter"]', counter(0), counter(0), counter(0), counterOut(0), BACK,
      'a[href$="/trainCounter"]', counter(0), counter(0), counter(5), counterOut(6), counter(15), BACK,
    ],
  },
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

const SECONDS_TO_MOVE = 0.55;
const SECONDS_AFTER_CLICK = 0.3;
const SECONDS_AFTER_LINK = 0.9;

/** Draws the mouse pointer, which screenshots leave out. Pressed, it shrinks and gets a ring. */
const drawPointer = ({ x, y, isPressed }) => {
  let pointer = document.getElementById("recorded-pointer");
  if (!pointer) {
    pointer = document.createElement("div");
    pointer.id = "recorded-pointer";
    pointer.innerHTML =
      '<svg width="34" height="34" viewBox="0 0 24 24" style="position:absolute;left:-4px;top:-3px"><path d="M3 2l7 19 2.6-7.6L20 11z" fill="#fff" stroke="#111" stroke-width="1.4" stroke-linejoin="round"/></svg>' +
      '<i style="position:absolute;left:-24px;top:-24px;width:48px;height:48px;border-radius:50%;box-sizing:border-box;border:3px solid #fff;background:#fff3"></i>';
    pointer.style.cssText = "position:fixed;left:0;top:0;z-index:2147483647;pointer-events:none";
    // Outside of body, where the site's own rendering does not remove it.
    document.documentElement.append(pointer);
  }
  pointer.style.transform = `translate(${x}px, ${y}px)`;
  pointer.querySelector("svg").style.transform = isPressed ? "scale(0.85)" : "";
  pointer.querySelector("i").style.opacity = isPressed ? "1" : "0";
};

/** Moves a drawn pointer from element to element and clicks. `capture` takes one frame. */
async function clickThrough(page, clicks, capture) {
  let pointer = { x: VIEWPORT.width * 0.5, y: VIEWPORT.height * 0.85 };
  const show = async (seconds, isPressed = false) => {
    for (let frame = 0; frame < Math.round(seconds * FPS); frame++) {
      await page.evaluate(drawPointer, { ...pointer, isPressed });
      await capture();
    }
  };
  await page.mouse.move(pointer.x, pointer.y);
  await show(REST_SECONDS);
  for (const selector of clicks) {
    const element = page.locator(selector);
    const box = await element.boundingBox();
    if (!box) throw new Error(`cannot see ${selector}`);
    const from = pointer;
    const to = { x: box.x + box.width / 2, y: box.y + box.height / 2 };
    const frames = Math.hypot(to.x - from.x, to.y - from.y) < 5 ? 0 : Math.round(SECONDS_TO_MOVE * FPS);
    for (let frame = 1; frame <= frames; frame++) {
      const part = (1 - Math.cos((Math.PI * frame) / frames)) / 2;
      pointer = { x: from.x + (to.x - from.x) * part, y: from.y + (to.y - from.y) * part };
      await page.mouse.move(pointer.x, pointer.y);
      await show(1 / FPS);
    }
    const isLink = await element.evaluate(({ tagName }) => tagName === "A");
    const before = page.url();
    await page.mouse.down();
    await show(0.14, true);
    await page.mouse.up();
    // The next page may load as long as it likes, the video does not show the wait.
    if (isLink) {
      await page.waitForURL((address) => address.href !== before, { waitUntil: "commit" });
      await page.waitForTimeout(800);
    }
    await show(isLink ? SECONDS_AFTER_LINK : SECONDS_AFTER_CLICK);
  }
  await show(REST_SECONDS);
}

async function scrollThrough(page, capture) {
  const distance = await page.evaluate(() => document.documentElement.scrollHeight - innerHeight);
  const scrollSeconds = Math.min(MAX_SECONDS, distance / PIXELS_PER_SECOND);
  const travel = Math.min(distance, scrollSeconds * PIXELS_PER_SECOND);
  const frames = Math.round((scrollSeconds + 2 * REST_SECONDS) * FPS);
  for (let frame = 0; frame < frames; frame++) {
    const elapsed = frame / FPS - REST_SECONDS;
    const progress = Math.min(1, Math.max(0, elapsed / scrollSeconds));
    await capture(travel * soften(progress));
  }
}

async function record(browser, { name, url, clicks, colorScheme }) {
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

  const lossless = file("mkv");
  const { stdin, done } = run([
    "-f", "image2pipe", "-c:v", "mjpeg", "-framerate", String(FPS), "-i", "-",
    "-vf", "scale=1280:800:flags=lanczos", "-c:v", "libx264", "-crf", "8", "-preset", "veryfast", lossless,
  ]);

  await page.clock.pauseAt(new Date(Date.now() + 60000));
  let total = 0;
  const capture = async (top = 0) => {
    await page.evaluate(showFrame, { top, step: 1000 / FPS });
    await page.clock.runFor(Math.round(1000 / FPS));
    const jpeg = await page.screenshot({ type: "jpeg", quality: 92 });
    if (!stdin.write(jpeg)) await new Promise((resolve) => stdin.once("drain", resolve));
    total++;
  };

  if (clicks) await clickThrough(page, clicks, capture);
  else await scrollThrough(page, capture);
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
