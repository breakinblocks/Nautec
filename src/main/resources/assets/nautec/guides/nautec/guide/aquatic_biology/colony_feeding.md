---
navigation:
  title: Colony Feeding
  icon: minecraft:bone_block
  position: 9
  parent: aquatic_biology/aquatic_biology-index.md
---

# <Color id="light_purple">Colony Feeding</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="minecraft:bone_block" scale="2"/>
  Nutrients in a reactor's nutrient slots keep its colonies from aging.
</Column>

Both the [Bio Reactor](bio_reactor.md) and the [Industrial Bio Reactor](industrial_bio_reactor.md) feed each colony separately.

***

## <Color id="gold">The Nutrient Buffer</Color>

The thin bar beside each colony shows how long it can work on its current food. When the bar empties, the reactor takes one matching nutrient. By default, one item feeds the colony for a minute of work and a storage block feeds it for nine.

A colony with a full output slot or too little power stops using its buffer. A [Reactor Efficiency Upgrade](reactor_upgrades.md) makes each nutrient last longer.

Hover the bar to see how many seconds are left. With an empty buffer and no matching nutrient the bar reads "No nutrients: the colony is aging", and the colony ages as described in [Bacteria Stats](bacteria_stats.md). A starving Senescent colony shrinks by 2% of its size every second it works, and a single nutrient stops that at once. To reset the colony's age, use the [Incubator](incubator.md).

***

## <Color id="gold">Which Nutrient</Color>

Look up a strain in JEI's Colony Feeding category to find its nutrient, or check an item's uses to see which strains eat it. By default, each strain takes the same nutrient as in the Incubator.

| Example strain | Nutrient |
|---|---|
| Lithophiles | Stone |
| Lipophiles | Kelp Slurry |
| Ferrophiles | any iron ore |

Strains for other mods' metals and gems eat the ingot or gem they make, so you can send a small share of a reactor's output back into its nutrient slot.

Productive strains with a nutrient also accept their product and its storage block. Ferrophiles take iron ore, Iron Ingots, and Iron Blocks. A product feeds a colony for as long as one regular nutrient, and its storage block lasts nine times as long. Check JEI for a [custom strain's](custom_bacteria.md) food as well.

Cyanobacteria, Halobacteria, Methanogens, and Thermophiles have no nutrient, so they always age while they work.

***

## <Color id="gold">Nutrient Slots</Color>

The basic reactor has 2 nutrient slots, the industrial one 3. Each accepts any item that feeds at least one strain. When a colony needs food, the reactor takes it from the first matching slot. Several colonies can eat from the same stack.

Group strains that share food. A stack none of your colonies can eat will still take up a nutrient slot.

***

## <Color id="gold">Automating Nutrients</Color>

Hoppers and pipes can insert nutrients:

* Bio Reactor: through the top of the Bio Reactor block, for example with a hopper sitting on it, or with a pipe into the underside of the base.
* Industrial Bio Reactor: through any outer face of any of its blocks, for example with a hopper on the roof.

Automation puts nutrients only into nutrient slots and upgrades only into upgrade slots, and never takes either back out. Keep the nutrient slots supplied and extract the output so a powered reactor can keep running.

If the reactor won't eat a product or its storage block, look up the strain in JEI under **Colony Feeding**. Your pack can give it a different recipe or require more than one item per feeding.
