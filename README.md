# CoreOptimisation (Minecraft 26.2, Fabric, client-side)

Solid blocks ke peeche chhupe mobs, items aur block entities (chest, sign, banner...) render nahi hote.

Build (JDK 25): `./gradlew build` -> `build/libs/CoreOptimisation-1.0.1.jar` ko `mods` folder me daalo.
Ya project ko GitHub par push karo: Actions tab se jar download karo.

Config: `config/coreoptimisation.properties` (badalne ke baad restart).

Terrain blocks ko ye mod nahi chhedta: vanilla pehle se chhupe faces, camera ke bahar ke
sections aur caves cull karta hai.
