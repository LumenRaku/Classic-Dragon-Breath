# Classic Dragon Breath

An addon that brings the classic projectile dragon breath of 1.12.2 RLCraft back to modern Ice and Fire.
Currently available for Minecraft 1.20.1 (Forge).
It is an unofficial addon, not affiliated with the Ice and Fire authors or the RLCraft team.

## What it does

In modern Ice and Fire, dragons stop in place and fire a continuous beam that breaks blocks along its path.
With this mod they fire a rapid stream of breath projectiles instead, keep moving while they do it,
and only change the blocks where a projectile hits.

- Projectile breath for fire, ice and lightning dragons and the Black Frost Dragon (RLCraft Modern only), wild or ridden
- 1.12.2 rules for charred, frozen and crackled blocks
- 1.12.2-style charge attacks
- 1.12.2 particles, lightning and sounds

One known difference from 1.12.2: lightning charges fly at the same speed as fire and ice ones.
In the original they hit almost instantly.

## Install

- Minecraft 1.20.1, Forge 47 or newer
- **One** of these, not both:
  - [Ice and Fire: RLCraft Modern](https://www.curseforge.com/minecraft/mc-mods/ice-and-fire-rlcraft-modern) 2.8.10 or newer
  - [Ice and Fire: Dragons](https://www.curseforge.com/minecraft/mc-mods/ice-and-fire-dragons) 2.1.13-1.20.1-beta-5
- Needed on both the server and every client

The same jar works with either mod. Settings are in `config/classicdragonbreath-common.toml`.

## Build

Requires JDK 17.

```
./gradlew build
```

The jar is `build/libs/classicdragonbreath-<version>.jar`.

## Tests

```
./gradlew test
./gradlew runGameTestServer
```

`runGameTestServer` uses RLCraft Modern. To run the same tests on the official mod, save
`iceandfire-2.1.13-1.20.1-beta-5.jar` as `libs/iceandfire-official-2.1.13-beta-5.jar` and add `-Piaf=official`.

To test the Shocked effect as well, save the [Apothecary](https://www.curseforge.com/minecraft/mc-mods/apothecary-potion-expansion) jar
as `libs/apothecary-1.6.1.1.jar` and add `-Papothecary`.

## Code layout

- `breath/`: breath, charge and explosion logic
- `client/`: particles and lightning rendering
- `compat/`: differences between the two Ice and Fire versions, Dragon Fix and Apothecary support
- `mixin/`: hooks into Ice and Fire
- `test/`: in-game tests, not included in the release jar

## Credits

- [Ice and Fire](https://www.curseforge.com/minecraft/mc-mods/ice-and-fire-dragons) by Alexthe666, Raptorfarian and contributors
- [I&F: RLCraft Edition](https://www.curseforge.com/minecraft/mc-mods/iceandfire-rlcraft) (1.12.2, GPLv3) by KotlinDev and contributors.
  The breath, charge and explosion code is ported from it, and these files are taken from version 2.2.9:
  - `textures/effect/wisp_large.png`, `textures/effect/wisp_small.png` and their `.mcmeta` files
  - `textures/particle/spark.png`
  - all sounds in `sounds/`
- [Ice and Fire: RLCraft Modern](https://www.curseforge.com/minecraft/mc-mods/ice-and-fire-rlcraft-modern) by ElectricTools and team

Developed with the help of AI coding tools.

## License

[GPL-3.0-or-later](LICENSE)
