---
navigation:
  title: Confined Spawner
  icon: nautec:spawner_confinement_matrix
  position: 12
  parent: laser_chemistry/laser_chemistry-index.md
item_ids:
  - nautec:spawner_confinement_matrix
  - nautec:confined_spawner
  - nautec:mob_sampler
  - nautec:mob_sample
---

# <Color id="light_purple">Confined Spawner</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="spawner_confinement_matrix" scale="2"/>
  Collect a spawner's drops and experience without releasing mobs into the room.
</Column>

## <Color id="gold">Confining a Spawner</Color>

Use a Spawner Confinement Matrix on a spawner. A metal frame and glowing runes appear around the cage. It keeps its mob, spawn count, delay, and upgrades. If you've improved the count or delay with Apothic Spawners, the Confined Spawner benefits from those changes too.

To recover an ordinary spawner, empty its item storage and experience tank, then sneak and use the cage empty-handed or with a Matrix. If either still holds anything, a message will tell you to empty it first. The cage will keep its current mob and upgrades, and you'll get the Matrix back.

To move the Confined Spawner intact, mine it with a pickaxe. Silk Touch is optional. The dropped block keeps its mob, settings, upgrades, filter, stored drops, and experience.

## <Color id="gold">Changing the Mob</Color>

Make a <ItemLink id="mob_sampler"/> in the Mixer with one Glass Vial, two Aquarine Copper Ingots, a diamond, and 250 mB of Electrolyte Algae Serum. You'll get one sampler per craft.

Use the sampler on a living mob to get a <ItemLink id="mob_sample"/>. The sampler is spent, but the mob stays alive and in place. Read the sample's tooltip for the mob's name. Creatures from other mods work too.

Use the sample on a Confined Spawner to set its mob. This consumes the sample and restarts the current cycle. You'll keep the spawner's settings, upgrades, filters, drops, and experience. The new mob stays with the cage if you move it or release the spawner. An ordinary spawner can't take a sample directly.

You can't sample players, dead creatures, or mobs your pack excludes from capture. If your pack no longer allows a mob, the spawner won't accept an old sample of it either.

<RecipeFor id="mob_sampler"/>

### <Color id="aqua">Guardian Materials</Color>

Guardians are a useful first target for sampling. A Guardian Confined Spawner supplies renewable Prismarine Shards and Prismarine Crystals for [Aquatic Catalyst fuel](nautec:getting_started/laser_power.md) and NauTec crafting, including Aquarine Copper Compound.

Other possible drops are an <ItemLink id="ancient_valve"/>, a <ItemLink id="burnt_coil"/>, and a <ItemLink id="guardian_eye"/>. Save the salvage for crafting and the eyes for augments or Impulse Laser Modules. [Salvage](nautec:getting_started/salvage.md) lists the extra mob drops, and [Crates and Etching](nautec:getting_started/etching.md) explains how to clean the parts.

## <Color id="gold">Power</Color>

Aim a laser beam into any face. The spawner holds up to 500 AP and spends 50 AP each tick while it runs, so a beam of 50 AP or more keeps it running nonstop. A weaker beam still works at normal speed, in bursts, as the buffer refills. See [Laser Power](nautec:getting_started/laser_power.md) for ways to supply it.

It runs whenever it has power and a free storage slot, with no player needed nearby and no light or space rules. The runes brighten and the mob inside spins faster while it's working.

### <Color id="aqua">Running It Faster</Color>

A beam stronger than 50 AP shortens each cycle, so you get drops and experience more often. Speed scales with the square root of (incoming AP ÷ 50), up to ×10 by default.

| Beam | Speed | Average cycle on an unmodified spawner |
|---|---|---|
| 50 AP | ×1 | 25 seconds |
| 200 AP | ×2 | 12.5 seconds |
| 450 AP | ×3 | 8.3 seconds |
| 1,250 AP | ×5 | 5 seconds |
| 5,000 AP | ×10 | 2.5 seconds |

Each cycle still makes the same number of mobs' worth of drops. The boost multiplies with a shorter spawn delay from Apothic Spawners. It follows the beam coming in, not the stored AP. Hover over the cycle bar to see the current speed. [Stronger Beams](nautec:getting_started/stronger_beams.md) covers the other machines that do this.

Pack makers can change the limit with `confinedSpawnerMaxSpeed` in `config/nautec-common.toml`. Set it to 0 for no limit.

## <Color id="gold">Drops</Color>

At the end of each cycle, the spawner rolls loot once for each mob in its spawn count. Each roll counts as a player kill, including drops that require one. Its storage holds as much as a double chest.

When every slot is taken, the spawner pauses and keeps its buffer full until a slot opens up. Any part of a roll that doesn't fit is lost.

Hoppers and pipes pull drops out, from any face by default ([Side Configuration](nautec:getting_started/utilities.md)). Only the spawner puts items in.

## <Color id="gold">Experience</Color>

Each experience point becomes 20 mB of liquid experience, the conversion most mods use. The tank holds 16,000 mB. When it's full, the spawner keeps producing drops and loses any new experience. A fast spawner can fill the tank in under a minute, so pipe it into a larger tank such as a [Deep Sea Reservoir](nautec:deep_engineering/deep_sea_reservoir.md).

You'll usually get Experience Algae, a glowing green fluid that works with machines that accept the common liquid experience tag. Some packs use another mod's liquid experience instead.

Use a pipe on any face to drain liquid experience, or right-click the spawner with an empty bucket. To turn it into levels, link an [Experience Distributor](experience_distributor.md) to the spawner. Fluids follow [Side Configuration](nautec:getting_started/utilities.md) separately from items, and the tank only supports extraction. The third bar on the left tab shows the amount stored. If you break the spawner, the experience stays in the dropped block.

## <Color id="gold">The Screen</Color>

Right-click to collect drops and check the three bars on the left tab. They show stored AP, cycle progress, and liquid experience. Hover for exact numbers. If the spawner stops, look beside the title for the reason.

## <Color id="gold">Filtering Drops</Color>

Click the funnel beside the title to open the filter panel.

* Click a slot while holding an item to filter that item. You can also drag an item in from JEI.
* Right-click a filled slot to step through the item's tags, then back to the exact item. A tag filter matches every item in that tag and shows a gold **#**.
* Click a slot with an empty hand to clear it.

The button at the top switches between two modes:

* **Blacklist** makes everything except the filtered drops.
* **Whitelist** makes only the filtered drops.

Filtered drops are never made, so they never take up storage. A whitelist with nothing in it stops the spawner until you add a filter.

## <Color id="gold">Jade</Color>

Looking at a Confined Spawner with Jade shows its mob, whether it's running, its stored AP, and what's in its storage.

***

### <Color id="aqua">Spawner Confinement Matrix Recipe</Color>

<RecipeFor id="spawner_confinement_matrix"/>
