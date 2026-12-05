---
navigation:
  title: Crystal Cultivation
  icon: nautec:prismarine_crystal_seed
  position: 7
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:dormant_crystal_seed
  - nautec:prismarine_crystal_seed
  - nautec:crystal_cradle
---

# <Color id="light_purple">Crystal Cultivation</Color>

<Column alignItems="center" fullWidth={true}>
  <Row>
    <ItemImage id="prismarine_crystal_seed" scale="2"/>
    <ItemImage id="crystal_cradle" scale="2"/>
  </Row>
  Grow a portable Prismarine Crystal from a seed.
</Column>

A wild <ItemLink id="prismarine_crystal"/> turns an incoming beam into purity 3.0 and is a permanent fixture in the Crystal Geode it spawns in. A **Cultivated Prismarine Crystal** grows in a cradle from a seed and ten million AP of high-purity laser power. It starts with a randomized purity between **3.00 and 6.00**, and you can pick it up with a wrench.

***

## <Color id="gold">1. Find a Wild Crystal</Color>

Look for a Prismarine Crystal in a Crystal Geode under the ocean floor (see [Structures](nautec:getting_started/structures.md)). Aim a beam into its side. The crystal's outgoing purity 3.0 beam can awaken your first seed. See [Laser Power](nautec:getting_started/laser_power.md) for the setup. Once you've grown a crystal, you can use it to awaken more seeds.

***

## <Color id="gold">2. Craft a Dormant Crystal Seed</Color>

Surround a Flawless Prismarine Crystal with Resonant Shards and Prismarine Crystal Shards to craft a <ItemLink id="dormant_crystal_seed"/>.

<RecipeFor id="dormant_crystal_seed"/>

***

## <Color id="gold">3. Awaken It</Color>

<Row>
  <ItemImage id="dormant_crystal_seed" scale="2"/>
  <ItemImage id="prismarine_crystal_seed" scale="2"/>
</Row>

Put the dormant seed in a [Resonance Chamber](resonance_chamber.md) and supply a beam of purity 3.0 or higher. When the charge reaches critical, take the glowing <ItemLink id="prismarine_crystal_seed"/> from the output. JEI lists the recipe under Resonance Crafting.

***

## <Color id="gold">4. Set It in a Cradle</Color>

Place a <ItemLink id="crystal_cradle"/> with **six free blocks above it**. Air and water both count. Right-click the cradle with the awakened seed and a tiny crystal will appear on top.

<RecipeFor id="crystal_cradle"/>

You can take the seed back out with an empty hand until it starts growing. Hoppers and pipes can also put seeds in.

***

## <Color id="gold">5. Supply Ten Million AP</Color>

Aim laser beams into any of the cradle's four sides. The seed grows at the full incoming AP per tick as long as the combined purity is **2.0 or higher**. Sources include:

* a <ItemLink id="bacterial_fuel_cell"/> (up to 2.5)
* a [Focusing Lens](beam_optics.md) on an existing beam (raises it up to 2.0)
* another Prismarine Crystal (3.0)

When beams meet at the cradle, their AP adds up. For purity, start with the highest and subtract a quarter of the gap to their average. Adding a 0-purity beam to a 2.1 beam will bring the result below 2.0 and stop growth.

The seed needs **10,000,000 AP** to grow. A stronger beam shortens the wait.

| Beam power | Time to grow |
|---|---|
| 100 AP/t | about 83 minutes |
| 250 AP/t | about 33 minutes |
| 500 AP/t | about 17 minutes |
| 1,000 AP/t | about 8 minutes |

The crystal grows taller as it stores power. You can stop the beam and resume over several sessions without losing any growth.

Check the cradle with Jade for the incoming power, purity, and time remaining. If growth has stopped, the readout will tell you whether it needs a seed, more room above, power, or a purer beam.

<Color id="gold">Moving a growing seed</Color>: break the cradle with any tool. It drops with the seed and all of its growth stored, and its tooltip shows how far along it is. Place it again and growth carries on.

***

## <Color id="gold">6. The Cultivated Crystal</Color>

Once the crystal is fully grown, you can use the cradle for another seed. Each new crystal has a random purity from **3.00 to 6.00** in steps of 0.01. Aim a beam into its side. The tips split the incoming power between them and emit it at the crystal's purity (see [Laser Power](nautec:getting_started/laser_power.md)).

**To move it**, sneak and right-click any part with a wrench such as the <ItemLink id="aquarine_steel_wrench"/>. The crystal drops as an item and keeps its purity, which you can read in its tooltip. You'll need six free blocks of height to place it again.

Wild crystals stay rooted. The Aquarine Steel Pickaxe can only shatter wild crystals, so you can use it around a cultivated one. Jade labels each crystal Cultivated or Natural.

Use a [Bacterial Enrichment Catalyst](bacterial_enrichment_catalyst.md) to raise a cultivated crystal beyond its starting purity, up to 12.

A cultivated crystal is also the heart of a [Fusion Plant](fusion_plant.md), NauTec's largest generator.
