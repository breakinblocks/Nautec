---
navigation:
  title: Incubator
  icon: nautec:incubator
  position: 7
  parent: aquatic_biology/aquatic_biology-index.md
item_ids:
  - nautec:incubator
---

# <Color id="light_purple">Incubator</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="incubator" scale="2"/>
  The Incubator grows a colony and restores its Vitality.
</Column>

Put the colony in the bacteria slot and one matching nutrient in the item slot. Hover over the empty nutrient slot with the colony loaded to check what it accepts. JEI's Bacteria Incubation category also lists the growth range and the chance of consuming the nutrient. If the Incubator won't start, hover over the progress arrow.

A strain with a nutrient can also grow on its own product or that product's storage block. Ferrophiles take iron ore, Iron Ingots, or Iron Blocks. The product is 1.5 times as likely to be consumed as the strain's usual nutrient. A storage block has one ninth of the product's consume chance, so it lasts as long as nine items. See [Colony Feeding](colony_feeding.md) for storage block selection.

Cyanobacteria, Halobacteria, Methanogens, and Thermophiles have no nutrient. [Mutate](mutator.md) them first.

***

## <Color id="gold">Each Cycle</Color>

At base speed, each cycle takes 5 seconds.

* The colony grows by a roll from the recipe's growth range plus 3% of its current size, all multiplied by its Growth Rate. A bigger colony grows faster.
* Growth happens whether the recipe consumes the nutrient or leaves it in the slot.
* The colony's age resets, so its Vitality is back to 100%.

With Lithophiles on stone, each growth roll is 8 to 25 per cycle, with a 5% chance to consume the stone. A colony of 400 with a Growth Rate of 1 gains about 28 in its first cycle, and one of 10,000 gains about 316. Growing from 400 to the size cap takes around 150 cycles, about 13 minutes on a 20 AP beam, and eats about one stone every 20 cycles. At Growth Rate 2 it takes about half as long.

At the size cap (40,000 by default), each completed cycle still resets the colony's age.

***

## <Color id="gold">Power</Color>

It needs a beam of at least 20 AP entering its top or bottom face, and beams into both faces add together. One <ItemLink id="aquatic_catalyst"/> burning <ItemLink id="prismarine_crystal_shard"/>s gives exactly 20 AP. On Prismarine Shards it gives 12, so run one above and one below, or combine beams in a <ItemLink id="laser_junction"/> first.

***

## <Color id="gold">Incubator or Reactor</Color>

A powered [Bio Reactor](bio_reactor.md) keeps colonies from aging while their food is stocked. By default, a strain eats the same nutrient there as in the Incubator. See [Colony Feeding](colony_feeding.md).

Use the Incubator to increase size or restore lost Vitality. Feeding a Senescent colony in the reactor leaves it Senescent. One completed Incubator cycle restores it to 100%.

For a long run, connect a chest to the Incubator with a pipe or hopper to supply nutrients. Any face accepts them by default. [Side Configuration](nautec:getting_started/utilities.md) changes that.

Insert colonized Petri Dishes into the left slot of the bottom-left Dish Port. The strain must be one the Incubator can grow. The bacteria slot must be empty or have room for more of the same strain with identical stats. At the size cap, the port accepts only colonies that have aged. The empty dish waits until the colony reaches the cap, collects it, and moves to the port's right slot for extraction. Hoppers and pipes keep any dish the machine can't use.

***

## <Color id="gold">Recipe</Color>

<Recipe id="nautec:incubator"/>

***

## <Color id="gold">Stronger Beams</Color>

At 20 AP the Incubator grows a colony at its usual speed. For a stronger beam, multiply that speed by the square root of (incoming AP ÷ 20).

| Beam | Speed |
|---|---|
| 20 AP | ×1 (normal) |
| 80 AP | ×2 |
| 180 AP | ×3 |
| 320 AP | ×4 |

At 20 AP a cycle takes 5 seconds. A faster Incubator has the same chance to use a nutrient on each cycle, so you'll need to supply food more often.

Compare growth speed with the machines in [Stronger Beams](nautec:getting_started/stronger_beams.md).
