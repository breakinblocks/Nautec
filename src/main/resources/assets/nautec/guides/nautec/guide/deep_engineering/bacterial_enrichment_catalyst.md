---
navigation:
  title: Bacterial Enrichment Catalyst
  icon: nautec:bacterial_enrichment_catalyst
  position: 17
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:bacterial_enrichment_catalyst
---

# <Color id="light_purple">Bacterial Enrichment Catalyst</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="bacterial_enrichment_catalyst" scale="2"/>
  Raise a Cultivated Prismarine Crystal's purity beyond its natural maximum of 6.00, up to 12.
</Column>

A crystal grown in a [Crystal Cradle](crystal_cultivation.md) starts between 3.00 and 6.00 purity. Each enrichment cycle draws beam power from a second crystal and consumes part of a Prismatophiles colony.

***

## <Color id="gold">The Layout</Color>

Choose the **target** crystal you want to improve. A second crystal, the **source**, sets how high you can raise the target's purity.

<GameScene zoom="4" background="#333333" interactive={true}>
  <ImportStructure src="bacterial_enrichment_catalyst.nbt" />
  <IsometricCamera yaw="225" pitch="30" />
  <BoxAnnotation min="0.97 0.97 0.97" max="2.03 7.03 2.03" color="#ff6ec7" thickness="0.06" alwaysOnTop={true}>
    **Target crystal.** A Cultivated Prismarine Crystal of purity 4.0 or more, six blocks tall.
  </BoxAnnotation>
  <BoxAnnotation min="1.97 1.97 0.97" max="3.03 8.03 2.03" color="#52e8ff" thickness="0.06" alwaysOnTop={true}>
    **Source crystal.** Stands in the Catalyst's own column, directly above it. Its bottom tip fires down into the Catalyst.
  </BoxAnnotation>
  <BoxAnnotation min="1.97 0.97 0.97" max="3.03 2.03 2.03" color="#ffd86b" thickness="0.06" alwaysOnTop={true}>
    **Bacterial Enrichment Catalyst.** Against the target crystal with its back to it, directly under the source crystal.
  </BoxAnnotation>
  <BoxAnnotation min="0.97 -0.03 0.97" max="2.03 1.03 2.03" color="#9aa5b1" thickness="0.06" alwaysOnTop={true}>
    **Crystal Cradle.** Only here because this crystal was grown in place. A crystal you moved with a wrench doesn't need one.
  </BoxAnnotation>
  <BoxAnnotation min="2.97 3.97 0.97" max="4.03 5.03 2.03" color="#52e8ff" thickness="0.06" alwaysOnTop={true}>
    **Laser.** Aimed into the side of the source crystal.
  </BoxAnnotation>
  <BoxAnnotation min="1.97 3.97 1.97" max="3.03 5.03 3.03" color="#52e8ff" thickness="0.06" alwaysOnTop={true}>
    **Laser.** Aimed into the side of the source crystal.
  </BoxAnnotation>
</GameScene>

The colored boxes mark where the two crystals stand. Hover a box to see what it is, and drag the scene to turn it.

1. Place the Cultivated Prismarine Crystal you want to enrich. Its purity must be at least 4.0.
2. Place the <ItemLink id="bacterial_enrichment_catalyst"/> against any side of the target's column, with its back to the crystal.
3. Place the source crystal directly above or below the Catalyst in the same column. Its tip must fire into the Catalyst's top or bottom. A laser, relay, lens, node, or the target crystal's own tip won't work here.
4. Aim your lasers into the sides of the source crystal. A crystal passes on all the power it receives at its own purity, so the source's purity is what counts and the total AP from all your lasers sets the speed.
5. Insert a <ItemLink id="petri_dish"/> of Prismatophiles to load the colony. To take the colony back out, insert an empty dish.
6. Open the Catalyst and set a target purity. A redstone signal pauses it.

Only one Catalyst works on a crystal at a time. The Catalyst needs at least **500 AP** from the source crystal.

***

## <Color id="gold">Cycles and Cost</Color>

At crystal purity 6, one cycle takes 1,000,000 AP. The cost doubles with each whole point of purity. Doubling the beam power will halve the time per cycle.

