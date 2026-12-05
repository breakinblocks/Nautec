---
navigation:
  title: Beam Optics
  icon: nautec:focusing_lens
  position: 0
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:focusing_lens
---

# <Color id="light_purple">Beam Optics</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="focusing_lens" scale="2"/>
  Match your beam's purity to the recipe, or raise it with a Focusing Lens.
</Column>

A <ItemLink id="prismarine_laser_relay"/> carries a beam straight ahead. Use a <ItemLink id="laser_junction"/> to turn, merge, or split it (see [Moving Laser Power](nautec:laser_chemistry/laser_manipulation.md)). A beam wont lose any purity along it's projected path.

***

## <Color id="gold">Purity</Color>

If a recipe won't start, check the purity of the beam at its source. A lower-purity beam joining the line can bring the combined purity down.

| Source | Purity |
|---|---|
| <ItemLink id="aquatic_catalyst"/> on Prismarine Crystal Shards | 1.2 |
| <ItemLink id="bacterial_fuel_cell"/> | up to 2.5 |
| <ItemLink id="prismarine_crystal"/>, hit from the side | 3.0, or a cultivated crystal's own purity (up to 12) |

A cultivated crystal can be raised past 6.0 with a [Bacterial Enrichment Catalyst](bacterial_enrichment_catalyst.md).

For other fuels and their base purity, check Aquatic Catalyst Channeling in JEI. Each Budding Prismarine block touching the catalyst adds 0.1 to its beam's purity, up to 2.0. See [Laser Power](nautec:getting_started/laser_power.md).

Use these three recipes as benchmarks. JEI shows the required purity for every Pressure Forging and Resonance Crafting recipe.

| Output | Machine | Purity |
|---|---|---|
| Flawless Prismarine Crystal | [Abyssal Pressure Forge](pressure_forge.md) | 2.0 |
| Deep Steel Plating | Abyssal Pressure Forge | 2.5 |
| Resonant Shard | [Resonance Chamber](resonance_chamber.md) | 3.0 |

When beams intersect at the same block, their power adds up. To find their combined purity, take the highest purity and subtract a quarter of the gap between it and the average. If you merge a 3.0 beam with a 0 beam, you'll get about 2.6.

***

<Row>
  <ItemImage id="focusing_lens"/>
  ### <Color id="aqua">Focusing Lens</Color>
</Row>

Face the lens in the direction the beam travels. The beam will continue straight ahead for up to 16 blocks at full power. The lens adds 0.5 purity up to a maximum of 2.0, and it works underwater.

The incoming beam needs some purity. A 1.8 beam rises to 2.0. Beams at 2.0 or higher keep their purity, even through a row of lenses. Two lenses take a Prismarine Crystal Shard catalyst from 1.2 to the 2.0 needed to forge Flawless Prismarine Crystals. For 2.5 or 3.0, start with a Bacterial Fuel Cell or a Prismarine Crystal.

<Recipe id="nautec:focusing_lens"/>
