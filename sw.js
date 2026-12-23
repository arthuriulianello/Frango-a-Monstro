// Guarda o app no celular pra abrir sem internet. Troque a versão quando publicar mudanças.
const V = "frango-v6";
const FILES = ["./", "./index.html", "./manifest.webmanifest", "./icons/apple-touch-icon.png", "./icons/icon-192.png", "./icons/icon-512.png", "./icons/favicon.png",
  "./fonts/bricolage.woff2", "./fonts/caveat.woff2", "./fonts/plexmono-400.woff2", "./fonts/plexmono-600.woff2", "./fonts/manrope.woff2", "./fonts/unbounded.woff2"];
self.addEventListener("install", e => { e.waitUntil(caches.open(V).then(c => c.addAll(FILES))); self.skipWaiting(); });
self.addEventListener("activate", e => {
  e.waitUntil(caches.keys().then(ks => Promise.all(ks.filter(k => k.startsWith("frango-") && k !== V).map(k => caches.delete(k)))).then(() => self.clients.claim()));
});
// página: tenta a internet primeiro (pra pegar atualizações) e cai pro guardado; resto: guardado primeiro
self.addEventListener("fetch", e => {
  const r = e.request;
  if (r.method !== "GET" || new URL(r.url).origin !== location.origin) return;
  if (new URL(r.url).pathname.includes("/planner/")) return; // o planner tem o próprio sw.js
  if (r.mode === "navigate") {
    e.respondWith(fetch(r).then(res => { const c = res.clone(); caches.open(V).then(x => x.put("./index.html", c)); return res; })
      .catch(() => caches.match("./index.html")));
    return;
  }
  e.respondWith(caches.match(r).then(hit => hit || fetch(r)));
});
