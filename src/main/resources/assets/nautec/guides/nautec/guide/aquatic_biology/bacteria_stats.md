---
navigation:
  title: Bacteria Stats
  icon: nautec:petri_dish
  position: 5
  parent: aquatic_biology/aquatic_biology-index.md
---

# <Color id="light_purple">Bacteria Stats</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="petri_dish" scale="2"/>
  Read a colony's stats to compare how quickly it grows, how much it produces, and how long it can work.
</Column>

A newly grafted colony rolls stats within its strain's starting range. Afterward, stats change only through mutation or refinement in the [Mutator](mutator.md). Growth Rate and Production Rate can each rise or fall by up to stat / (10 x (1 + Mutation Resistance)). A parent with Production Rate 1 and no resistance can yield 0.9 to 1.1. Higher resistance narrows the range. Lifespan can shift by up to 100 ticks, also less with higher resistance. Mutation Resistance rises with each mutation, in smaller increments as it approaches the cap. Growing, feeding, and working a colony leave its stats unchanged.

Analyze the dish in a [Bacterial Analyzer](bacterial_analyzer.md), then hold Shift over it to read the stats.

***

## <Color id="gold">The Four Stats</Color>

| Stat | Cap | What it does |
|---|---|---|
| Growth Rate | 5 | Multiplies the size an [Incubator](incubator.md) cycle adds. |
| Mutation Resistance | 1 | The higher the resistance, the less likely a [mutation](mutator.md) is to succeed. At the cap, the chance is halved and failures cost no bacteria. Resistance also sets [Bacterial Fuel Cell](bacterial_fuel_cell.md) beam purity. |
| Production Rate | 2 | Multiplies how fast a [Bio Reactor](bio_reactor.md) makes items. Sets a Fuel Cell's power and how fast it burns the colony. |
| Lifespan | 24,000 | The ticks a colony can work in a reactor without nutrients before it turns Senescent. |

A red stat in the tooltip has reached its cap.

Productive strains also show Strain Yield in the analyzed tooltip. All colonies of a strain share this multiplier. Stone has a yield of 1, diamonds 0.12. See [Production Rates](production_rates.md) for the output calculation, or check the strain in JEI under **Bio Reactor** for its yield.

A new colony starts with a Growth Rate of 0.4 to 1.2, a Production Rate of 0.08 to 0.7, and at most 0.2 Mutation Resistance. Its Lifespan starts between 900 and 2,600 ticks, so it can work without food for 45 seconds to just over two minutes. Check JEI's Bio Reactor category for your strain's starting Production Rate range.

***

## <Color id="gold">Size</Color>

Grafted and newly mutated colonies start at sizes from 120 to 600. In the Incubator, larger colonies grow faster until they reach the size cap (40,000 by default).

* In a reactor, a colony at the cap works twice as fast as a tiny one.
* In the Mutator, a bigger colony has a slightly lower success chance, up to a quarter lower at the cap, and the new colony's size doesn't depend on the old one.
* In the Fuel Cell, a larger colony burns for longer.

***

## <Color id="gold">Vitality</Color>

Vitality measures how much Lifespan remains. A powered reactor ages a working colony by one tick per tick once it runs out of food. A fed colony or one paused by a full output slot keeps its age. Time in a dish, an Incubator, a Mutator, or a Fuel Cell doesn't age it either. See [Colony Feeding](colony_feeding.md) for reactor food.

The Vitality percentage in the tooltip is green at 50% or higher, yellow from 20% to below 50%, and red below 20%. At 0% it reads Senescent. If a Senescent colony runs out of food in a reactor, it'll lose 2% of its size (at least 1) each second it works by default. After 35 seconds, about half will be left. Feeding it stops the loss, but the colony stays Senescent.

Every completed [Incubator](incubator.md) cycle sets Vitality back to 100%. A senescent colony still burns at full strength in a Fuel Cell.
