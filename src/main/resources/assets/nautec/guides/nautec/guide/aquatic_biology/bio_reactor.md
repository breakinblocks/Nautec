---
navigation:
  title: Bio Reactor
  icon: nautec:bio_reactor
  position: 8
  parent: aquatic_biology/aquatic_biology-index.md
item_ids:
  - nautec:bio_reactor
  - nautec:bacterial_containment_shield
---

# <Color id="light_purple">Bio Reactor</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="bio_reactor" scale="2"/>
  Use the Bio Reactor to produce items from up to three colonies at once.
</Column>

Each colony produces one item at a time while the reactor has power. Production leaves the colony intact. Stock its nutrient in the reactor to prevent aging. The [Industrial Bio Reactor](industrial_bio_reactor.md) has room for nine colonies.

***

## <Color id="gold">Building It</Color>

A 3 by 3 by 2 structure:

* Bottom layer: Dark Prismarine Pillars in the corners, Bacteria Containment Shields on the edges, Polished Prismarine in the middle.
* Top layer: Dark Prismarine Pillars in the corners, Bacteria Containment Shields on the edges, the Bio Reactor in the middle.

<GameScene zoom="4" background="#333333" interactive={true}>
  <Block id="nautec:dark_prismarine_pillar" x="0" y="1" z="0"/>
  <Block id="nautec:bacterial_containment_shield" x="1" y="1" z="0"/>
  <Block id="nautec:dark_prismarine_pillar" x="2" y="1" z="0"/>
  <Block id="nautec:bacterial_containment_shield" x="0" y="1" z="1"/>
  <Block id="nautec:bio_reactor" x="1" y="1" z="1"/>
  <Block id="nautec:bacterial_containment_shield" x="2" y="1" z="1"/>
  <Block id="nautec:dark_prismarine_pillar" x="0" y="1" z="2"/>
  <Block id="nautec:bacterial_containment_shield" x="1" y="1" z="2"/>
  <Block id="nautec:dark_prismarine_pillar" x="2" y="1" z="2"/>
  <Block id="nautec:dark_prismarine_pillar" x="0" y="0" z="0"/>
  <Block id="nautec:bacterial_containment_shield" x="1" y="0" z="0"/>
  <Block id="nautec:dark_prismarine_pillar" x="2" y="0" z="0"/>
  <Block id="nautec:bacterial_containment_shield" x="0" y="0" z="1"/>
  <Block id="nautec:polished_prismarine" x="1" y="0" z="1"/>
  <Block id="nautec:bacterial_containment_shield" x="2" y="0" z="1"/>
  <Block id="nautec:dark_prismarine_pillar" x="0" y="0" z="2"/>
  <Block id="nautec:bacterial_containment_shield" x="1" y="0" z="2"/>
  <Block id="nautec:dark_prismarine_pillar" x="2" y="0" z="2"/>
  <IsometricCamera yaw="225" pitch="30"/>
</GameScene>

Right-click the Bio Reactor with an <ItemLink id="aquarine_steel_wrench"/> in Rotate mode without sneaking. If it won't form, check chat for the position of the incorrect block and what to put there. Breaking any part will dismantle the reactor.

Right-click the formed Bio Reactor to open its screen.

***

## <Color id="gold">The Screen</Color>

* The three colony slots take colonies from Petri Dishes, as described in [Bacteria Introduction](bacteria_introduction.md).
* The thin bar beside each colony is its nutrient buffer. Hover it to see how many seconds of feeding are left.
* Each colony has its own output slot to its right.
* The two slots on the far left are nutrient slots. [Colony Feeding](colony_feeding.md) explains what goes in them.
* The two slots on the far right take [Reactor Upgrades](reactor_upgrades.md), one per slot.
* Hover a progress arrow to see the power arriving against the power needed.
* A yellow or red "!" marks a missing nutrient, an aging colony, or a Senescent one. Hover over the colony to see its condition and what it eats.

***

## <Color id="gold">Power and Hatches</Color>

Right-click any of the four top-layer Bacteria Containment Shields with the wrench to open a hatch. Click again to close it. Switch out of Item Sides mode first, since that mode configures item transfer. Aim a beam down into each open hatch. The reactor adds their power together.

| Colonies | AP needed |
|---|---|
| 1 | 20 |
| 2 | 35 |
| 3 | 50 |

