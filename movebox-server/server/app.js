import express from "express";
import * as cheerio from "cheerio";

/**
 * Metadata-only Movebox adapter.
 *
 * Exposes Stremio add-on endpoints (manifest, catalog, meta). It never returns
 * stream URLs, download links or DRM data.
 */

const DEFAULT_BASE = "https://movebox.run";
const DEFAULT_CACHE_TTL_MS = 5 * 60 * 1000;
const FETCH_TIMEOUT_MS = 15000;
const PAGE_SIZE = 50;

const CATALOGS = [
  { type: "movie", id: "movebox_movies", name: "Movebox Movies" },
  { type: "series", id: "movebox_series", name: "Movebox Series" },
  { type: "series", id: "movebox_anime", name: "Movebox Anime" }
];

const manifest = {
  id: "com.akhil.movebox.metadata",
  version: "0.2.0",
  name: "Movebox Metadata",
  description:
    "Metadata-only catalogs and details sourced from publicly accessible Movebox pages. No playback streams.",
  logo: "https://movebox.run/favicon.ico",
  resources: ["catalog", "meta"],
  types: ["movie", "series"],
  idPrefixes: ["movebox:"],
  catalogs: CATALOGS.map((catalog) => ({
    type: catalog.type,
    id: catalog.id,
    name: catalog.name,
    extra: [
      { name: "search", isRequired: false },
      { name: "skip", isRequired: false }
    ]
  })),
  behaviorHints: {
    configurable: false,
    configurationRequired: false,
    adult: false,
    p2p: false
  }
};

function baseUrl() {
  return (process.env.MOVEBOX_BASE_URL || DEFAULT_BASE).replace(/\/+$/, "");
}

function cacheTtlMs() {
  const value = Number(process.env.CACHE_TTL_MS || DEFAULT_CACHE_TTL_MS);
  return Number.isFinite(value) && value > 0 ? value : DEFAULT_CACHE_TTL_MS;
}

const htmlCache = new Map();

async function fetchHtml(url) {
  const hit = htmlCache.get(url);
  if (hit && Date.now() - hit.at < cacheTtlMs()) return hit.html;

  const response = await fetch(url, {
    headers: {
      "user-agent": "MoveboxDualProvider/0.2 (metadata adapter)",
      accept: "text/html,application/xhtml+xml"
    },
    redirect: "follow",
    signal: AbortSignal.timeout(FETCH_TIMEOUT_MS)
  });
  if (!response.ok) throw new Error(`Movebox returned HTTP ${response.status}`);
  const html = await response.text();
  htmlCache.set(url, { at: Date.now(), html });

  // Keep the in-memory cache small in a serverless container.
  if (htmlCache.size > 20) {
    const oldest = [...htmlCache.entries()].sort((a, b) => a[1].at - b[1].at)[0];
    if (oldest) htmlCache.delete(oldest[0]);
  }
  return html;
}

function absoluteUrl(value) {
  if (!value) return null;
  try {
    return new URL(value, baseUrl()).href;
  } catch {
    return null;
  }
}

/** Maps a section heading such as "Popular Series" to movie / series / anime. */
function classifySection(label = "") {
  const value = String(label).toLowerCase();
  if (value.includes("adult")) return "excluded";
  if (value.includes("anime") || value.includes("animation")) return "anime";
  if (
    value.includes("series") ||
    value.includes("drama") ||
    value.includes("returning") ||
    value.includes("episode") ||
    value.includes("tv show") ||
    value.includes("season")
  ) {
    return "series";
  }
  return "movie";
}

function cleanCardTitle(value = "") {
  return String(value)
    .replace(/^go to\s+/i, "")
    .replace(/\s+detail page$/i, "")
    .replace(/\s*\[(English|Hindi|Dubbed|Sub|Subbed|Multi Audio)\]\s*$/i, "")
    .replace(/^\d+(?:\.\d+)?\s*/, "")
    .replace(/\s+/g, " ")
    .trim();
}

