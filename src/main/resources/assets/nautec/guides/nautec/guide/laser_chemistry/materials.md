---
navigation:
  title: Aquarine Steel and Cast Iron
  icon: nautec:aquarine_steel_ingot
  position: 2
  parent: laser_chemistry/laser_chemistry-index.md
item_ids:
  - nautec:aquarine_steel_compound
  - nautec:aquarine_steel_ingot
  - nautec:aquarine_steel_block
  - nautec:cast_iron_compound
  - nautec:cast_iron_ingot
  - nautec:cast_iron_nugget
  - nautec:cast_iron_rod
  - nautec:cast_iron_block
  - nautec:laser_channeling_coil
  - nautec:whisk
  - nautec:broken_whisk
  - nautec:oil_barrel
---

# <Color id="light_purple">Aquarine Steel and Cast Iron</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="aquarine_steel_ingot" scale="2"/>
Make machine parts from Aquarine Steel and Cast Iron, or repair a Burnt Coil or Broken Whisk you've found on the sea floor.
</Column>

## <Color id="gold">Aquarine Steel</Color>

<Row>
  <ItemImage id="aquarine_steel_compound"/>
  ### <Color id="aqua">Aquarine Steel Compound</Color>
</Row>

Craft the compound by hand or mix it with Salt Water in the [Mixer](mixer.md). The Mixer gives more compound for the same amount of raw iron. Check JEI for the recipe.

<Recipe id="nautec:aquarine_steel_compound"/>

<Row>
  <ItemImage id="aquarine_steel_ingot"/>
  ### <Color id="aqua">Aquarine Steel Ingot</Color>
</Row>

Drop the compound into a powered laser beam. At any purity you'll get one ingot after 5 seconds, so a single Aquatic Catalyst is enough. If you can supply purity 2.0 or higher, you'll get two ingots in 4 seconds. See [Item Transformation](nautec:getting_started/item_transformation.md).

<Row>
  <ItemImage id="aquarine_steel_block"/>
  ### <Color id="aqua">Aquarine Steel Block</Color>
</Row>

Storage for nine ingots.

<RecipeFor id="aquarine_steel_block"/>

***

## <Color id="gold">Cast Iron</Color>

<Row>
  <ItemImage id="cast_iron_compound"/>
  ### <Color id="aqua">Cast Iron Compound</Color>
</Row>

<Recipe id="nautec:cast_iron_compound"/>

<Row>
  <ItemImage id="cast_iron_ingot"/>
  ### <Color id="aqua">Cast Iron Ingot</Color>
</Row>

Smelt the compound in a Furnace, or twice as fast in a Blast Furnace.

<Recipe id="nautec:cast_iron_ingot_blasting"/>

You can also recover Cast Iron by blasting salvaged iron from the sea floor. An Anchor gives 11 ingots and an Oil Barrel gives 5.

<Recipe id="nautec:cast_iron_ingot_from_oil_barrel_blasting"/>

<Row>
  <ItemImage id="cast_iron_rod"/>
  ### <Color id="aqua">Cast Iron Rod</Color>
</Row>

Use Cast Iron Rods for the Whisk or a Fishing Station. Check their Uses in JEI for other recipes.

<Recipe id="nautec:cast_iron_rod"/>

<Row>
  <ItemImage id="cast_iron_nugget"/>
  ### <Color id="aqua">Cast Iron Nugget</Color>
</Row>

Craft nine nuggets into an ingot, or an ingot back into nine nuggets. Use the nuggets to repair a Broken Whisk.

<Row>
  <ItemImage id="cast_iron_block"/>
  ### <Color id="aqua">Cast Iron Block</Color>
</Row>

Storage for nine ingots.

<Recipe id="nautec:cast_iron_block_from_ingots"/>

<Row>
  <ItemImage id="oil_barrel"/>
  ### <Color id="aqua">Oil Barrel</Color>
</Row>

An Oil Barrel holds up to 8,000 mB of oil, including compatible oils from other mods. Right-click the lid to open it so pipes can reach the oil. Right-click again to close it. Use a pickaxe to move the barrel or a Blast Furnace to recover Cast Iron Ingots.

<Recipe id="nautec:oil_barrel"/>

***

## <Color id="gold">Machine Parts</Color>

<Row>
  <ItemImage id="laser_channeling_coil"/>
  ### <Color id="aqua">Laser Channeling Coil</Color>
</Row>

Drop a <ItemLink id="burnt_coil"/> into a beam of at least purity 1.5 and leave it there for 10 seconds. An unboosted Aquatic Catalyst tops out at 1.2. Fire it into a <ItemLink id="prismarine_crystal"/> and use the outgoing beam, or send a crystal-shard beam straight through a <ItemLink id="focusing_lens"/>.

Save the first coils for a Charger and a Prismatic Battery. A coil’s Uses in JEI show the other machines you can build with it.

<Row>
  <ItemImage id="broken_whisk"/>
  ### <Color id="aqua">Broken Whisk</Color>
</Row>

Look for a Broken Whisk in ocean ruin or research outpost chests. Drowned sometimes drop one, and lucky fishing zones can turn one up as treasure.

<Row>
  <ItemImage id="whisk"/>
  ### <Color id="aqua">Whisk</Color>
</Row>

The stirring part of the [Mixer](mixer.md). Repair a Broken Whisk with four Cast Iron Nuggets, or craft a new one from Cast Iron Rods, a Prismarine Crystal Shard, and an Aquarine Steel Ingot.

<Recipe id="nautec:whisk"/>
<Recipe id="nautec:whisk_from_cast_iron"/>
