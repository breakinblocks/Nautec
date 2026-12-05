---
navigation:
  title: Mixer
  icon: nautec:mixer
  position: 4
  parent: laser_chemistry/laser_chemistry-index.md
item_ids:
  - nautec:mixer
---

# <Color id="light_purple">Mixer</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="mixer" scale="2"/>
  Mixes items into Salt Water to make chemicals, Aquarine Steel Compound, and machine parts.
</Column>

## <Color id="gold">Setting It Up</Color>

Aim a beam of at least 10 AP per tick at any face. A single <ItemLink id="aquatic_catalyst"/> can power the Mixer on Prismarine Shards or Prismarine Crystal Shards. If you're burning Prismarine Crystals, combine two sources in a [Laser Junction](laser_manipulation.md).

Right-click empty-handed to open the Mixer. The input and output tanks each hold 64 buckets (64,000 mB).

* Right-click with a <ItemLink id="saltwater_bucket"/> to fill the input tank. Salt Water comes from the [Deep Sea Drain](drain.md), or from the Mixer itself with a Water Bucket and Salt.
* Right-click with an empty Bucket to take fluid out of the output tank.
* Hoppers and pipes can supply ingredients and fluids and collect both kinds of output. By default, any face works. Use [Side Configuration](nautec:getting_started/utilities.md) to choose which faces accept or supply items and fluids.

The whisk spins while it works. The <ItemLink id="prism_monocle"/> shows the power arriving, and Jade also shows its tanks, mixing progress, and how many crafts it runs at once.

***

## <Color id="gold">Recipes</Color>

Open **Mixing** in JEI for the inputs and outputs of every recipe in your pack. The times below are for a single batch.

| Result | Fluid used | Time |
|---|---|---|
| 1,000 mB Salt Water | 1,000 mB Water and 1 <ItemLink id="salt"/> | 5 seconds |
| 5 Aquarine Steel Compound | 1,000 mB Salt Water | 5 seconds |
| 1 <ItemLink id="burnt_coil"/> | 1,000 mB Salt Water | 10 seconds |

Etching Acid takes 7.5 seconds per bucket. Electrolyte Algae Serum and Aquatic Chips take 10 seconds per batch. For a <ItemLink id="pressure_synthesizer"/> or an <ItemLink id="atlantean_pressure_synthesizer"/>, set aside 8,000 mB of Salt Water. The first takes 20 seconds to mix and the Atlantean version takes 30.

Clear enough room in the output tank or slot before starting a recipe. If the beam cuts out during mixing, the Mixer will keep its progress.

<Color id="gold">Tip</Color>: Empty the output tank before adding a Salt Water Bucket. While there's fluid in the output, the Mixer gives that tank priority when you use a bucket.

See [Chemistry Fluids](chemistry_introduction.md) for what each fluid is for.

***

### <Color id="aqua">Mixer Recipe</Color>

The <ItemLink id="whisk"/> is repaired from a Broken Whisk, or crafted from Cast Iron Rods, a Prismarine Crystal Shard, and an Aquarine Steel Ingot.

***

## <Color id="gold">Stronger Beams</Color>

At 10 AP the Mixer runs one craft per cycle. Every additional 10 AP allows another craft, up to 64 by default. The actual batch depends on the ingredients, fluid, and output space available. With 640 AP, a stack of Salt, and 64,000 mB of Water, you can make 64,000 mB of Salt Water in one 5-second cycle.

Above 64 crafts per cycle, extra AP shortens the cycle. Multiply the normal speed by the square root of (beam ÷ (crafts × 10)). Below 640 AP, power between two steps of 10 gives a small speed increase.

| Beam | Crafts per cycle | Speed |
|---|---|---|
| 10 AP | 1 | ×1 (normal) |
| 40 AP | 4 | ×1 |
| 640 AP | 64 | ×1 |
| 2,560 AP | 64 | ×2 |
| 5,760 AP | 64 | ×3 |
| 10,240 AP | 64 | ×4 |

The times in the recipe table are for one cycle at ×1.

See [Stronger Beams](nautec:getting_started/stronger_beams.md) for the rule and every machine it applies to.

<RecipeFor id="mixer"/>
