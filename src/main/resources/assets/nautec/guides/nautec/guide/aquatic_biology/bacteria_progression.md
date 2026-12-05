---
navigation:
  title: Bacteria Progression
  icon: nautec:bio_reactor
  position: 1
  parent: aquatic_biology/aquatic_biology-index.md
---

# <Color id="light_purple">Bacteria Progression</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="bio_reactor" scale="2"/>
  Set up your first reactor, then scale up to several strains.
</Column>

A colony makes items as long as its [Bio Reactor](bio_reactor.md) has power. Stock the reactor with the colony's nutrient to keep it from aging.

For mutation paths and catalysts, see [Strain Tree](strain_tree.md).

***

## <Color id="gold">Before You Start</Color>

Gather these supplies before building your first biology machines.

* **Salt Water.** The [Mutator](mutator.md) is crafted with a bucket of Electrolyte Algae Serum, which the [Mixer](nautec:laser_chemistry/mixer.md) makes from Salt Water. A [Deep Sea Drain](nautec:laser_chemistry/drain.md) is the steady source.
* **A beam of purity 1.5.** The Laser Channeling Coil inside the Incubator, Bio Reactor, and Fuel Cell is made by [Item Transformation](nautec:getting_started/item_transformation.md) at purity 1.5. An <ItemLink id="aquatic_catalyst"/> burning a <ItemLink id="prismarine_crystal_shard"/> gives 1.2, and each <ItemLink id="budding_prismarine"/> touching it adds 0.1, so three of them reach 1.5.
* **Aquarine Steel**, for the Analyzer, the shields, and the lenses.

***

## <Color id="gold">Power at a Glance</Color>

The table gives the minimum incoming power. Below it the machine waits. Most machines speed up with more power ([Stronger Beams](nautec:getting_started/stronger_beams.md)).

| Machine | Needs | Beam goes into |
|---|---|---|
| [Bacterial Analyzer](bacterial_analyzer.md) | 5 AP | the bottom face |
| [Mutator](mutator.md) | 10 AP | the top or bottom face |
| [Incubator](incubator.md) | 20 AP | the top or bottom face, and both add up |
| [Bio Reactor](bio_reactor.md) | 20 AP for 1 colony, 50 AP for 3 | hatches in its top layer |
| [Advanced Bacterial Analyzer](bacterial_analyzer.md) | 40 AP at purity 2.1 | any face but the front |
| [Colony Replicator](colony_replicator.md) | 80 AP at purity 2.0 | any face but the front |
| [Grafting Station](bacteria_grafting.md) | 100 AP at purity 2.8 | any face but the front |
| [Industrial Bio Reactor](industrial_bio_reactor.md) | 150 AP for 1 colony, 550 AP for 9 | roof hatches |

[Reactor Upgrades](reactor_upgrades.md) multiply the power a reactor needs.

An Aquatic Catalyst on Prismarine Shards gives 12 AP and burns two shards per minute. Each Budding Prismarine touching it adds 25%, bringing one catalyst with one budding block to 15 AP. Two catalysts on separate hatches can power one Bio Reactor colony, three can power two, and four with one Budding Prismarine each can power all three. Switch to an [Energy Converter](nautec:laser_chemistry/energy_converter.md) to save shards once the reactor's running.

***

## <Color id="gold">Stage 1: A First Colony</Color>

**Build:** Petri Dishes, a Grafting Tool, a Bacterial Analyzer, and one catalyst under it.

Take a stack of empty dishes. These strains are good first grafts.

* **Lithophiles** from <ItemLink id="budding_prismarine"/> in a Warm Ocean, Deep Lukewarm Ocean, or the deep ocean biomes (30%). Every metal and gem strain descends from it, and grafting it skips a mutation.
* **Halobacteria** from Sand on any beach (40%). Kelp in the Mutator turns it into Halotrophs at 75%, the easiest first mutation, and Halotrophs lead to Lipophiles, which make the lipids for [Combustion Dynamo](nautec:getting_started/combustion_dynamo.md) oil.
* For a colony that can already produce items, try Halotrophs for kelp or Sulfurophiles for gunpowder. See [Bacteria Grafting](bacteria_grafting.md) for starting points. JEI’s **Bacteria Grafting** category shows the block and biome for each strain.

Cyanobacteria, Halobacteria, Methanogens, and Thermophiles need a mutation before they can make anything.

Analyze the dishes to choose which colony to keep. If you've only got one, you can use it unanalyzed in any machine.

***

## <Color id="gold">Stage 2: A Working Line</Color>

**Build, in this order:** the Mutator, then the Bio Reactor, then the Incubator.

**1. Mutate a small, fresh colony.** Put it in the Mutator with the catalyst for the strain you want. A larger parent has a lower success chance, and the new strain starts at its own size. An Electrolyte Algae Serum Vial in the booster slot triples the chance and protects the colony from shrinking on failure. Only a success uses the vial. At the usual early rate of 15%, expect about 7 tries without a vial or 2 or 3 with one.

