[中文版介紹文檔(中文版的介紹文檔只適用於本項目的 1.0.0版本)](./README.md)

(This document applies to version 1.0.0)

# Transmutation Convenient

## This mod is an add-on for ProjectE, dedicated to improving its interoperability with other mods and reducing cumbersome operations.

*Currently only supports Minecraft 1.20.1 on Forge.*

### Required mods — missing one may prevent the game from launching:
- None

### Optional mods — missing one may cause some content to be unavailable:
- Re:Avaritia
- Colytra
- Ice and Fire: Community Edition
- Curios API
- Just Enough Items
- ProjectE

---

### Problems this mod solves:

- Fixed an issue in ProjectE where `the vanilla elytra has no EMC value`, `even manually adding an EMC value with commands does not add the expected value`, and `after successfully adding an EMC value with commands, an elytra with less than full durability still has no EMC value`; the elytra is now assigned an EMC value of 5,000.

- Fixed an issue in Re:Avaritia where items crafted with the `Extreme Smithing Table` were not automatically assigned EMC values.

- Fixed an issue where, when Ice and Fire: Community Edition, ProjectE, and ProjectE Integration were loaded together, the EMC values of all items failed to load correctly.

- Fixed an issue with the area-of-effect attack that ProjectE's `Dark Matter Sword`, `Red Matter Sword`, and `Red Matter Katar` trigger by default when the C key is pressed: in `Slay Hostile Mobs` mode, the attack would damage neither tamed nor untamed `dragons` from Ice and Fire: Community Edition.

- Fixed an issue where ProjectE's `Harvest Goddess Band` and `Archangel's Smite` were not registered as `rings` in the Curios API; they can now trigger their proper functions when placed in the Curios API's `ring` slot.

### Features added:

- Once you have learned the transmutation recipe and have enough EMC, using Just Enough Items' one-click material-filling feature in Minecraft's vanilla `Crafting Table`, as well as in Re:Avaritia's `Sculk Crafting Table`, `Nether Crafting Table`, `End Crafting Table`, `Extreme Crafting Table`, and `Extreme Smithing Table`, will automatically purchase any missing materials from your personal EMC account.

- When you carry ProjectE's `Portable Transmutation Table` in your inventory, the transmutation recipes for items in your inventory will be learned automatically.

- ProjectE's `Repair Talisman` can now repair the elytra on Colytra chestplates created by fusing a chestplate with an elytra.

- Added the `EMC Pipe` block, which can transfer EMC according to **priority**. It also supports connecting to a Transmutation Table block to automatically deposit EMC into the personal EMC account of the player who placed the pipe.

- Added the `Auto Vending Machine` block, which automatically sells inserted items for EMC and deposits the proceeds into the personal EMC account of the player who placed the machine.

- Added the `Black Hole Bucket` item, which has three modes for attracting items, attracting fluids, and throwing Re:Avaritia's `Endest Pearl`. It has its own separate storage space and can store fluids. Using the `Black Hole Bucket` on an `Auto Vending Machine` with `Shift + right-click` will sell all of its contents at once, including the fluids inside.

- Added a recipe mapper for Ice and Fire: Community Edition's `Dragon Forge`, so that the items it produces can be automatically assigned EMC values by ProjectE based on their crafting recipes.

- Added the command `/sePE true`, which disables some of ProjectE's items and equipment and changes some crafting recipes. The command `/tcPE false` reverts these changes. It is designed for players who believe some equipment is too powerful and breaks game balance but still want to use some of ProjectE's trinkets.

- When a player is riding a `dragon` from Ice and Fire: Community Edition, dismounting from the `dragon` grants a single instance of fall damage immunity, which is cleared once triggered.

- Registered ProjectE's `Interdiction Torch` as a `charm` in the Curios API, so that when placed in the Curios API's `charm` slot, it can trigger all the functions it has when placed as a block, except for lighting.

- When the vanilla hitbox display (F3+B) is enabled, the effective repulsion range of Interdiction Torch blocks is shown as a blue wireframe; if an Interdiction Torch is worn in the Curios API `charm` slot, the player-centered repulsion range is shown as well.

- Added the `Combo Stone`, which can be worn as a Curios `necklace` or `charm`; it also works while in the hotbar or main/offhand. Player attacks inflict 3 seconds of `Curse of the Ancient Version`, removing the target's hurt cooldown; the target is also stunned for 0.2 seconds, during which it cannot move, attack, or turn its view (this is not a potion effect). Holding left-click while aiming at a non-block, non-air entity automatically repeats the left-click once per tick. It has no crafting recipe and drops exactly one item when a master-level villager is killed, unaffected by Looting; its EMC value is 16,000.

- Allows players to combine ProjectE's `Philosopher's Stone` with certain items:
    > Combining it with `Silver Ingots` from Ice and Fire: Community Edition produces vanilla Minecraft `Iron Ingots`.

    > Combining it with a certain amount of vanilla Minecraft `Copper Ingots` produces vanilla Minecraft `Iron Ingots`.

    > Combining it with a certain amount of `Silver Ingots` from Ice and Fire: Community Edition produces vanilla Minecraft `Gold Ingots`.

