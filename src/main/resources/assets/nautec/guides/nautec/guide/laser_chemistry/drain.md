---
navigation:
  title: Deep Sea Drain
  icon: nautec:deep_sea_drain
  position: 5
  parent: laser_chemistry/laser_chemistry-index.md
item_ids:
  - nautec:deep_sea_drain
  - nautec:deep_sea_drain_wall
---

# <Color id="light_purple">Deep Sea Drain</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="deep_sea_drain" scale="2"/>
  A 3x3 multiblock that pumps Salt Water out of the ocean.
</Column>

## <Color id="gold">Building It</Color>

Place the Deep Sea Drain in the middle of a flat 3x3 square. Surround it with eight Deep Sea Drain Walls. Right-click the Deep Sea Drain with an <ItemLink id="aquarine_steel_wrench"/> to form it.

<GameScene zoom="4" background="#333333" interactive={true}>
  <Block id="nautec:deep_sea_drain_wall" x="0" y="0" z="0"/>
  <Block id="nautec:deep_sea_drain_wall" x="1" y="0" z="0"/>
  <Block id="nautec:deep_sea_drain_wall" x="2" y="0" z="0"/>
  <Block id="nautec:deep_sea_drain_wall" x="0" y="0" z="1"/>
  <Block id="nautec:deep_sea_drain" x="1" y="0" z="1"/>
  <Block id="nautec:deep_sea_drain_wall" x="2" y="0" z="1"/>
  <Block id="nautec:deep_sea_drain_wall" x="0" y="0" z="2"/>
  <Block id="nautec:deep_sea_drain_wall" x="1" y="0" z="2"/>
  <Block id="nautec:deep_sea_drain_wall" x="2" y="0" z="2"/>
  <IsometricCamera yaw="225" pitch="30"/>
</GameScene>

Cover all nine blocks above the drain with water. Either the drain or the surface of the water above it must be in a biome tagged as an ocean or sea. That includes modded oceans, even when the seabed belongs to a cave or trench biome.

***

## <Color id="gold">Powering It</Color>

The drain needs more than 20 AP per tick. If you power it with an <ItemLink id="aquatic_catalyst"/>, the fuel determines how many catalysts you'll need.

| Fuel | AP per tick |
|---|---|
| Prismarine Crystals | 6 |
| Prismarine Shard | 12 |
| Prismarine Crystal Shard | 20 |

Two catalysts burning shards, merged in a [Laser Junction](laser_manipulation.md), give 24 and run the drain. Four are needed on Prismarine Crystals. A junction splits its power evenly between its outputs, so give it a single output toward the drain.

Right-click any face of one of the four middle wall pieces with the wrench. A message confirms you've set the port. Aim the beam at the wall's outward face. The drain has one port. Wrench another middle wall to move it, or wrench the same piece to set it again.

***

## <Color id="gold">Running It</Color>

With both hands empty, shift-right-click the powered drain to open it. Watch the valve turn and the lid swing up over a few seconds. Shift-right-click again to close it.

If the drain stays shut, check the message for its incoming AP and the AP it needs. Once it opens, it also tells you about problems such as missing water or the wrong biome.

An open, powered drain fills its 128,000 mB tank with Salt Water. Near the threshold of 20 AP it pumps about 500 mB per second. By default each AP adds 25 mB per second, with no upper limit on the pumping rate.

| Beam | Salt Water per second |
|---|---|
| just over 20 AP | about 500 mB |
| 80 AP | 2,000 mB |
| 320 AP | 8,000 mB |
| 2,000 AP | 50,000 mB |
| 20,000 AP | 500,000 mB |

Check Jade for the current pumping rate. The drain will supply your [Mixer](mixer.md) even when a bucket dipped in the ocean only collects plain water.

* Take Salt Water out with a pipe on the bottom of the center block.
* Or right-click any part of the drain with a Bucket or other fluid container. A Bucket fills once the tank holds at least 1,000 mB.

Look at a wall piece with the <ItemLink id="prism_monocle"/> to see how much Salt Water is stored. Jade shows incoming power and the drain's status on any part. If it stops pumping, check for missing water, the wrong biome, or a full tank.

<Color id="gold">Careful</Color>: an open, powered drain pulls everything above it down in a bubble column. Anything that gets into the drain takes drowning damage, dropped items included. Close it before you swim over it.

***

### <Color id="aqua">Recipes</Color>

***

## <Color id="gold">Stronger Beams</Color>

See [Stronger Beams](nautec:getting_started/stronger_beams.md) for the rule and every machine it applies to.

<RecipeFor id="deep_sea_drain"/>

<RecipeFor id="deep_sea_drain_wall"/>
