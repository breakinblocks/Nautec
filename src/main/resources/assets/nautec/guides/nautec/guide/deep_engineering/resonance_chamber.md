---
navigation:
  title: Resonance Chamber
  icon: nautec:resonance_chamber
  position: 1
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:resonance_chamber
---

# <Color id="light_purple">Resonance Chamber</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="resonance_chamber" scale="2"/>
  Charge the chamber with a laser to craft shards or awaken a crystal seed.
</Column>

The Resonance Chamber turns <ItemLink id="prismarine_crystal_shard"/>s into Resonant Shards. It can also awaken a Dormant Crystal Seed into the Prismarine Crystal Seed used for [Crystal Cultivation](crystal_cultivation.md). For either recipe, aim a beam of purity 3.0 or higher into the top or one of the four sides.

***

## <Color id="gold">Charge and Ceiling</Color>

Aim a beam of at least 20 AP/t into the Chamber. Its full power adds to the charge each tick. If the beam drops below 20 AP/t, the stored charge will drain.

The safe charge ceiling is 2,000 × (1 + purity). A beam of purity 3.0 gives you a ceiling of 8,000.

| Charge | What happens |
|---|---|
| Below 90% of the ceiling | Keeps charging |
| 90% to 110% (critical) | Crafts one item if it can, then drops to zero charge |
| Above 110% | Vents |

At a purity of 3.0, critical runs from 7,200 to 8,800 charge. A 40 AP beam gets there in 180 ticks (9 seconds).

***

## <Color id="gold">Crafting</Color>

Load Prismarine Crystal Shards before the charge reaches critical. Each cycle turns one shard into a Resonant Shard and resets the charge. You can leave a stack in the input.

Right-click with a recipe input to load it. Right-click empty-handed to take the output, or the input if the output is empty. Hoppers and pipes can load ingredients and remove finished items through any face by default. Use [Side Configuration](nautec:getting_started/utilities.md) to change which faces they use.

Look through a <ItemLink id="prism_monocle"/> to see the ceiling, charge as a percentage of that ceiling, and beam purity. The charge turns gold in the critical window.

***

## <Color id="gold">Venting</Color>

If the charge gets above 110% of the ceiling, the Chamber will vent. Anything living within 4 blocks takes 8 damage. The cracked Chamber loses its charge and takes 10 seconds to recover.

If the charge reaches critical and nothing crafts, check these before the Chamber vents.

* Is there a recipe input in the chamber?
* Is the beam at purity 3.0 or higher?
* Is there room in the output slot?

Unload the output by hand or with a hopper underneath. Turn off the beam when the ingredients run out. Even a strong beam gives you one tick in the critical window. If a single tick would raise the charge from below 90% to above 100%, it'll stop at 100% for that tick.

***

## <Color id="gold">Getting Purity 3.0</Color>

Hit a <ItemLink id="prismarine_crystal"/> from the side for a beam of purity 3.0. Point it straight at the Chamber or route that beam through Prismarine Laser Relays and Laser Junctions. Keep lower-purity beams separate. A [Focusing Lens](beam_optics.md) can only raise purity to 2.0.

***

### <Color id="aqua">Resonance Chamber Recipe</Color>

<Recipe id="nautec:resonance_chamber"/>

***

## <Color id="gold">Stronger Beams</Color>

If you double the incoming AP, you'll halve the time to reach critical.

For the square root speed rule used by other machines, see [Stronger Beams](nautec:getting_started/stronger_beams.md).