Allow 5 AP for the reactor and 15 AP for each occupied colony slot by default. [Reactor Upgrades](reactor_upgrades.md) multiply the total. If power falls below that minimum, every colony stops and loses its progress. Extra power speeds up production.

One <ItemLink id="aquatic_catalyst"/> gives 12 AP on Prismarine Shards, so two catalysts on two hatches run one colony and three run two. For three colonies, touch the catalysts with <ItemLink id="budding_prismarine"/> to boost them, add a fourth hatch, or combine beams in a <ItemLink id="laser_junction"/> before they reach a hatch. A [Bacterial Fuel Cell](bacterial_fuel_cell.md) gives up to 48 AP from a single beam.

***

## <Color id="gold">Production Speed</Color>

Multiply Production Rate by the colony's size factor and its Strain Yield. The size factor ranges from 0.5 for a tiny colony to 1 at the cap. These rates are for a strain with a Strain Yield of 1, such as Lithophiles.

| Colony | Time per item |
|---|---|
| Production Rate 0.3, size 400 | about 2 seconds |
| Production Rate 1, size 20,000 | about 0.4 seconds |
| Production Rate 2, size 40,000 | about 0.15 seconds |

With the same stats and size, a diamond colony takes a little over eight times as long per item as a stone colony. See [Production Rates](production_rates.md) to work out the rate for your strain.

A full output slot pauses just its own colony. While it waits for room, it makes no items, spends no nutrient, and keeps its age and size.

***

## <Color id="gold">Automation</Color>

* You can connect a pipe to any outer face of the formed reactor. If you're using hoppers, put one under the base to pull out items and one on top of the Bio Reactor block to load nutrients.
* [Side Configuration](nautec:getting_started/utilities.md) sets what each side of the structure does. Use the tab on the right of the reactor's screen, or the wrench in Item Sides mode on any block of the reactor. One setting covers a whole side, so setting the Bottom face to Extract lets pipes only extract from the entire base. The reactor treats its north side as the front.
* Insert dishes into the bottom-left Dish Port slot. Colonized dishes come out beside it and empty dishes come out below the upgrades. Pipes can reach the port from the same sides as the other slots.
* A filled dish loads into the first colony slot with room for the entire colony. When every slot is full, the dish can replace the oldest Senescent colony and carry that colony out. It waits if there are no Senescent colonies or the port's colony output is full.
* An empty dish waits for the oldest Senescent colony and removes it. The port won't accept a Senescent colony back in, so you can send the dishes to the same chest that supplies the input. To remove a healthy colony by hand, click its colony slot with an empty dish.

Automation only puts items into the nutrient, upgrade, and Dish Port slots and only takes them from the output slots and the Dish Port. With nutrients coming in and output going out, the reactor runs indefinitely.

***

## <Color id="gold">Aging and Decay</Color>

Each working colony spends its nutrient buffer first. When it runs out, the reactor takes a matching nutrient from a nutrient slot. If there's none, the colony ages one tick per tick of work. Its bar reads "No nutrients: the colony is aging".

Once a colony's age passes its Lifespan, it's Senescent. A starving Senescent colony loses 2% of its size (at least 1) every second it works. After 35 seconds, about half remains.

Feeding a Senescent colony stops the loss immediately. It stays Senescent and shrinks again if the food runs out. One completed [Incubator](incubator.md) cycle restores its Vitality.

***

## <Color id="gold">Recipes</Color>

<Recipe id="nautec:bio_reactor"/>

<RecipesFor id="bacterial_containment_shield"/>

***

## <Color id="gold">Stronger Beams</Color>

Once your beam covers the colonies and upgrades, extra power speeds production by the square root of (incoming AP ÷ required AP). Multiply that by the speed bonus from upgrades.

| Beam, as a multiple of what it needs | Speed |
|---|---|
| 1× | ×1 (normal) |
| 4× | ×2 |
| 9× | ×3 |
| 16× | ×4 |

For example, a ×1.5 Speed Upgrade and four times the required power give ×3 speed. Nutrients drain per tick of work, so a stronger beam gets more items from each nutrient. Hover over a progress arrow to see beam speed and total speed with upgrades. Jade also shows beam speed.

See [Stronger Beams](nautec:getting_started/stronger_beams.md) for other machines.

<RecipeFor id="polished_prismarine"/>

<RecipeFor id="dark_prismarine_pillar"/>