**These recipes also have reverse versions and do not consume the `Philosopher's Stone`.**

- Added the `Potent Philosopher's Stone`. Combining it with an item yields that item's smelting result without consuming the `Potent Philosopher's Stone`; it also functions as flint and steel.

- Added the `Dawn Machine` block. Once placed, it fully lights a large area centered on it, and makes the color of the sky observed by players inside the area turn `daytime`; the `Dawn Machine` is crafted from `Red Matter` from ProjectE and `Glowstone` from vanilla Minecraft.

### Issues found and fixed:

- Fixed an issue in the Re:Avaritia integration where items crafted with the `Extreme Smithing Table` received automatically assigned EMC values far lower than the total EMC value of their ingredients.

- Fixed an issue where the behavior of `/sePE true` and `/tcPE false` modifying items and crafting recipes did not cause their EMC values to change.

- Fixed the issues where `players could sometimes drag items into the Black Hole Bucket with the mouse, but sometimes could not` and `right-clicking an item in the Black Hole Bucket would take out only one item instead of 50%`.

- Fixed an issue where ProjectE's `Archangel's Smite`, when placed in the Curios API `ring` slot, `right-clicking did not fire arrows` & `left-clicking did not fire arrows` & `pressing the G key did not trigger the ring's mode switch`.

---

## Current project status after the structural reform:

After a structural reform, the project has undergone special modularization.
It has become tree-shaped, consisting of `Root` and `Branch`, where `Root` does not add any modifications to the game; each `Branch` is divided according to which mod it targets, and they implement the actual features.

From the design intent, players should be able to freely add or remove Branches, but to avoid errors, when you try to add or remove a `Branch`, please follow `BranchModificationGuide.txt` inside the modpack.

### Branch naming rules:
- The name should be based on the abbreviation of each mod it targets.
- The name ends with `branch`.
- Abbreviations should always remain complete; for example, Ice And Fire Community Edition should be abbreviated as `IAFCE` rather than anything else.
- Even if it targets only one mod, it should still be abbreviated.
- For a `Branch` targeting multiple mods, the mod name abbreviations in the name should be connected with `and`; but `and` should not be used to connect the mod name abbreviations and `branch`.

### The tree diagram showing the structure through indentation is as follows:

```
"Root" is used to scan the metadata of Branches & confirm whether Forge has actually loaded the Branches

    "PEandCbranch" is used to handle features related to ProjectE, including: simplification mode; automatic learning; elytra EMC assignment; compatibility with Colytra

    "JEIandPEbranch" is used to handle features related to Just Enough Items and ProjectE, including: automatic purchase of crafting materials

    "PEandIAFCEbranch" is used to handle features related to Ice And Fire Community Edition and ProjectE, including: revised dragon targeting for area-of-effect damage

    "PEandCAbranch" is used to handle features related to ProjectE and Curios API, including: registering some items as trinkets

    "PEandRAbranch" is used to handle features related to ProjectE and Re:Avaritia, including: allowing the Extreme Smithing Table to be parsed by ProjectE

    "PEandPEIandIAFCEbranch" is used to handle features related to ProjectE Integration, Ice And Fire Community Edition and ProjectE, including: recipe mapping for the Dragon Forge; intercepting errors from the old Dragon Forge

    "IAFCEbranch" is used to handle features related to Ice And Fire Community Edition, including: one-time fall damage immunity when dismounting a dragon

    "TCaddbranch" is used to handle the content added to the game by TransmutationConvenient, including: EMC pipe; auto vending machine; black hole bucket; potent philosopher's stone; combo stone; dawn machine; philosopher's stone recipes
```

---

## Development background:

I have long been troubled by Re:Avaritia's overly complex and diverse crafting materials. Because I repeatedly fell into the vicious cycle of "searching the Transmutation Table for the corresponding material → discovering that other materials are still needed → continuing to search," I started with adding an automatic purchase-and-fill feature from the EMC account to Just Enough Items. After many iterations, it has become the current mod.

**Every feature comes from a specific problem I, the author, encountered while playing.**

This is also the origin of the name `Transmutation Convenient`; I hope every player can experience the **convenience** I longed for.

---

# Contact:
- bilibili: `@QuickTimePlayer` (The old name `@鐵墓-鐵大王` no longer applies)
- QQ: `3178802625`

**You are welcome to report issues, but please do not expect me to fix them quickly.**
