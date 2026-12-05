---
navigation:
  title: Moving Laser Power
  icon: nautec:laser_junction
  position: 0
  parent: laser_chemistry/laser_chemistry-index.md
item_ids:
  - nautec:prismarine_laser_relay
  - nautec:laser_junction
---

# <Color id="light_purple">Moving Laser Power</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="laser_junction" scale="2"/>
  Carry Aquatic Power (AP) from a source to the machines that run on it.
</Column>

## <Color id="gold">How a Beam Works</Color>

A laser beam delivers Aquatic Power in AP per tick. Relays pass that power on as it arrives. Check that the receiving machine gets the AP per tick it needs to run.

* A beam travels in a straight line, up to 16 blocks from most laser blocks and 64 from a relay.
* A block with a hitbox stops the beam unless it lets laser light through. Water, glass, and glass panes, including stained glass, let you enclose a beam without cutting it off. Low receivers such as the Charger can receive a beam through a side face even when it looks high enough to pass over them.
* It only connects when the block at the far end can receive the beam through the face it hits.
* A powered beam burns you and any mobs that cross it twice a second. Quadruple the power and each hit will do twice the damage. A 10 AP beam deals 3 damage per hit, and a 40 AP beam deals 6. Fire Resistance blocks the damage.
* An item dropped into a powered beam can be changed by [Item Transformation](nautec:getting_started/item_transformation.md).

Beams also carry purity, which some recipes need. See [Beam Optics](nautec:deep_engineering/beam_optics.md) for how routing changes it.

<Color id="gold">Tip</Color>: the <ItemLink id="prism_monocle"/> shows the power and purity arriving at any laser block you look at.

***

## <Color id="gold">What Machines Need</Color>

| Machine | AP per tick it needs |
|---|---|
| [Mixer](mixer.md) | 10 or more |
| [Deep Sea Drain](drain.md) | more than 20 |
| [Charger](charger.md) | any amount (the item takes what the beam delivers, up to its input limit) |
| [Fishing Station](fishing_station.md) | 1 or more |
| [Confined Spawner](confined_spawner.md) | 50 to run nonstop (less runs it in bursts) |

An <ItemLink id="aquatic_catalyst"/> produces 12 AP per tick on Prismarine Shards, 20 on Prismarine Crystal Shards, and 6 on Prismarine Crystals.

***

<Row>
  <ItemImage id="prismarine_laser_relay"/>
  ### <Color id="aqua">Prismarine Laser Relay</Color>
</Row>

The relay takes a beam through the back and sends it out through the front for up to 64 blocks. Power and purity pass through unchanged, so chain relays to cover any distance. Relays can sit underwater.

Place the relay against a catalyst's lens or another relay's front to send the beam onward. Place it against a receiver to aim it into the machine. On any other block, it points the way you're looking.

Right-click the relay empty-handed to aim it, even if a face is against a wall. All six faces appear on the screen, with the Front facing you. Click a face to make it the output, or right-click it to make it the input. The opposite face takes the other role. An <ItemLink id="aquarine_steel_wrench"/> in Rotate mode also turns the relay one direction at a time.

<RecipeFor id="prismarine_laser_relay"/>

***

<Row>
  <ItemImage id="laser_junction"/>
  ### <Color id="aqua">Laser Junction</Color>
</Row>

Use the junction to merge or split beams. Its six faces start closed. Choose which ones will receive power and which will send it on.

* Right-click empty-handed to reach all six faces on the screen, even the ones against other blocks. The face labeled Front points toward you. Click a face to cycle through Off, Input, and Output, or right-click to go back.
* Right-click a face with an <ItemLink id="aquarine_steel_wrench"/> to make it an input. Do it again to close it.
* Shift-right-click a face to make it an output. Do it again to close it.

The junction adds the incoming power, then divides it evenly among connected outputs, and rounds down. With 25 AP coming in, two outputs get 12 AP each. For purity, start with the purest input and subtract a quarter of the difference between it and the average input purity. A connected source that's gone idle counts as zero in the average.

In the face screen, scroll over an output to cap its AP per tick. Hold Shift to step by 1 or Ctrl to step by 10. Scroll down past 1 to remove the cap. The other outputs share any AP the capped face doesn't take.

To run a row of machines from one beam, give each junction a capped output facing its machine. Aim the other output down the row. On a 100 AP beam, four machines can each take 20 AP, leaving 80, 60, and 40 AP for the next junctions. The Configuration Card copies face settings and caps together.

Use one to add two weak sources together, for example two catalysts into a [Deep Sea Drain](drain.md). It also turns a beam round a corner (one input, one output on another face) and splits one beam evenly between up to five machines, with no loss of purity either way.

<RecipeFor id="laser_junction"/>

***

## <Color id="gold">Longer and Bent Routes</Color>

Chain relays for distance, and use a Laser Junction wherever the beam has to turn or split. [Beam Optics](nautec:deep_engineering/beam_optics.md) covers the Focusing Lens, which raises purity. For power that has to cross the map or reach another dimension, see the [Prism Satellite](nautec:deep_engineering/prism_satellite.md).

***

## <Color id="gold">Laser P2P Tunnel</Color>

With Applied Energistics 2 installed, a beam can also travel through an ME network. Right-click an ME P2P Tunnel with a Prismarine Laser Relay or a Laser Junction to turn it into a Laser P2P Tunnel, then link the tunnels with a Memory Card like any other P2P Tunnel.

* Send a beam through the input tunnel's exposed face from any laser block in range. The beam connects to it the same way it connects to a machine.
* Each output tunnel powers the laser block it touches. The block must be able to receive a beam through the face touching the tunnel.
* The power is split evenly between the outputs that have a block to power, and purity passes through unchanged. Two outputs from a 100 AP beam get 50 AP each.
* The tunnels need a channel and power from the ME network like any P2P Tunnel. Without them the beam still reaches the input, but nothing comes out.

An output tunnel never goes into a beam that runs back to a block that's already upstream of it, so a loop through a tunnel can't multiply power.