function sectionLabel($, element) {
  let node = $(element);
  for (let depth = 0; depth < 8 && node.length; depth += 1, node = node.parent()) {
    const title = node.find(".title").first().text().trim();
    if (title) return title;
    const heading = node.children("h2,h3,h4").first().text().trim();
    if (heading) return heading;
  }
  return "";
}

function parseHome(html) {
  const $ = cheerio.load(html);
  const found = new Map();

  $('a[href*="/detail/"]').each((_, element) => {
    const anchor = $(element);
    const href = anchor.attr("href");
    if (!href) return;

    const url = absoluteUrl(href);
    const slug = url?.match(/\/detail\/([^/?#]+)/)?.[1];
    if (!slug) return;

    const id = `movebox:${slug}`;
    if (found.has(id)) return;

    const title = cleanCardTitle(
      anchor.find("p.card-title-text, [class*='card-title']").first().text() ||
        anchor.attr("title") ||
        anchor.text()
    );
    if (!title || title.length > 180) return;

    const label = sectionLabel($, element);
    const kind = classifySection(label);
    if (kind === "excluded") return;

    const cardText = anchor.text().replace(/\s+/g, " ");
    const rating = anchor.find(".card-score").first().text().match(/\d(?:\.\d)?/)?.[0] || null;
    const year = cardText.match(/\b(19|20)\d{2}\b/)?.[0] || null;

    // Card covers are painted client-side, so catalog posters are usually null.
    const image = anchor.find("img").first();
    const poster = absoluteUrl(image.attr("data-src") || image.attr("src") || anchor.attr("data-poster"));

    const item = {
      id,
      type: kind === "movie" ? "movie" : "series",
      name: title,
      poster,
      posterShape: "poster",
      description: null,
      releaseInfo: year || undefined,
      imdbRating: rating || undefined,
      genres: kind === "anime" ? ["Anime"] : label ? [label] : [],
      links: [{ name: "Movebox page", category: "More information", url }]
    };
    found.set(id, item);
  });

  return [...found.values()];
}

function parseDetail(html, id) {
  const $ = cheerio.load(html);
  const title =
    $("meta[property='og:title']").attr("content")?.trim() ||
    $("h1").first().text().trim() ||
    $("title").text().trim();
  const description =
    $("meta[name='description']").attr("content")?.trim() ||
    $("meta[property='og:description']").attr("content")?.trim() ||
    null;
  const imageMeta =
    $("meta[property='og:image']").attr("content") || $("img").first().attr("src");
  const poster = absoluteUrl(imageMeta);

  const bodyText = $("body").text().replace(/\s+/g, " ");
  const year = bodyText.match(/\b(19|20)\d{2}\b/)?.[0] || null;
  const rating = bodyText.match(/\b([0-9](?:\.[0-9])?)\s*\/\s*10\b/)?.[1] || null;
  const genres = [
    ...new Set(
      $("a,span,li")
        .map((_, element) => $(element).text().trim())
        .get()
        .filter((text) =>
          /^(Action|Adventure|Animation|Anime|Comedy|Crime|Documentary|Drama|Family|Fantasy|History|Horror|Mystery|Romance|Sci-Fi|Thriller|War|Western)$/i.test(
            text
          )
        )
    )
  ];

  const hasEpisodes = /\bepisodes\b/i.test(bodyText);
  const cleanName = title
    .replace(/^watch\s+/i, "")
    .replace(/\s+streaming\s+online.*$/i, "")
    .replace(/\s*\|\s*Movebox.*$/i, "")
    .trim();
  return {
    id,
    type: hasEpisodes ? "series" : "movie",
    name: cleanName,
    poster,
    background: poster,
    description,
    releaseInfo: year,
    imdbRating: rating,
    genres,
    links: [
      {
        name: "Open Movebox page",
        category: "More information",
        url: `${baseUrl()}/detail/${id.replace(/^movebox:/, "")}`
      }
    ]
  };
}

/** Reads `search` and `skip` from the query string and from Stremio's path extras. */
function readExtras(req, rawExtra) {
  const extras = { ...req.query };
  const extra = String(rawExtra || "").replace(/\.json$/i, "");

  for (const part of extra.split("&")) {
    if (!part) continue;
    const index = part.indexOf("=");
    if (index < 0) continue;
    const key = decodeURIComponent(part.slice(0, index));
    const value = decodeURIComponent(part.slice(index + 1));
    if (extras[key] === undefined) extras[key] = value;
  }

  const search = String(extras.search ?? "").trim();
  const skip = Math.max(0, Number.parseInt(String(extras.skip ?? "0"), 10) || 0);
  return { search, skip };
}

async function homeItems() {
  return parseHome(await fetchHtml(`${baseUrl()}/`));
}

function routeId(value) {
  return String(value || "").replace(/\.json$/i, "");
}

export function createApp() {
  const app = express();
  app.disable("x-powered-by");

  app.use((_req, res, next) => {
    res.setHeader("Access-Control-Allow-Origin", "*");
    res.setHeader("Access-Control-Allow-Methods", "GET,HEAD,OPTIONS");
    res.setHeader("Access-Control-Allow-Headers", "Content-Type");
    next();
  });

  app.options(/.*/, (_req, res) => res.status(204).end());

  app.get("/", (_req, res) =>
    res.json({
      ok: true,
      service: "movebox-metadata-provider",
      mode: "metadata-only",
      manifest: "/manifest.json",
      health: "/health"
    })
  );

  app.get("/health", (_req, res) =>
    res.json({ ok: true, service: "movebox-metadata-provider", mode: "metadata-only" })
  );

  app.get("/manifest.json", (_req, res) => res.json(manifest));

  const catalogHandler = async (req, res) => {
    const type = routeId(req.params.type);
    const id = routeId(req.params.id);
    const { search, skip } = readExtras(req, req.params.extra);

    try {
      if (!["movie", "series"].includes(type)) {
        return res.status(400).json({ metas: [] });
      }
      if (!CATALOGS.some((catalog) => catalog.id === id && catalog.type === type)) {
        return res.status(404).json({ metas: [] });
      }

      let items = await homeItems();
      if (id === "movebox_movies") {
        items = items.filter((item) => item.type === "movie");
      } else if (id === "movebox_series") {
        items = items.filter(
          (item) => item.type === "series" && !item.genres.includes("Anime")
        );
      } else if (id === "movebox_anime") {
        items = items.filter((item) => item.genres.includes("Anime"));
      }

      if (search) {
        const needle = search.toLowerCase();
        items = items.filter((item) => item.name.toLowerCase().includes(needle));
      }

      res.setHeader("Cache-Control", "public, max-age=300, s-maxage=300, stale-while-revalidate=600");
      res.json({ metas: items.slice(skip, skip + PAGE_SIZE) });
    } catch (error) {
      res.status(502).json({
        metas: [],
        error: "Movebox metadata is temporarily unavailable",
        detail: error.message
      });
    }
  };

  const metaHandler = async (req, res) => {
    const type = routeId(req.params.type);
    const id = routeId(req.params.id);

    try {
      if (!["movie", "series"].includes(type) || !id.startsWith("movebox:")) {
        return res.status(400).json({ meta: null });
      }
      const slug = id.slice("movebox:".length);
      if (!/^[A-Za-z0-9._-]+$/.test(slug)) return res.status(400).json({ meta: null });

      const html = await fetchHtml(`${baseUrl()}/detail/${encodeURIComponent(slug)}`);
      const meta = parseDetail(html, id);
      if (!meta.name) return res.status(404).json({ meta: null });

      // No `videos` list and no stream URLs on purpose: metadata only.
      res.setHeader("Cache-Control", "public, max-age=300, s-maxage=300, stale-while-revalidate=600");
      res.json({ meta });
    } catch (error) {
      res.status(502).json({
        meta: null,
        error: "Unable to load Movebox metadata",
        detail: error.message
      });
    }
  };

  app.get("/catalog/:type/:id/:extra", catalogHandler);
  app.get("/catalog/:type/:id", catalogHandler);
  app.get("/meta/:type/:id/:extra", metaHandler);
  app.get("/meta/:type/:id", metaHandler);

  return app;
}

export default createApp();
