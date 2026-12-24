// Guarda o planner no celular pra abrir sem internet. Troque a versão quando publicar mudanças.
const V = "planner-v3";
const FILES = ["./", "./manifest.webmanifest", "./fonts/gabarito.woff2", "./fonts/atkinson-400.woff2", "./fonts/atkinson-700.woff2",
  "./icons/apple-touch-icon.png", "./icons/icon-192.png", "./icons/icon-512.png"];
self.addEventListener("install", e => { e.waitUntil(caches.open(V).then(c => c.addAll(FILES))); self.skipWaiting(); });
self.addEventListener("activate", e => {
  e.waitUntil(caches.keys().then(ks => Promise.all(ks.filter(k => k.startsWith("planner-") && k !== V).map(k => caches.delete(k)))).then(() => self.clients.claim()));
});
self.addEventListener("fetch", e => {
  const r = e.request;
  if (r.method !== "GET" || new URL(r.url).origin !== location.origin) return;
  if (r.mode === "navigate") {
    e.respondWith(fetch(r).then(res => { if (res.ok) { const c = res.clone(); caches.open(V).then(x => x.put("./", c)); } return res; })
      .catch(() => caches.open(V).then(c => c.match("./"))));
    return;
  }
  e.respondWith(caches.match(r).then(hit => hit || fetch(r)));
});
