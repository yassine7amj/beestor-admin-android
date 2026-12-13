// Beestor service worker – app-shell caching so the store opens offline.
// Bump CACHE to force clients to pick up a new version after a deploy.
const CACHE = "beestor-v56";
const ASSETS = [
  "/",
  "/index.html",
  "/offline.html",
  "/assets/css/store-responsive.css?v=32",
  "/assets/css/platform.css?v=5",
  "/assets/js/ui-polish.js?v=12",
  "/assets/js/platform.js?v=3",
  "/manifest.webmanifest",
  "/favicon.svg",
  "/assets/img/logo.png",
  "/assets/img/logo-dash.png?v=1",
  "/assets/js/firebase-config.js",
  "/assets/js/bs-store.js",
  "/assets/js/bs-auth.js",
];

self.addEventListener("install", (e) => {
  e.waitUntil(
    caches.open(CACHE)
      // cache:"reload" bypasses the browser HTTP cache so a stale copy can
      // never be re-cached here (that is how an old frozen ui-polish.js
      // survived a deploy before).
      .then((c) => Promise.all(ASSETS.map((u) => c.add(new Request(u, { cache: "reload" })).catch(() => {}))))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener("activate", (e) => {
  e.waitUntil(
    caches.keys().then((keys) => {
      const stale = keys.filter((k) => k !== CACHE);
      // A leftover cache means this is an upgrade, not a first install.
      const isUpgrade = stale.length > 0;
      return Promise.all(stale.map((k) => caches.delete(k)))
        .then(() => self.clients.claim())
        .then(() => (isUpgrade ? self.clients.matchAll({ type: "window" }) : null))
        // Refresh every open tab exactly once per upgrade so it loads the new
        // build right away — members never need a manual reload.
        .then((clients) => {
          if (!clients) return;
          clients.forEach((c) => { try { c.navigate(c.url); } catch (err) {} });
        });
    })
  );
});

self.addEventListener("fetch", (e) => {
  const req = e.request;
  if (req.method !== "GET") return;
  const url = new URL(req.url);
  // Only handle same-origin requests (Firebase, fonts and the Lottie CDN pass through).
  if (url.origin !== self.location.origin) return;
  // Never cache the admin panel or the service worker itself.
  if (url.pathname.startsWith("/admin") || url.pathname === "/sw.js") return;

  // Navigation requests: network first, fall back to the cached offline page (then the shell).
  if (req.mode === "navigate") {
    e.respondWith(
      fetch(req).catch(() =>
        caches.match("/offline.html").then((off) => off || caches.match("/index.html"))
      )
    );
    return;
  }

  // Static assets: stale-while-revalidate.
  e.respondWith(
    caches.match(req).then((hit) => {
      const net = fetch(req)
        .then((res) => {
          if (res && res.status === 200 && res.type === "basic") {
            caches.open(CACHE).then((c) => c.put(req, res.clone()));
          }
          return res;
        })
        .catch(() => hit);
      return hit || net;
    })
  );
});
