---
navigation:
  title: Bacteria Introduction
  icon: nautec:petri_dish
  position: 0
  parent: aquatic_biology/aquatic_biology-index.md
item_ids:
  - nautec:petri_dish
---

# <Color id="light_purple">Bacteria Introduction</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="petri_dish" scale="2"/>
  A bacterial colony can produce items in a powered reactor or fuel a laser beam of its own.
</Column>

Carry each colony in a Petri Dish. Its strain determines what it can make, while its size and four stats affect growth, production, and working life.

***

## <Color id="gold">The Loop</Color>

* [Graft](bacteria_grafting.md) a first colony into an empty Petri Dish with a Grafting Tool.
* [Analyze](bacterial_analyzer.md) the dish to see its size and stats.
* [Mutate](mutator.md) the colony into the strain you want. Colonies grafted from stone, sand, podzol, or netherrack need a mutation before they can produce anything.
* [Incubate](incubator.md) the colony to grow it and restore its Vitality.
* Feed it its nutrient in a powered [Bio Reactor](bio_reactor.md) to produce items without aging. To produce a beam instead, burn the colony in a [Bacterial Fuel Cell](bacterial_fuel_cell.md).

See [Bacteria Stats](bacteria_stats.md) for the four stats, [Bacteria Progression](bacteria_progression.md) for reactor setup and power, or [Strain Tree](strain_tree.md) for mutation paths.

***

## <Color id="gold">Petri Dish</Color>

<RecipeFor id="petri_dish"/>

Petri Dishes don't stack. Each holds one colony. An empty dish shows "Empty" as its bacteria name. A dish with an unanalyzed colony shows the strain and "???" for stats.

A colony in a dish keeps its size and age.

***

## <Color id="gold">Moving Colonies</Color>

To move a colony in the Incubator, Mutator, or Bio Reactor, pick up the dish with your cursor and click a bacteria slot.

* An empty dish takes the whole colony out of the slot.
* A dish holding a colony puts it into the slot if the slot is empty.
* If the dish and slot hold colonies of the same strain with identical stats, the colony in the slot joins the one in the dish.

Two halves of the same colony are the easiest to merge. The combined colony keeps the older age. Any bacteria above the size cap (40,000 by default) stay in the slot.

Put the dish itself in the Bacterial Analyzer. To load a Bacterial Fuel Cell, right-click it with the dish or pipe the dish in. The Incubator, Mutator, Colony Replicator, and both Bio Reactors have a Dish Port. Send filled dishes to its input and collect colonies and empty dishes from separate outputs.

***

## <Color id="gold">JEI</Color>

In JEI, Bacteria Grafting lists blocks and biomes, Bacteria Mutations lists catalysts and chances, and Strain Lineage shows the fastest route from a graftable strain. Check Bacteria Incubation for a strain's nutrient, growth range, and consume chance. Colony Feeding lists reactor food. Bio Reactor shows each strain's product, Strain Yield, starting Production Rate range, and a new colony's output per minute.

Strains for other mods' metals and gems only appear when a mod in the pack adds that material.
