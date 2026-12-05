---
navigation:
  title: Item Transformation
  icon: nautec:aquarine_steel_ingot
  position: 2
  parent: getting_started/getting_started-index.md
---

# <Color id="light_purple">Item Transformation</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="aquarine_steel_ingot" scale="2"/>
  Drop an item into a powered laser beam to transform it.
</Column>

Drop the item into a powered beam between the sender and receiver. If the beam meets the recipe's purity, leave the stack there for the recipe time. The whole stack changes at once, with the full output for every item. For example, 3 Prismarine Crystals give 6 Prismarine Crystal Shards.

The item has to stay in the beam for the full time. If it's pushed out, or the beam loses power even for a moment, it starts over.

***

## <Color id="gold">Recipes</Color>

| Input | Output | Purity needed | Time |
|---|---|---|---|
| Aquarine Steel Compound | Aquarine Steel Ingot | any | 5 s |
| Aquarine Steel Compound | 2 Aquarine Steel Ingots | 2.0 | 4 s |
| <ItemLink id="burnt_coil"/> | Laser Channeling Coil | 1.5 | 10 s |
| Prismarine Crystals | 2 <ItemLink id="prismarine_crystal_shard"/>s | 2.0 | 8 s |
| <ItemLink id="cast_iron_block"/> | 4 <ItemLink id="gear"/>s | 2.5 | 8 s |

When more than one recipe matches, the beam uses the one with the highest purity it meets, so a beam of 2.0 or more turns each compound into 2 ingots.

JEI lists every transformation, including ones added by other mods or datapacks, under Item Transformation.

For piped automation, use a [Laser Crafting Matrix](laser_crafting_matrix.md). It handles every transformation on this page.

***

## <Color id="gold">Aquarine Steel</Color>

To make your first Aquarine Steel, aim an <ItemLink id="aquatic_catalyst"/> at a receiver such as a <ItemLink id="prismarine_laser_relay"/>. Drop Aquarine Steel Compound into the beam at floor level. Any purity works.

<Recipe id="nautec:aquarine_steel_compound"/>

The [Mixer](nautec:laser_chemistry/mixer.md) makes the compound in bulk later on.

***

## <Color id="gold">Higher Purity</Color>

The Laser Channeling Coil and Prismarine Crystal Shards need more purity than a catalyst's 1.2. Use one of these:

* A <ItemLink id="prismarine_crystal"/>, purity 3.0. See the setup below.
* A <ItemLink id="bacterial_fuel_cell"/>, up to 2.5 depending on its colony.
* A <ItemLink id="focusing_lens"/> in the beam's path, which adds 0.5 to the beam passing straight through it, up to 2.0 (`lensPurityBonus`).
* <ItemLink id="budding_prismarine"/> touching the catalyst, which adds 0.1 per block, up to 2.0. See [Laser Power](laser_power.md).

Drop the item on the output side of the lens to use the higher purity. For example, Prismarine Crystal Shards in a catalyst and one lens give an outgoing beam of 1.7, enough to transform the coil.

***

## <Color id="gold">Under a Prismarine Crystal</Color>

In each Crystal Geode (see [Structures](structures.md)), there's room to drop items under the Prismarine Crystal. 

* Place an Aquatic Catalyst level with any block of the crystal, facing it from the side. Keep it within 16 blocks with nothing solid in between.
* Load the catalyst with any fuel. The crystal's bottom block now fires a purity 3.0 beam straight down into the floor.
* Drop your items into the gap under the crystal so they lie on the floor inside that beam.

Keep the catalyst stocked with fuel. When it runs dry the crystal's beams stop and every item in them starts over.

<Color id="gold">Tip</Color>: beams burn anything standing in them. Drop items in from the side instead of stepping under the crystal.
