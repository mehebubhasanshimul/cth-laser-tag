// CTH Laser Tag offline cache v3.2.0
const CACHE='cth-laser-v311';
const SHELL=['./','index.html','assets.js','pistol-model.js','three.module.min.js','tf.min.js','coco-ssd.min.js','peerjs.min.js','gltf-loader.js','buffer-geometry-utils.js','manifest.json','icon.svg','weapons.json'];
self.addEventListener('install',e=>{e.waitUntil(caches.open(CACHE).then(c=>c.addAll(SHELL)).then(()=>self.skipWaiting()))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(ks=>Promise.all(ks.filter(k=>k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{
 if(e.request.method!=='GET')return;
 e.respondWith(caches.match(e.request,{ignoreSearch:true}).then(hit=>{
  const net=fetch(e.request).then(r=>{if(r.ok){const cp=r.clone();caches.open(CACHE).then(c=>c.put(e.request,cp))}return r}).catch(()=>hit);
  return hit||net;
 }));
});
