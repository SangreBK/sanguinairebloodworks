# Sanguinaire: Bloodworks: port from Forge 1.20.1 to NeoForge 1.21.1

Target: Minecraft 1.21.1, NeoForge 21.1.268, Java 21, ModDevGradle 2.0.150, Gradle 9.2.1, Parchment mappings
(2024.11.17). Mod id `sanguinaire`, item/block/entity ids, names and behaviour are kept as they were.

## Status: builds and runs

The first compile needed a handful of fixes (changed 1.21.1 method signatures, the leech's water breathing is
now an entity type tag, and two reflective field lookups that still used Forge SRG names: cobweb walking and
the Warden vision shadows). It now builds, and was smoke tested on 2026-12-14 in a dev client (all 20
transformations render, machines run a full cycle, briefcase, journal, relog persistence) and on a headless
dedicated server (mod loads, leech spawn entries, torn page loot).

Not tested: a client joining a separate server, what each ability actually does to targets, hopper input,
Vile Cane combat, and the non-English languages in game.

## How to build

1. Install a Java 21 JDK (the 1.20.1 version used Java 17, which won't work any more).
2. Double-click `build-sanguinaire.bat`. The first run downloads NeoForge and Minecraft and can take 10+ minutes.
   It writes everything to `build.log` and the jar to `build\libs\`.
3. Or open the folder in IntelliJ (File > Open, trust the Gradle project), set Settings > Build Tools > Gradle >
   Gradle JVM to Java 21, let it import, then use the `Client` run configuration.

## What was ported

Everything in the 1.20.1 mod, apart from the Skarrier Mobs compatibility (below):

- Items: surgical saw, surgical journal, empty syringe, blood samples, serums, torn pages, Serum Briefcase,
  Vile Cane, Nullification Potion, body parts, spawn eggs.
- Machines: Research Station, Sanguine Alembic, Serum Synthesizer, with their menus, screens, hopper/pipe
  automation (now through NeoForge's block capabilities) and pushing output into the container below.
- Mutations and transformations: every vanilla-mob mutation, its abilities, traits, attribute changes,
  transformation sequence, dragon form and hitbox, Goatman attacks, Vile Cane effects, Decayed Anatomy,
  Weakened Hearts, the transformed-player renderer and animations, camera, creeper vision and third-person
  crosshair.
- Conscripts and Zombified Conscripts (AI, crossbow and axe use, nullification potions, hunts), Sanguine Leech
  with its swamp spawns.
- Research (world saved data), settings, commands, the eight language files, advancements, loot tables, the
  torn-page loot in ancient city chests, recipes, sounds and all client rendering/HUD changes.
- The Vivisection enchantment and the other mod enchantments, now as 1.21 data-driven enchantment JSON files.

## Skarrier Mobs compatibility removed

Skarrier Mobs has no 1.21.1 version, so everything tied to it was deleted (it is still in the 1.20.1 source and
in this folder's git history if you want it back later):

- `compat/skarrier/SkarrierCompat.java`, and the `skarrier_mobs` optional dependency in the mods file.
- The 5 Skarrier mutations: Dragger, Wrought, Voidrake, Viruleon, Hellamander, with their abilities,
  animations, the Wrought Goatman attack, and their journal category.
- The traits used only by them: `VENOM_ON_HIT` and `FIRE_HEX_ON_HIT`.
- Their entries in the mod's tags, and their 16 language keys in each of the 8 language files.

## What changed and why

- Forge → NeoForge: event bus, registries (`DeferredRegister`/`DeferredItem`), networking (payload records
  in `ModNetwork`), config and the mods file (`neoforge.mods.toml`, filled in from `gradle.properties`).
- Player mutation data is a NeoForge data attachment instead of a Forge capability.
- Item NBT became 1.21 data components. Mod data on items lives in `minecraft:custom_data`; the Serum
  Briefcase uses the vanilla `minecraft:container` component; potions use `minecraft:potion_contents`.
- Attribute modifiers use ids (`sanguinaire:transform.max_health` and so on) instead of UUIDs.
- Enchantments moved from Java classes to JSON in `data/sanguinaire/enchantment`, with tags for what they
  apply to.
- Data folders renamed to the 1.21 singular names (`recipe`, `loot_table`, `advancement`, `tags/item`...),
  and advancement icons and item conditions rewritten in the 1.21 format.
- Conscript bolts are now tagged when they join the world, since 1.21 removed the crossbow hook the old
  code used. The effect in game should be the same.
- HUD drawing uses 1.21's GUI layers and sprites (hearts, crosshair, attack indicator).

## Old worlds and items

Worlds can be opened, but some saved data from 1.20.1 does not carry over:

- Items inside existing Serum Briefcases, and blood samples or serums made in 1.20.1 (their effects were
  saved in the old format), may come out empty.
- Players' mutation progress (it was saved as a Forge capability) starts fresh.
- Research progress is world data and should carry over.

A fresh test world is the safest place to try the port.

## Problems fixed along the way

No clear gameplay bugs turned up in the 1.20.1 code. These would have broken under 1.21 and were handled:

1. The journal and machine screens drew the background blur twice, which crashes in 1.21.
2. Item tint colours had no alpha, which makes tinted items invisible in 1.21.
3. Shield reactions (Goatman disabling shields, Decayed Anatomy) only run when a shield really blocked,
   because NeoForge's shield event also fires on hits that get through.
4. Decayed Anatomy is still cured by milk, using NeoForge's new effect-cure system.

## What to test in game

1. A new world loading without errors in the log.
2. Each machine: place it, open it, run a full cycle, and feed it with a hopper; output going into a chest below.
3. Killing mobs with the surgical saw for body parts and blood samples; Vivisection on the saw.
4. Research in the journal, scrolling and tooltips; torn pages from ancient city chests.
5. Brewing and injecting serums, the briefcase holding them across a relog.
6. Each mutation: transforming, abilities on their keys, the transformed model and animations, HUD hearts.
7. Conscripts and Zombified Conscripts in a hunt: crossbow bolts, axes, nullification potions.
8. Leeches spawning in swamps and mangrove swamps.
9. Advancements showing with the right icons and unlocking.
10. Each language file in game (Spanish variants included).
