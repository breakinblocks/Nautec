---
navigation:
  title: Bacterial Analyzer
  icon: nautec:bacterial_analyzer
  position: 4
  parent: aquatic_biology/aquatic_biology-index.md
item_ids:
  - nautec:bacterial_analyzer
  - nautec:advanced_bacterial_analyzer
---

# <Color id="light_purple">Bacterial Analyzer</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="bacterial_analyzer" scale="2"/>
  The Bacterial Analyzer reveals a colony's size, Vitality, and stats.
</Column>

Put a <ItemLink id="petri_dish"/> holding an unanalyzed colony in the left slot. After 3 seconds the analyzed dish moves to the right slot. Empty the right slot before the next dish can start. The left slot only takes dishes holding an unanalyzed colony, so a pipe never clogs it with empty or finished dishes.

You can use an unanalyzed colony in any machine. Analyze it to compare colonies before you mutate, grow, or burn one. After a [Mutator](mutator.md) run, analyze the new colony to read its stats.

***

## <Color id="gold">Setup</Color>

The Analyzer is two blocks tall, so it needs a free block above it when you place it. Right-click either half to open it.

Send a beam up through the bottom of the Analyzer. At 5 AP the Analyzer runs at normal speed. Below that it pauses, and a stronger beam speeds it up.

Hoppers and pipes can insert dishes into the lower block and pull analyzed dishes out, through any face by default. [Side Configuration](nautec:getting_started/utilities.md) changes what each face allows.

***

## <Color id="gold">Reading an Analyzed Dish</Color>

The tooltip shows Size and Vitality. Productive strains also show Strain Yield. Hold Shift to see the product, the four stats, reactor food, Incubator nutrients, and possible mutations with their catalysts and chances. Red stats have reached their cap. Hold Shift and Control together to see the range each stat can reach on the next mutation. See [Bacteria Stats](bacteria_stats.md).

***

## <Color id="gold">Recipe</Color>

<Recipe id="nautec:bacterial_analyzer"/>

***

## <Color id="gold">Advanced Bacterial Analyzer</Color>

<Row>
  <ItemImage id="advanced_bacterial_analyzer" scale="2"/>
</Row>

The Advanced Bacterial Analyzer can finish nine dishes in the time the basic Analyzer takes for one. Watch each input slot fill from the bottom to track its dish.

* Power: Send a beam of at least 40 AP through any face except the front. Its purity must be at least 2.1. Below either, it pauses and keeps its progress. A [Prismarine Crystal](nautec:getting_started/laser_power.md) beam (3.0) or a full purity <ItemLink id="bacterial_fuel_cell"/> (2.5) covers the purity.
* Input slots accept only dishes with an unanalyzed colony. Pipes keep empty or finished dishes.
* When all nine output slots are full, finished dishes wait in their input slot until one frees up.

Hover over the progress arrow or look through a <ItemLink id="prism_monocle"/> to see what's holding up analysis. Hoppers and pipes can load and empty dishes from any face by default ([Side Configuration](nautec:getting_started/utilities.md)).

<Recipe id="nautec:advanced_bacterial_analyzer"/>

***

## <Color id="gold">Stronger Beams</Color>

Analysis speed scales with the square root of (incoming AP ÷ required AP). At 20 AP the basic Analyzer runs twice as fast as at 5 AP. The advanced model analyzes all nine dishes twice as fast at 160 AP as at 40 AP. It still needs purity 2.1. Extra purity doesn't speed up either machine.

| Beam, as a multiple of what it needs | Speed |
|---|---|
| 1× | ×1 (normal) |
| 4× | ×2 |
| 9× | ×3 |
| 16× | ×4 |

On a 5 AP beam, the basic Analyzer takes 3 seconds per dish.

See [Stronger Beams](nautec:getting_started/stronger_beams.md) for other machines.
