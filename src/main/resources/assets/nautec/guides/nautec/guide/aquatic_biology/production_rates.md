---
navigation:
  title: Production Rates
  icon: minecraft:clock
  position: 10
  parent: aquatic_biology/aquatic_biology-index.md
---

# <Color id="light_purple">Production Rates</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="minecraft:clock" scale="2"/>
  Use the colony's stats and the reactor's beam power to work out how many items you'll get per minute.
</Column>

The [Bio Reactor](bio_reactor.md) and [Industrial Bio Reactor](industrial_bio_reactor.md) share the same base speed per colony. The industrial model has more colony and upgrade slots.

***

## <Color id="gold">The Formula</Color>

At the minimum required beam power, a working colony gains this much progress each tick:

progress per tick = Production Rate x size factor x base speed x Strain Yield x speed bonus

* Production Rate is the colony's stat, up to 2 ([Bacteria Stats](bacteria_stats.md)).
* The size factor is 0.5 + 0.5 x size / 40,000, so 0.5 for a tiny colony and 1 at the size cap.
* The base speed is 16.8 by default in both reactors.
* Check an analyzed dish or the **Bio Reactor** category in JEI for its Strain Yield.
* The speed bonus is 1, plus 0.5 for each [Reactor Speed Upgrade](reactor_upgrades.md).

At 100 progress the colony puts 1 item in its output slot, plus 1 more per Reactor Yield Upgrade. Leftover progress counts toward the next cycle. At 1,200 ticks per minute, the rate is:

items per minute = progress per tick x 12 x items per cycle

***

## <Color id="gold">Strain Yield</Color>

A diamond colony can reach the same Production Rate cap as stone (2.0 by default). Strain Yield changes how many items that rate produces. Follow the [Mutator's stat-breeding steps](mutator.md#stat-breeding) to breed from a backup of your best colony.

For example, Lithophiles have a Strain Yield of 1 for stone, Ferrophiles 0.6 for iron, and Adamantophiles 0.12 for diamonds. An equally large colony with the same Production Rate makes fewer diamonds per minute than stone.

Strains for modded metals and gems only appear when your pack includes the material. If two mods add the same ingot, check the Bio Reactor recipe in JEI to see which one you'll get. Cyanobacteria, Halobacteria, Methanogens, Prismatophiles, and Thermophiles don't produce items.

***

## <Color id="gold">Worked Examples</Color>

A colony at the stat caps (Production Rate 2, size 40,000) with no upgrades:

| Strain Yield | Progress per tick | Time per item | Items per minute |
|---|---|---|---|
| 1 (stone) | 33.6 | 0.15 seconds | about 403 |
| 0.8 (coal, copper) | 26.9 | 0.19 seconds | about 323 |
| 0.6 (iron) | 20.2 | 0.25 seconds | about 242 |
| 0.5 (redstone, lapis) | 16.8 | 0.3 seconds | about 202 |
| 0.4 (gold) | 13.4 | 0.37 seconds | about 161 |
| 0.12 (diamond) | 4.03 | 1.2 seconds | about 48 |
| 0.1 (emerald) | 3.36 | 1.5 seconds | about 40 |

For comparison, fresh Ferrophiles at Production Rate 0.4 and size 400 earn 0.4 x 0.505 x 16.8 x 0.6 = 2.04 progress per tick. That's one iron ingot every 2.5 seconds, about 24 per minute.

With two Reactor Speed Upgrades, the capped diamond colony produces about 97 diamonds a minute. Two Reactor Yield Upgrades give 3 items per cycle, or about 145 diamonds a minute.

A capped stone colony fills its 64-item output slot in about ten seconds, and a full slot pauses that colony, so keep the output moving.

***

## <Color id="gold">Power Needed</Color>

Supply at least the calculated AP every tick. If it drops below that figure, the reactor stops and resets all progress. For production above the minimum, see [Stronger Beams](nautec:getting_started/stronger_beams.md).

AP needed = (base + per colony x filled colony slots) x upgrade multipliers, rounded up

| Reactor | Base | Per colony | Full, no upgrades |
|---|---|---|---|
| Bio Reactor | 5 | 15 | 50 AP with 3 colonies |
| Industrial Bio Reactor | 100 | 50 | 550 AP with 9 colonies |

Empty colony slots don't count. [Reactor Upgrades](reactor_upgrades.md) lists the multipliers and what common upgrade sets cost.
