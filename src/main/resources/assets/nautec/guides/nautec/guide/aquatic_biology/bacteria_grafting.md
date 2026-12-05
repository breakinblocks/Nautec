---
navigation:
  title: Bacteria Grafting
  icon: nautec:grafting_tool
  position: 3
  parent: aquatic_biology/aquatic_biology-index.md
item_ids:
  - nautec:grafting_tool
  - nautec:grafting_station
  - nautec:grafting_anchor
  - nautec:advanced_grafting_anchor
---

# <Color id="light_purple">Bacteria Grafting</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="grafting_tool" scale="2"/>
  Use the Grafting Tool to collect a starter colony from a block in its native biome.
</Column>

Hold the Grafting Tool in your main hand and an empty <ItemLink id="petri_dish"/> in your off hand. Right-click the block in its native biome. Each attempt costs one durability. When a graft takes, the colony will appear in your dish.

<Color id="gold">Tip</Color>: If you see "This Petri Dish already holds a colony", switch to an empty off-hand dish. The tool hasn't spent any durability.

***

## <Color id="gold">Grafting Tool</Color>

<RecipeFor id="grafting_tool"/>

The tool has 80 durability.

***

## <Color id="gold">Where to Graft</Color>

| Example block | Biome | Strain | Chance |
|---|---|---|---|
| Sand | any beach | Halobacteria | 40% |
| <ItemLink id="budding_prismarine"/> | Prismarine Reef, Bioluminescent Grove, Abyssal Trench, Warm Ocean, Deep Lukewarm Ocean | Lithophiles | 30% |
| Vent Tubeworm | Hydrothermal Vents | Sulfurophiles | 25% |

For the complete list in your pack, open **Bacteria Grafting** in JEI. Each recipe names the block and strain, with its required biome under "Only In".

***

## <Color id="gold">Grafting Station</Color>

<Row>
  <ItemImage id="grafting_station" scale="2"/>
</Row>

Give the Grafting Station an empty <ItemLink id="petri_dish"/>, a block with a grafting recipe, and Salt Water. Every cycle produces a colony. You can use the station in any biome without a Grafting Tool.

* Power: Send a beam of at least 100 AP through any face except the front. Its purity must be at least 2.8. Aim a <ItemLink id="prismarine_crystal"/> beam (3.0) directly at the station or route it through relays and junctions.
* Salt Water: 4,000 mB per colony. The tank holds 16,000 mB. Pipe it in or right-click with a bucket.
* Time: one minute per colony. A weak beam pauses it without losing progress.
* Each graft fills one dish and consumes the sample block unless you've fitted a Grafting Anchor or an Advanced Grafting Anchor.

Right-click the station to open its screen. Hover over the progress arrow or look through a <ItemLink id="prism_monocle"/> to check what's missing. The front window lights up during a graft. By default, hoppers and pipes can insert dishes and blocks and extract colonized dishes from any face ([Side Configuration](nautec:getting_started/utilities.md)).

<RecipeFor id="grafting_station"/>

<Row>
  <ItemImage id="grafting_anchor"/>
  ### <Color id="aqua">Grafting Anchor</Color>
</Row>

Fit the anchor in the bottom-left slot to reuse one sample block for every graft. Keep supplying empty dishes and Salt Water. Shift-click the anchor in your inventory to install it. Pipes can't reach its slot.

<RecipeFor id="grafting_anchor"/>

<Row>
  <ItemImage id="advanced_grafting_anchor"/>
  ### <Color id="aqua">Advanced Grafting Anchor</Color>
</Row>

Craft this anchor with a Grafting Anchor and four Reactor Speed Upgrades from the [Bio Reactor](bio_reactor.md). It fits the same slot and preserves the sample block. The station works 200% faster, cutting a minute to 20 seconds per colony, and needs 500 AP instead of 100. Minimum purity stays at 2.8. Hover over the progress arrow to check the fitted anchor's requirements.

<RecipeFor id="advanced_grafting_anchor"/>

***

## <Color id="gold">Stronger Beams</Color>

Grafting speed scales with the square root of (incoming AP ÷ required AP). The station needs 100 AP with a standard anchor or no anchor, or 500 AP with an Advanced Grafting Anchor. Both require at least 2.8 purity.

| Beam, as a multiple of what it needs | Speed |
|---|---|
| 1× | ×1 (normal) |
| 4× | ×2 |
| 9× | ×3 |
| 16× | ×4 |

With the advanced anchor, 500 AP triples base speed. At 2,000 AP it doubles again, bringing a 60-second graft down to 10 seconds.

Compare other machines in [Stronger Beams](nautec:getting_started/stronger_beams.md).

***

## <Color id="gold">Which Colony to Start With</Color>

Cyanobacteria, Halobacteria, Methanogens, and Thermophiles can't produce items or grow in an Incubator. Take them straight to the [Mutator](mutator.md).

You can put some deep ocean strains straight into a reactor. Halotrophs produce kelp, and Sulfurophiles produce gunpowder. Grafting Lithophiles from Budding Prismarine in the [Deep Oceans](nautec:getting_started/deep_oceans.md) gives you a stone-producing colony and skips the 15% mutation from Thermophiles. Check the **Bio Reactor** category in JEI for the products of other strains.

A fresh colony is unanalyzed. Run it through the [Bacterial Analyzer](bacterial_analyzer.md) to see what you got.
