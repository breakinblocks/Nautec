---
navigation:
  title: Laser Power
  icon: nautec:aquatic_catalyst
  position: 1
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:aquatic_catalyst
  - nautec:advanced_aquatic_catalyst
  - nautec:prismarine_crystal
---

# <Color id="light_purple">Laser Power</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="aquatic_catalyst" scale="2"/>
  The Aquatic Catalyst burns prismarine and fires it as a laser beam.
</Column>

A beam's power, measured in AP per tick (AP/t), determines which machines it can run. Some recipes also check the beam's purity before they start.

Aim the emitter at a face that can receive a beam on a machine, relay, junction or lens. Most laser blocks can reach 16 blocks (`laserDistance` in `config/nautec-common.toml`). A relay can reach 64. Keep the path clear of solid blocks. Water and glass let the beam through, so you can enclose it in glass.

***

<Row>
  <ItemImage id="aquatic_catalyst"/>
  ### <Color id="aqua">Aquatic Catalyst</Color>
</Row>

Load prismarine into the catalyst. It burns one item at a time and fires from a single face.

<Recipe id="nautec:aquatic_catalyst"/>

Load fuel by right-clicking the catalyst with a stack, or load it with a hopper. Right-click it with an empty hand to take back the fuel it hasn't started on yet.

| Fuel | Purity | Power | Burn time |
|---|---|---|---|
| Prismarine Shard | 0.4 | 12 AP/t | 30 s |
| Prismarine Crystals | 0.8 | 6 AP/t | 30 s |
| <ItemLink id="prismarine_crystal_shard"/> | 1.2 | 20 AP/t | 75 s |

When you place the catalyst, the pale intake faces you. Its eight sockets fill as you load fuel. The cyan lens on the opposite, dark face fires the beam. Look down as you place it to fire downward, or up to fire upward. Use an <ItemLink id="aquarine_steel_wrench"/> to turn it after placement.

Without a receiver in front of its lens, the catalyst waits without burning fuel. Once connected, it burns one item after another for a continuous beam. A stack of 64 Prismarine Shards lasts 32 minutes.

Power the catalyst with a redstone signal to pause the beam. When the signal stops, it resumes with the same fuel and burn progress.

Place <ItemLink id="budding_prismarine"/> against any face except the lens. Each block adds 25% power and 0.1 purity, up to a purity of 2.0 (`catalystBuddingOutputBonus`, `catalystBuddingPurityBonus` and `catalystBuddingMaxPurity`). While boosting the catalyst, the block can't grow harvestable Prismarine Clusters. The catalyst breaks them every second without dropping shards.

Check the two small lamps near the lens on each side. Green means a receiver is taking the beam. For red, check the lens has a clear line to the receiver, that it's in range and that it can receive the beam through that face. A backward relay is easy to miss. Shift-right-click the catalyst empty-handed for a chat readout of its fuel, firing direction, target and any suggested fix.

<Color id="gold">Tip</Color>: the beam burns anything standing in it, you included, and a stronger beam deals more damage. (see [Moving Laser Power](nautec:laser_chemistry/laser_manipulation.md)). Walk around running beams, or run them through glass.

***

<Row>
  <ItemImage id="advanced_aquatic_catalyst"/>
  ### <Color id="aqua">Advanced Aquatic Catalyst</Color>
</Row>

The gold-trimmed catalyst burns up to eight fuel items together. Eight Prismarine Crystal Shards give 160 AP per tick for the same burn time as one shard at 20 AP per tick. A full stack runs out eight times as fast, with the same total energy per shard.

<Recipe id="nautec:advanced_aquatic_catalyst"/>

| Fuel | Purity | Power | Burn time |
|---|---|---|---|
| Prismarine Shard | 0.44 | 96 AP/t | 30 s |
| Prismarine Crystals | 0.88 | 48 AP/t | 30 s |
| <ItemLink id="prismarine_crystal_shard"/> | 1.32 | 160 AP/t | 75 s |

Its beam is 10% purer than the same fuel in a standard catalyst before any Budding Prismarine bonus. Load fewer than eight items and the power scales with the number burning. A redstone signal pauses the beam just as it does on the standard catalyst. Placement, lamps, Budding Prismarine, and the shift-right-click readout also work the same way. `advancedCatalystFuelMultiplier` controls the batch size and `advancedCatalystPurityMultiplier` controls the purity bonus.

***

## <Color id="gold">Purity</Color>

Purity is set where a beam starts. A catalyst beam carries its fuel's purity, 0.4 to 1.2, plus any Budding Prismarine boost. When two or more beams reach the same block, their power adds up and their purity stays close to the purest beam. The result is the highest purity minus a quarter of the gap between it and the average of all of them (`beamMergePurityDrop`), so a 3.0 beam merged with a 0 beam comes out at about 2.6.

Higher purity comes from a <ItemLink id="prismarine_crystal"/> (3.0 in the wild, 3.00-6.00 when newly cultivated, up to 12 once enriched), a <ItemLink id="bacterial_fuel_cell"/> (up to 2.5), or a <ItemLink id="focusing_lens"/> added to an existing beam. [Beam Optics](nautec:deep_engineering/beam_optics.md) covers turning, splitting and focusing beams.

***

<Row>
  <ItemImage id="prismarine_crystal"/>
  ### <Color id="aqua">Prismarine Crystal</Color>
</Row>

Look for these six-block-tall crystals in Crystal Geodes beneath the ocean floor (see [Structures](structures.md)). A wild crystal turns any incoming beam into a purity 3.0 beam, but you can't move it. With [Crystal Cultivation](nautec:deep_engineering/crystal_cultivation.md) you can grow a movable crystal with 3.00-6.00 purity at maturity. A [Bacterial Enrichment Catalyst](nautec:deep_engineering/bacterial_enrichment_catalyst.md) can raise that to 12.

Send a beam through any horizontal face of any of the six blocks. The crystal combines the incoming power and sends one beam up through its top and another down through its base. Both use the crystal's purity, 3.0 for a wild crystal or the value a cultivated crystal rolled at maturity. If just one beam reaches a receiver, it carries all the incoming power. If both connect, each gets half. Even without a receiver, the beams extend to the floor or ceiling until a solid block stops them.

The crystal stays where it generated, so build around it or setup teleportation as needed. An Aquarine Steel Pickaxe with its ability on chips [Prismarine Crystal Shards](nautec:laser_chemistry/crystal_shards.md) off it, but every hit has a chance to shatter the whole crystal.

***

## <Color id="gold">Moving Power</Color>

* [Laser Manipulation](nautec:laser_chemistry/laser_manipulation.md): the Prismarine Laser Relay passes a beam on, and the Laser Junction merges and splits beams.
* [Beam Optics](nautec:deep_engineering/beam_optics.md): the Focusing Lens, for raising purity.
* [Charger](nautec:laser_chemistry/charger.md) and [Prismatic Battery](nautec:laser_chemistry/prismatic_battery.md): storing power in items.

Wear a <ItemLink id="prism_monocle"/> to read the power and purity arriving at any laser block.

***

## <Color id="gold">Stronger Beams</Color>

A machine's AP figure tells you the minimum beam power it needs to run. Most machines speed up by the square root of (beam ÷ minimum), so four times the required power gives twice the speed. [Stronger Beams](nautec:getting_started/stronger_beams.md) lists the machines and their exceptions.
