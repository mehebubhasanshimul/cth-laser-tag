# CTH Laser Tag 3D 

Original AR-style laser tag game by **MEHEBUB HASAN SHIMUL · CYBER TEAM HELP**.
Inspired by the laser-tag genre only — no copied code, assets, name or artwork.
Version **2.6.0** — same game in the browser and in the Android app.

## Features
- Camera background (getUserMedia, rear camera preferred) with animated aurora fallback if denied
- Gyro aiming (deviceorientation) + drag aiming + tap-target shooting, green lock-on crosshair
- Solo Mode (virtual targets): virtual enemy silhouettes spawn in the camera view, boss every 3rd level, enemy return fire, hit particles
- Friends Mode (optional Person Detection): TensorFlow.js COCO-SSD (CDN, lite_mobilenet_v2) detects consenting friends on-device, draws player bounding boxes with a top-28% HEAD x2 zone vs body zone, approximate per-track HP/respawn and damage numbers; cartoon enemies are removed in this mode. Explicit consent checkbox/warning is required. Video is not uploaded or recorded. If camera/CDN/model loading fails, the game falls back to Virtual Mode
- FPS 3D gun + gloved-hands viewmodel built entirely from procedural Three.js geometry (boxes/cylinders/capsules/spheres), with idle sway, shoot recoil/muzzle flash, reload magazine animation and weapon-switch animation. No Sketchfab/CGTrader/TurboSquid, paid, or copyrighted model/texture assets. Three.js is MIT-licensed; Three.js r160 is bundled locally (`three.module.min.js`, MIT license header retained); if WebGL fails, the original SVG gun remains as fallback
- Pistol/rifle/sniper switching (different damage, fire rate, magazine), ammo counter, manual + auto reload
- Big animated score popups (+points, HEADSHOT/BODY SHOT), score, combo x8, health, 60s timer, levels (+15s/+25 HP on level up), best score saved
- WebAudio laser/hit/hurt sounds, vibration, pause (auto-pause when tab hidden), Bangla UI
- Beautiful glass HUD, animated home card, feature chips, how-to steps, PWA manifest + icon
- v1.4 graphics: particle explosions + shockwave rings, hit markers, floating damage numbers, headshot crits (x2), screen shake, scope zoom (button/Z, auto on sniper), day/sunset/night light effects (auto by clock or tap to cycle), animated gradient title/banner text, scanlines/vignette/corner brackets, digital AIM/FPS readout, enemy distance labels, weapon-color accent glow

## Play — browser (Vercel)
- This repo root is a static site: `index.html` + `icon.svg` + `manifest.json` + `vercel.json`.
- Deploy: import the repo at vercel.com/new (framework: Other, root directory: `./`, no build command).
- Camera works on the Vercel HTTPS URL; `vercel.json` sets `Permissions-Policy: camera=(self), gyroscope=(self)`.
- Locally: open `index.html` (camera needs HTTPS or localhost).

## Play — Android app
- `android/` is a WebView wrapper (package `com.cyberteamhelp.lasertag`) bundling the exact same
  `index.html`/`icon.svg`/`manifest.json` from the web version — keep them in sync when editing.
- Build with GitHub Actions: paste `docs/github-actions-build.yml` into `.github/workflows/build.yml`,
  then the APK is released as `app-debug.apk` (tag `v1.7.0`).
- Fullscreen immersive, portrait, keep-screen-on, camera permission requested in-app.
- Tested target: Redmi Note 12 5G (sunstone). Camera/gyro need real-phone confirmation.

## Honest limits
- This is camera-overlay AR style, not ARCore plane tracking.
- No multiplayer yet.
- Person Detection is approximate: COCO-SSD boxes can miss/merge people, tracking/HP is nearest-box based, and the head zone is the top portion of the box rather than face/head pose detection. Use only with consenting friends.

