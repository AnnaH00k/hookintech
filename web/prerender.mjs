// Saves every page of the built website as finished HTML, so that search engines can read it.
//
// node web/prerender.mjs [base path]
//
// The base path is the folder of the web server that the site lives in, such as /hookintech. The
// result is in web/build/site. Needs Chrome, in its usual place or where CHROME points to.
import { execFile } from "node:child_process";
import { cpSync, createReadStream, existsSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import http from "node:http";
import { tmpdir } from "node:os";
import path from "node:path";
import { promisify } from "node:util";

const ADDRESS = "https://hookintech.com";
const CONTENT_TYPES = { html: "text/html", js: "text/javascript", css: "text/css", woff2: "font/woff2", svg: "image/svg+xml" };

const web = import.meta.dirname;
const site = path.join(web, "build/site");
const base = `/${(process.argv[2] ?? "").replace(/^\/|\/$/g, "")}/`.replace("//", "/");

const chrome = [
  process.env.CHROME,
  "C:/Program Files/Google/Chrome/Application/chrome.exe",
  "/usr/bin/google-chrome",
  "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
].find((file) => file && existsSync(file));
if (!chrome) throw new Error("Chrome was not found. Set CHROME to its path.");

rmSync(site, { recursive: true, force: true });
cpSync(path.join(web, "build/dist/js/productionExecutable"), site, {
  recursive: true,
  filter: (file) => !file.endsWith(".map") && !file.endsWith("composeResources"),
});

// Pages of other sites do not change with the base path, as theirs starts with https.
const template = readFileSync(path.join(site, "index.html"), "utf8")
  .replace('data-base="/"', `data-base="${base}"`)
  .replaceAll(/(href|src)="\/(?!\/)/g, `$1="${base}`);

const server = http.createServer((request, response) => {
  const name = decodeURIComponent(new URL(request.url, "http://localhost").pathname).slice(base.length);
  const file = path.join(site, name);
  const type = CONTENT_TYPES[path.extname(file).slice(1)];
  if (name && existsSync(file) && path.extname(file)) {
    response.writeHead(200, type ? { "content-type": type } : {});
    createReadStream(file).pipe(response);
  } else {
    response.writeHead(200, { "content-type": "text/html; charset=utf-8" });
    response.end(template);
  }
});
await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));

const profile = mkdtempSync(path.join(tmpdir(), "prerender-"));

/** The HTML of a page, after its scripts have run. */
async function render(name) {
  const { stdout } = await promisify(execFile)(
    chrome,
    [
      "--headless",
      "--disable-gpu",
      "--no-sandbox",
      "--no-first-run",
      "--force-prefers-reduced-motion",
      "--virtual-time-budget=5000",
      "--window-size=1280,900",
      `--user-data-dir=${profile}`,
      "--dump-dom",
      `http://127.0.0.1:${server.address().port}${base}${name}?prerender`,
    ],
    { maxBuffer: 32 * 1024 * 1024, timeout: 120_000 },
  );
  if (!stdout.includes("<h1")) throw new Error(`The page "${name}" has no heading. Did its script fail?`);
  return stdout;
}

const home = await render("");
const listOfPages = / data-pages="([^"]*)"/;
const listOfFormerPages = / data-former-pages="([^"]*)"/;
const pages = home.match(listOfPages)[1].split(",");
// Addresses that pages had before. They name the new one as the right one.
const formerPages = home.match(listOfFormerPages)[1].split(",");

const save = (name, html) =>
  writeFileSync(path.join(site, `${name}.html`), html.replace(listOfPages, "").replace(listOfFormerPages, ""));
save("index", home);
for (const name of [...pages, ...formerPages].filter(Boolean)) save(name, await render(name));
save("404", await render("404"));

const addresses = pages.map((name) => `  <url><loc>${ADDRESS}/${name}</loc></url>`);
writeFileSync(
  path.join(site, "sitemap.xml"),
  `<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
${addresses.join("\n")}
</urlset>
`,
);
writeFileSync(path.join(site, "robots.txt"), `User-agent: *\nAllow: /\nSitemap: ${ADDRESS}/sitemap.xml\n`);

server.close();
rmSync(profile, { recursive: true, force: true, maxRetries: 10, retryDelay: 200 });
console.log(`Saved ${pages.length + formerPages.length + 1} pages under ${base} in ${path.relative(process.cwd(), site)}`);
