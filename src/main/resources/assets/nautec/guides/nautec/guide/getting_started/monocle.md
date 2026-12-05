---
navigation:
  title: Prism Monocle
  icon: nautec:prism_monocle
  position: 9
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:prism_monocle
---

# <Color id="light_purple">Prism Monocle</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="prism_monocle" scale="2"/>
  The Prism Monocle shows the power, purity, or status of the NauTec block you're looking at.
</Column>

Wear the monocle in your helmet slot or the Monocle curio slot. Look at a NauTec machine or laser block for a readout in the middle of your screen. Like the Diving Helmet, the monocle clears underwater fog.

<Recipe id="nautec:prism_monocle"/>

***

## <Color id="gold">Readouts</Color>

| Block | Shows |
|---|---|
| Any machine, relay, optic, or other laser block | Power arriving (AP per tick) and Purity |
| <ItemLink id="aquatic_catalyst"/> | Duration: ticks the current fuel item has been burning |
| <ItemLink id="bacterial_fuel_cell"/> | Output (AP per tick), Purity, and Fuel, or No colony |
| <ItemLink id="pressure_forge"/> | Any synthesizer fitted, then Under pressure, Acid (mb), and Purity, or what depth and water it still needs |
| <ItemLink id="resonance_chamber"/> | Charge, Ceiling, and Purity, or Cracked while it cools down |
| <ItemLink id="gateway"/> and its ring | Its Address; whether it is open, ready, idle, out of power, held shut by a redstone signal, or blocked; whether it is a wild ring; and its stored power |
| <ItemLink id="submarine_dock"/> | Whether a Sea Scout is docked |
| Deep Sea Drain wall | Power and Fluid Stored |
| <ItemLink id="bubble_anchor"/> | Its status, the field size, and the fuel left or what it ends as |
| <ItemLink id="oxygen_diffuser"/> | Its range while running, or the AP it needs |
| <ItemLink id="energy_converter"/> | AP sent, how many beams share it, and the FE/t it costs, or why it is idle |
| <ItemLink id="grafting_station"/> and <ItemLink id="advanced_bacterial_analyzer"/> | Status, Power, and Purity |
| <ItemLink id="colony_replicator"/> | Status, Replicate or Splice mode, and Biomass |
| <ItemLink id="uplink_array"/> | Its status |

If a recipe won't start, look at the machine to check the incoming AP and purity. Adding a lower-purity beam to the same block brings the combined purity down a little.

A <ItemLink id="resonance_charm"/> in a charm slot gives the same readouts as the monocle. You only need one of them. See [Resonance Network](nautec:deep_engineering/resonance_network.md).

***

## <Color id="gold">With Jade</Color>

With Jade installed, point at an Aquatic Catalyst to check its status, queued fuel, remaining burn time, AP per tick, and beam target. Jade also shows the pumping rate on a Deep Sea Drain and the output on an Energy Converter.