## v2.0.0 — crash fix + full 3D FPS
- Fixed HyperOS 'keeps stopping': no camera permission at launch, assets served via WebViewAssetLoader (https secure origin, no file:// universal access), renderer-process-gone recovery, guarded lifecycle/safe destroy, hardware acceleration + largeHeap.
- Full 3D FPS arena (Three.js): night arena, buildings/crates/trees, robot enemies + boss waves, headshot x2, joystick move + drag look + jump, 3 weapons with reload, particles/tracer/muzzle flash. Camera background is optional (menu button); person-detection/TF.js removed for stability.

## v2.1.0 — camera mode fixed
- Camera mode is now truly camera-only: no robot enemies, no 3D arena/background — only the live camera feed with the procedural hands+gun overlay.
- Person detection restored in camera mode (TensorFlow.js COCO-SSD lite_mobilenet_v2 via CDN, on-device, consent checkbox required, consenting friends only, no upload/recording): bounding boxes mapped through the object-fit:cover crop, top-28% HEAD x2 zone vs body, per-player HP bar, floating HEADSHOT/BODY damage numbers, DOWN + 5s respawn.
- Fallbacks: camera permission denied shows a clear Bangla message and stays on the menu (no silent arena switch); detector CDN/model failure keeps camera+hands/gun running with a status message. Exit () stops the camera stream and returns to the menu; 3D Arena mode unchanged.

## v2.2.0 — lobby, gun box, gun market, settings
- Lobby screen: editable player name, level/best score, coin balance, mode buttons, bottom nav (Gun Box / Gun Market / Settings).
- Coins (localStorage, no real money): earn on robot kills (+20, boss +100), wave clear (+50), camera-mode player DOWN (+30), daily free +100. Starter balance 500.
- Gun Box inventory: owned weapons + skins, tap to select/equip; in-game weapon bar shows owned weapons only.
- Gun Market: unlock SMG (800) and Shotgun (1200) plus 5 gun skins (Neon Blue/Gold/Pink/Toxic Green/Royal Purple) that recolor the 3D gun accent/body; insufficient-coins message.
- Settings: graphics quality Low/Medium/High (pixel ratio + shadows), sound on/off, vibration on/off, aim sensitivity slider, save reset. All persisted.

## v2.3.0 — reliable camera + fullscreen pro UI
- Fixed the camera permission race: JS now waits for Android's permission result (native bridge callback) before `getUserMedia`; WebView permission requests also trigger the Android dialog instead of being denied. Camera stream retries HD rear → rear → any camera, waits for metadata/`play()`, and the person-detector preloads when consent is ticked with one automatic retry.
- True fullscreen app: immersive sticky system-bar hiding (re-applied on focus/resume), display-cutout short-edges, `100dvw/100dvh` layout, safe-area-aware controls, web fullscreen + landscape lock attempt.
- Gorgeous pro lobby: animated gradient title, feature chips, glass/neon cards and buttons, landscape-compact layout. Camera mode stays camera-only — no cartoon enemies, no 3D background; only live camera + procedural hands (fingers/sleeves)/gun + on-device person detection with HEAD x2/body damage. Consent checkbox required; no upload/recording.

## v2.4.0 — borderless camera + realistic viewmodel + bullet effects
- Camera mode is fully borderless: the live camera fills the display with no frame, and person detection no longer draws a bounding-box rectangle or filled head zone. A small floating player marker, tiny head/body aim dots and a slim HP pill are the only detection overlays; HUD pills/buttons also lose their outlines in camera mode.
- More detailed procedural hand/gun viewmodel: segmented gloved fingers and thumbs, palms/knuckles, watch/cuff, top rail, optic with glass, iron sights, ejection port, selector, trigger/trigger guard, grip and magazine ribs, foregrip and muzzle brake. Skin/sleeve/detail materials are excluded from skin recoloring.
- Bullet effects: glowing tracer(s) from the muzzle to the crosshair (six pellets for shotgun), impact ring/particles, hit marker, ejected shell casing, recoil/muzzle flash and floating exact damage. Track boxes are smoothed between detections, the crosshair locks green over a detected person, and the smallest containing track is selected when people overlap. Head zone remains the top 28% for x2 damage; consenting friends only, on-device detection, no upload/recording.
- Team mode: choose RED or BLUE in the lobby before camera mode. Up to five consenting friends are tracked as P1–P5 and auto-balanced between teams (P1 is always an opposing-team target, then teams alternate), with red/blue markers, a live : team-score HUD, team points for enemy head/body hits and DOWNs, and a −25 friendly-fire penalty with no HP damage to your own team.

## v2.4.1 — 1 VS 1 mode
- Lobby camera-mode picker: TEAM 4-5 or 1 VS 1 (persisted). In 1 VS 1 only the single strongest detected opponent is tracked as P1 on the opposing team, with a  YOU : OPP score HUD, head/body damage points, DOWN round-win bonus and 5s respawn. Team mode remains P1–P5 with red/blue team score and friendly-fire penalty.

## v2.4.2 — Three.js performance optimization
- Engine remains Three.js r160 (MIT, bundled locally — no paid engine/assets). One merged requestAnimationFrame loop (camera overlay drawing no longer runs a second rAF), dynamic resolution scaling from measured FPS (drops pixel ratio when below ~42 FPS, recovers above ~57), lower pixel-ratio caps per quality setting, stencil buffer off, shadows off in camera mode, whole arena branches hidden in camera mode so they are not traversed/rendered, shared particle geometry/materials with a particle cap, and static viewmodel matrices merged by material (headless camera-mode draw calls 145 → 18, ~17.5k triangles). `window.__cthPerf` exposes fps/drawCalls/triangles/pixelRatio for testing.

## v2.5.0 — new logo/banner, HP 200, VICTORY, no emoji
- New generated logo/icon (neon crosshair + laser gun, CTH) used as Android launcher icon, favicon, lobby logo and developer card; new generated lobby banner background (neon laser arena, Bangladesh skyline) behind the lobby.
- No emoji anywhere in the UI: all icons are inline SVG, weapons show real SVG gun artwork per type (pistol/rifle/sniper/SMG/shotgun), skins show gradient swatches.
- HP 200 for the player and every detected opponent (label shows remaining HP). Camera damage scaled: pistol 24, rifle 16, SMG 14, shotgun 60, sniper 100, headshot x2 (sniper headshot = 200, one-shot DOWN).
- VICTORY WIN overlay with confetti and fanfare: 1 VS 1 opponent DOWN shows VICTORY + round-win count; team mode shows team VICTORY when all tracked opponents are down.
- Person detection preloads on app open (idle) with a warm-up inference and a lobby status line, so camera mode starts detecting immediately; first-ever load still needs internet for the CDN model.
- Professional angled button theme (Neon / Cyber Red / Gold in Settings), Features panel, developer card, graphics quality + FPS counter toggle, Realistic View FOV slider (60-92).
- Aim accuracy fix: shots use the union of the raw and smoothed detection boxes with a 26-54px aim-assist tolerance around the crosshair, so near-miss shots on a detected person register instead of MISS; head zone is the top 30%.

## v2.6.0 — user logo/banner + NOVA/ECHO/VEGA/HALCYON armory
- The user-supplied CTH LASER TAG artwork is now the app logo/icon and the lobby banner background. It is embedded as base64 in `assets.js` (binary files cannot be pushed through the GitHub connector); the Android build decodes it in `generateLauncherIcon` (android/app/build.gradle) into `mipmap-*/ic_launcher.png` + round icon, so the home-screen icon is the same artwork. `icon.png` (512), `lobby-banner.jpg` and `icon.svg` (embedded-PNG wrapper for favicon/PWA) carry the same image.
- Weapons are defined in `weapons.json` (id, name, icon, damage, unlocked, price, rate, mag, auto) and mirrored as `WEAPONS_JSON` in `index.html`. Nine weapons: pistol/rifle/sniper (unlocked), SMG, shotgun, plus new **NOVA** (damage 28, auto rifle, 1500), **ECHO** (damage 18, fastest SMG, 1000), **VEGA** (damage 120, sniper, 2000) and **HALCYON** (damage 80, gold shotgun, 1800). Headshot = damage x2 against HP 200.
- Real gun-skin icons: procedurally drawn PNG/WebP artwork per weapon in `weapons/<id>.png|.webp`, embedded as WebP data URIs in `assets.js` so web + APK both show them.
- Lobby shows the selected loadout card (icon, name, damage/headshot/mag) with a **START MATCH** button (camera TEAM / 1 VS 1, consent still required); 3D Arena remains available.
- Armory panel (formerly Gun Box) is a card grid of all 9 weapons with LOCKED/UNLOCKED tags, damage stats, unlock-by-coins and select; Market shows the same cards. Unlocks and the selected loadout persist in localStorage (`cthLaserTagV22`, migrated: default-unlocked weapons are always owned, invalid selections fall back safely).

## v2.7.0 (2026-12-21)
- Real procedural gun sounds per weapon type (crack + muzzle blast + thump + echo), reload/hit/headshot/kill/hurt/victory sounds. No copyrighted audio.
- In-app update popup: checks GitHub latest release, Update now / Later (once per version), manual check in Settings.
- Online room + invite: create room code, share invite link (WhatsApp/share sheet/clipboard), RED/BLUE roster.
- 1 VS 1 two phones: PeerJS WebRTC host-relay (MQTT public-broker fallback) syncs damage, DOWN/kill, HP, score, respawn between phones. Team room syncs roster/score. Internet required; local TEAM/1VS1 still works offline.
- Hand/gun real skin: carbon-fiber procedural texture, metalness/roughness, per-weapon proportions (sniper long, pistol compact).
- Gaming mode settings: one-tap gaming mode, gun volume, aim assist on/off + strength, crosshair color/size, plus existing quality/FPS/sensitivity/FOV/sound/vibration.
- Real pistol viewmodel: "Compact Sidearm Pistol" GLB, CC0 1.0, 3DAssets.dev (https://3dassets.dev/assets/fps-survival-forest-outpost-weapon-sidearm-pistol-afb8da46), embedded base64 in pistol-model.js; procedural hand/grip stays, procedural gun is fallback. Sketchfab FPS arms checked: downloads require Sketchfab login (not bypassed); popular FP Arms by DJMaesen is CC BY-NC (rejected); CC BY arms models also login-gated.

## v2.8.0 — HD full hands + reload animation
- Full two-hand viewmodel: both hands with 3-segment fingers, knuckles, nails, thumbs, wrists, forearms and camo sleeves (watch on support arm), gripping the gun in camera + arena mode.
- High-quality procedural textures (512px canvas): carbon-fiber weave, brushed/scratched metal, stippled polymer, skin, camo fabric and glove leather, with bump mapping and anisotropy; dedicated viewmodel key/rim/fill lighting so hands and gun skin stay clear.
- Reload animation per weapon: support hand leaves the foregrip, magazine pulls out, spare magazine inserts, slide/bolt racks (shotgun: shell load + pump), synced with reload sound steps. Idle sway/breathing, recoil kick, muzzle flash core, weapon-switch dip, Aim/Scope toggle (Z key) moving the gun to center.
- Graphics quality pixel-ratio caps raised (Medium 1.6x, High 2.2x, dynamic resolution still protects FPS). All v2.7 features kept: borderless camera, online room 1VS1, update popup, real gun sounds, armory, user logo, no emoji.

## v2.9.0 — human characters, sidebar app shell, HUD markers/minimap
- 3D arena robot enemies replaced with original procedural human characters: head/hair/cap, jacket+vest, articulated arms holding a gun, legs/shoes, team headband/armband, boss gold. Walk/idle/aim/hit-flinch animation. No Sketchfab/Free Fire assets copied — weapon types only inspired original procedural equivalents.
- Camera/arena viewmodel per-weapon shot animations: pistol slide, shotgun pump (support hand moves), sniper bolt, SMG fast cycle, rifle cycle, plus reload/recoil/aim/switch. 4 new guns: Tactical Pistol, Auto Shotgun, Pump Shotgun, Marksman (13 total).
- Professional sidebar navigation (Home/Play/Armory/Market/3D Arena/Camera/Room/Profile/Settings), mode cards, profile stats page, in-game side rail (menu/aim/weapon switch). Bottom serial nav removed.
- HUD: enemy markers with distance in meters (e.g. 42m) + HP bar, circular minimap with enemy dots/distance, crouch button (C key), colorful damage numbers + hitmarker, ammo HUD card. Settings toggles: markers, minimap, colorful hit effects.
- Android versionCode 20, versionName 2.9.0. Update popup checks GitHub latest release.

## v3.0.0 — home layout, long/short gun hands, city arena map
- Home: center only START MATCH / 3D ARENA খেলো / ক্যামেরা মোড; right panel consent checkbox, TEAM 4-5, 1 VS 1, আর্মরি, RED TEAM, BLUE TEAM, loadout. Left sidebar kept.
- Original procedural long-arm rifle viewmodel (long handguard/barrel, far support hand) and short-arm compact pistol viewmodel (short slide/body, support hand on grip). No Sketchfab assets downloaded or copied.
- Original city arena map: street with lane markings, sidewalks, window buildings, parked bus, striped barriers, crate stacks, street lights. No copied map assets.
- Android versionCode 21, versionName 3.0.0. Update popup checks GitHub latest release.
- Free3D weapons page checked 2026-12-22: listing shows no clear per-model CC0/commercial license, so no Free3D model was downloaded or copied. Guns remain original high-detail procedural viewmodels with 512px textures, laser/flashlight/controls/screws detail kit.

## v3.1.0 — tan tactical gloves, detailed pistol, Zombie Mode
- Original procedural viewmodel upgrade: tan tactical gloves/sleeves, detailed fingers with knuckle pads and stitching gripping the gun (pistol + long guns).
- New original detailed pistol: iron sights (rear notch + front post red dot), rear/front slide serrations, ejection port, accessory rail, textured grip panels, animated slide recoil and magazine drop/insert on reload with support-hand choreography. No Sketchfab/Mixamo assets downloaded or embedded (login/copyright) — all geometry is original code.
- Zombie Mode (sidebar + profile mode card): original green zombie character with glowing eyes, open jaw/teeth, torn clothes, hunched walk, run when close, arms-forward claw attack, death fall animation, zombie waves and boss, green damage effects, markers/minimap support.
- v3.1.1 offline/fast detection: TensorFlow.js + COCO-SSD libs bundled locally (no CDN), detection model downloaded into APK assets at build time (~18MB, Apache-2.0) so person detection works offline in the app; web version caches shell+model via service worker after first load. Preload starts immediately on app open, inference on downscaled frame with dynamic resolution (224-384px) and 50ms loop.

## v3.2.0 — visible zombie mode + daytime city + bigger gloves
- Prominent green "জম্বি মোড" button in home center; one tap starts zombie wave immediately with zombies spawning in front of the player (6.5-17m), bigger green detailed zombies (torn clothes, claws, glowing eyes, walk/run/attack/death).
- Daytime city arena: blue sky/clouds/sun, asphalt road texture with lane markings, concrete sidewalks, building facades with windows/balconies/AC/shop signs/awnings on all street faces, detailed bus (windshield/route sign/headlights/mirrors), wood crates, leafy trees. Night grid floor and solid yellow wall removed.
- Viewmodel: larger tan tactical gloves with wrapped fingers gripping pistol/rifle, sleeves, metal gun textures, sights/scope; neon accent strip removed.
- Enemy markers limited to nearest 5 to avoid overlap. Fast offline person detection unchanged (bundled TF.js/COCO-SSD + APK model).
- Verified headless screenshots: home zombie button, zombie wave close, pistol + rifle viewmodels (screenshot-v32-*.png). Real-phone test pending.