**2. Start producing items.** Load the colony into the Bio Reactor. Hover over an empty nutrient slot or check JEI's Colony Feeding category for its food. If you keep it fed, it won't age in the reactor. Many metal strains eat the ingot they produce, so you can pipe some of the output back in.

**3. Grow the colony for more output.** At the size cap it produces twice as fast as a tiny colony. You can build the Incubator once your fresh colony is already producing. You'll also need it to revive a Senescent colony.

A fresh Ferrophiles colony can already make about 24 iron ingots a minute on one iron ingot of food.

**Powering this stage:**

* Analyzer and Mutator: one catalyst each.
* Incubator: one catalyst above and one below.
* Bio Reactor: Use two catalysts for one colony or three for two, each on a separate hatch. Three colonies need 50 AP. You can supply that with four catalysts boosted by one Budding Prismarine each, or combine several beams in a [Laser Junction](nautec:laser_chemistry/laser_manipulation.md) and aim it at one hatch.

***

## <Color id="gold">Stage 3: Scaling Up</Color>

**Switch to FE power.** An [Energy Converter](nautec:laser_chemistry/energy_converter.md) turns 10 FE into 1 AP and sends up to 150 AP a tick. It sends a beam through each face that points toward a receiver and splits the AP between those receivers, so one converter between a Mutator and an Incubator powers both. You can start with a Tidal Rotor and switch to a stronger generator later.

| Generator | FE per tick | AP through a converter |
|---|---|---|
| Tidal Rotor | 40 to 80 | 4 to 8 each |
| Combustion Dynamo on Lipophiles oil | 320 | 32 |
| Thermal Vent Tap | 350 to 1,250 | 35 to 125 |

See [Ocean Generators](nautec:getting_started/ocean_generators.md).

**Breed for Production Rate.** To improve a reactor colony, refine it in the Mutator with the storage block of its product (an Iron Block for Ferrophiles). The base chance is 25%. A success keeps the strain and shifts its stats slightly. Keep the better results for further refinements. See [Bacteria Stats](bacteria_stats.md).

**Upgrade the reactor.** [Reactor Upgrades](reactor_upgrades.md) are made from Aquatic Chips, Deep Steel Plating, Resonant Shards, and Flawless Prismarine Crystals. For output per AP, a Yield Upgrade beats a Speed Upgrade.

**Use old colonies for power.** A [Bacterial Fuel Cell](bacterial_fuel_cell.md) burns any colony, senescent or not, into a beam of up to 48 AP. At 0.8 Mutation Resistance, the colony gives a beam of purity 2.0.

**Keep colonies sorted** in a [Dish Storage](dish_storage.md) cabinet, which never merges or mixes dishes.

**Aim a stronger beam at the Mutator.** 40 AP gives it twice as many tries a minute as 10 AP.

***

## <Color id="gold">Stage 4: Late Game</Color>

A [Prismarine Crystal](nautec:getting_started/laser_power.md) beam (purity 3.0) unlocks the high purity biology machines:

* **[Grafting Station](bacteria_grafting.md):** every cycle yields a fodder colony without the tool or biome requirement. Fit a Grafting Anchor to reuse the same sample block indefinitely.
* **[Colony Replicator](colony_replicator.md):** copies your best colony using colonies of the same strain, or the item it makes, as biomass. Once you've bred the colony you want, you can fill a reactor with its copies. Breed Mutation Resistance up first if you want the copies to be exact.
* **[Advanced Bacterial Analyzer](bacterial_analyzer.md):** nine dishes at once.
* **[Industrial Bio Reactor](industrial_bio_reactor.md):** nine colonies and four upgrade slots. Power it with several Energy Converters on its roof hatches.

Use the Dish Ports to pipe dishes from the Grafting Station through the Analyzer and Replicator to the reactor. If the reactor is full and has a Senescent colony, a new colony can replace the oldest Senescent one. The dish will carry the old colony back out.

***

## <Color id="gold">Common Mistakes</Color>

* **Insufficient power.** The reactor stops and loses all progress. Hover over the progress arrow to compare incoming and required power.
* **A "!" on a reactor colony.** Its nutrient is missing or it has gone Senescent. Hover it to see which.
* **No nutrient in the reactor.** A fresh colony has between 45 seconds and two minutes of Lifespan, then turns Senescent and starts shrinking. One stack of its nutrient prevents this.
* **More nutrient types than slots.** A Bio Reactor can supply two different nutrients, an Industrial Bio Reactor three. Group strains that share food.
* **A full output slot.** Only that colony will pause. Extract its items to start it again.
* **Growing a colony before mutating it.** A larger parent is less likely to mutate, and you'll lose more bacteria on each failed attempt.
* **A base strain in a reactor.** Cyanobacteria, Halobacteria, Methanogens, and Thermophiles make nothing.
* **Empty dishes in a reactor's Dish Port.** An empty dish takes a colony out.