| Crystal purity | AP per cycle | Colony per cycle | Time at 1,000 AP/t |
|---|---|---|---|
| 4 | 250,000 | about 50 | 12.5 seconds |
| 6 | 1,000,000 | 100 | 50 seconds |
| 8 | 4,000,000 | about 200 | 3 minutes 20 seconds |
| 10 | 16,000,000 | about 400 | 13 minutes |
| 12 | 64,000,000 | about 800 | 53 minutes |

At the end of a cycle the crystal either gains **0.10 purity** or regresses by **0.20**. Regression never takes a crystal below 4.0. The crystal still fires its beams during enrichment. Its purity stays with it when you move it with a wrench.

***

## <Color id="gold">Risk and Laddering Up</Color>

The chance of regression depends on how far the target's purity is above the source's:

| Target against source | Regression chance |
|---|---|
| Source purer by 1.0 or more | 2% |
| Equal | 10% |
| Target 1.5 above the source | 30% |

At 1.5 above the source the Catalyst stops, so a 6.0 source can take a crystal to 7.5. That crystal can then be the source for the next one, up to 9.0, and so on. Two crystals can also take turns raising each other.

A purer source is safer and uses less colony (see The Colony below). Check a crystal's purity on its item tooltip or with a <ItemLink id="prism_monocle"/>.

***

## <Color id="gold">Target Purity and Pausing</Color>

Set the target purity in the Catalyst's screen. Once the crystal reaches it, you'll have to raise the target to keep enriching it. The maximum is 12. A redstone signal pauses enrichment without losing progress. Remove the signal to resume.

You can't enrich a crystal inside a formed [Fusion Plant](fusion_plant.md). Enrich it outside, pick it up with a wrench, and place it as the heart.

***

## <Color id="gold">The Colony</Color>

The Catalyst runs on **Prismatophiles**. You make them in the [Mutator](nautec:aquatic_biology/mutator.md) from Smaragdophiles (the emerald strain) with an <ItemLink id="atlantic_gold_ingot"/> as the catalyst, at a 5% chance. They produce nothing in a Bio Reactor. Grow and feed them in the [Incubator](nautec:aquatic_biology/incubator.md) on <ItemLink id="prismarine_crystal_shard"/>s, and refine their stats in the Mutator on a Prismarine Crystal Shard (25% base chance). See the [Strain Tree](nautec:aquatic_biology/strain_tree.md).

A cycle at purity 6 consumes 100 bacteria. The cost rises by about 41% per purity point, reaching about 800 near purity 12. For each point the target is purer than the source, add the base cost again. A gap of 1.0 doubles it. Maximum Mutation Resistance halves the cost. If the colony is too small for one cycle, you'll have to grow it or use a purer source.

***

## <Color id="gold">When It Stops</Color>

If enrichment stops, check the status at the top of the screen.

| Status | What to do |
|---|---|
| No crystal | Nothing is behind the Catalyst. Put a cultivated crystal against its back. |
| Wild crystal | You can't enrich a wild crystal. Grow one in a Crystal Cradle. |
| Crystal in use | A second Catalyst is attached to the same crystal. Remove one of them. |
| Crystal too impure | The crystal is below purity 4.0. Use one that rolled 4.0 or more. |
| Maximum purity | The crystal has reached its limit of 12. |
| Target reached | Raise the target purity in the screen. |
| Paused | Turn the redstone signal off. |
| No source beam | Put a crystal in the Catalyst's column and aim lasers into its sides. |
| Beam too weak | It needs 500 AP. Increase the laser power aimed at the source crystal. |
| Source too weak | The crystal is 1.5 or more above the source. Use a purer source crystal. |
| No colony | Load a Petri Dish of Prismatophiles. |
| Colony too small | The colony is smaller than one cycle's cost. Regrow it, or use a purer source to cut the cost. |
| Enriching | The Catalyst is running. The number shows progress through this cycle. |

***

## <Color id="gold">What Purity Gives You</Color>

* [Crystal Cultivator](nautec:laser_chemistry/crystal_cultivator.md): one Fortune level per purity point through 6, then Fortune VIII at purity 9 and Fortune IX at 12.
* [Laser Purification Smelter](laser_purification_smelter.md): a cheaper smelt.
* [Resonance Chamber](resonance_chamber.md): a higher ceiling.
* [Fusion Plant](fusion_plant.md): more FE per AP from injector beams above purity 3.0, and a higher output ceiling from the heart's own purity.

***

## <Color id="gold">Crafting</Color>

<RecipeFor id="bacterial_enrichment_catalyst"/>
