# AquaZen — Technical & Product Specification (`docs/SPEC.md`)

- **App ID:** `aquazen` (`com.pmdeveloper.aquazen`)
- **Product Name:** AquaZen: Cozy Liquid Sort / AquaZen: เกมเรียงสีน้ำ Cozy
- **Category:** Offline Casual Cozy Brain Puzzle Game (<5 MB, zero mid-level ad interruptions).
- **Monetization (`casual-game-hybrid-ads-iap`):**
  - **Rewarded Ads (Primary):** `AquaZen Rewarded` unlocks Extra Empty Vial, +5 Undos, or Smart Solver Hint.
  - **Capped Interstitial:** `AquaZen Interstitial` max 1 every **5** completed levels (never mid-move, disabled permanently by Pro).
  - **Pro / Remove Ads (`ProductType.INAPP`):** SKU `aquazen_remove_ads` (**฿79** / `$2.49`) disables all forced interstitials + unlocks all 4 soothing vial color palettes.
- **Core Game Engine:**
  - Deterministic seeded reverse-shuffle level generator (`PuzzleEngine`) guarantees every level `1..999` is 100% solvable with mixed starting states.
  - Procedural `AudioTrack` soothing water chimes (`AquaSoundEngine`) — zero external `.mp3`/`.wav` bloat.
