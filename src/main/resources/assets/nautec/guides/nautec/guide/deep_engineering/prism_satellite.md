---
navigation:
  title: Prism Satellite
  icon: nautec:prism_satellite
  position: 10
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:prism_satellite
  - nautec:uplink_array
---

# <Color id="aqua">Prism Satellite</Color>

<Column alignItems="center" fullWidth={true}>
  <Row>
    <ItemImage id="uplink_array" scale="2"/>
    <ItemImage id="prism_satellite" scale="2"/>
  </Row>
  Send AP and FE to distant nodes and charms on the same network.
</Column>

Aim lasers at an <ItemLink id="uplink_array"/> with a satellite in orbit to supply AP. You can also connect an FE cable. Output [Resonance Nodes](resonance_node.md) draw from that supply at any distance. Resonance Charms draw FE for charging.

***

## <Color id="gold">Setting Up</Color>

1. Place an <ItemLink id="uplink_array"/>. It's two blocks tall.
2. Right-click it with an empty hand and pick or create a network, the same way as on a <ItemLink id="resonance_node"/>. Arrays and nodes share networks and their trusted players.
3. Right-click the uplink with a <ItemLink id="prism_satellite"/> to launch it into orbit. Breaking the uplink returns the satellite.
4. Send laser beams through the sides or bottom of the uplink, and pipe FE into it from any side.
5. Place a <ItemLink id="resonance_node"/> where the power is needed, put it on the same network, and set it to **Output**.

***

## <Color id="gold">Rules</Color>

* **Sky.** Leave the sky clear above the uplink dish. Water, glass, and leaves let it operate, so you can build on the seafloor or under a glass roof. A solid block overhead will stop the uplink. Resonance Nodes have no sky requirement.
* **Dimension.** Satellites share power across dimensions. If an output node has no uplink in its own dimension, its AP will arrive with 5% less purity. Add an uplink there to avoid the loss.
* **Sharing:** the highest-priority nodes and charms fill first. Those at the same priority split the available power evenly. Transfers lose 10%. Within a dimension with an uplink, AP keeps its purity.
* **Several uplinks:** input beams from all the network's uplinks merge. The pool's resulting purity stays close to that of the purest uplink.
* **Loaded chunks.** Turn on **Load** in the uplink's screen to keep its chunk loaded. If your server disables that option, you'll need to keep the chunk loaded another way.

Check the uplink screen for its stored AP and FE. If it's offline, the screen will tell you why.

***

## <Color id="gold">Buffers</Color>

Each uplink stores up to 5,000,000 AP and 5,000,000 FE. Stored AP keeps its purity. You can charge the uplink before building outputs, and the power will stay there until a node or charm draws it.

Set the priority and per-tick limit on each output node. See [Resonance Node](resonance_node.md).
