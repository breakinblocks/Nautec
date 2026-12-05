---
navigation:
  title: Crystal Cultivator
  icon: nautec:crystal_cultivator
  position: 13
  parent: laser_chemistry/laser_chemistry-index.md
item_ids:
  - nautec:crystal_cultivator
---

# Crystal Cultivator

<ItemImage id="crystal_cultivator" scale="2"/>

Attach a Crystal Cultivator to any face of a budding block, then aim a laser into its outward-facing crystal tip. It accelerates growth and harvests fully grown clusters from the remaining faces, leaving young buds and the source block in place.

Use it with Budding Prismarine to automate Prismarine Crystal Shards, or with vanilla Budding Amethyst. GeoOre budding blocks and AE2 budding quartz are supported when those mods are installed.

## Power and purity

Harvesting starts at **20 AP**, when crystals grow **2.5x** as fast as they would naturally. The increase is linear through 100 AP, where growth reaches **25x**. Above that the gains taper off. At 180 AP you get about 40.6x growth, and at 260 AP about 49.7x.

Beam purity sets Fortune at harvest. Up to purity 6, each whole point gives one level, so 2.0 gives Fortune II and 6.0 gives Fortune VI. Above 6 it takes more purity to raise Fortune. Purity 9 gives Fortune VIII and purity 12 gives Fortune IX. Use a [Bacterial Enrichment Catalyst](nautec:deep_engineering/bacterial_enrichment_catalyst.md) on the crystal to get purity above 6. Drops and Fortune bonuses follow the cluster's normal loot table.

## Collecting the harvest

Extract clusters with a pipe or hopper. To collect them yourself, right-click empty-handed for one stack or sneak and right-click for the whole harvest. If the next harvest won't fit, the mature cluster will stay on the block until there's room. Harvesting a waterlogged cluster leaves the water in place.

One Cultivator is enough for each budding block. Adding another won't stack the growth bonus. With the power off, the Cultivator stops harvesting and the block grows at its normal rate.

## Mod compatibility

If random ticks are disabled in your world, even a powered Cultivator won't grow new buds.

AE2's Flawed, Chipped, and Damaged Budding Quartz retain their normal chance to decay after successful growth, so faster growth also uses them up sooner. Use **Flawless Budding Quartz** for a lasting Certus Quartz farm.

## Crafting

<RecipeFor id="crystal_cultivator"/>
