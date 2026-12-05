---
navigation:
  title: Resonance Node
  icon: nautec:resonance_node
  position: 11
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:resonance_node
---

# <Color id="aqua">Resonance Node</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="resonance_node" scale="2"/>
  Connect a laser line or an FE cable to a satellite network. The node itself doesn't need a dish or a view of the sky.
</Column>

A Resonance Node joins the same [Resonance Networks](resonance_network.md) as [Uplink Arrays](prism_satellite.md). Uplinks with launched satellites pool their power. Set a node to Input to supply that pool or Output to draw from it.

***

## <Color id="gold">Setting Up</Color>

1. Place the node on the face of any block. Its crystal points away from the face you clicked.
2. Right-click it with an empty hand and pick or create a network. Type a name and press **Create** for a new one, or use the arrows to pick one you already have.
3. Set it to **Input** or **Output** with the button in its screen.

The network needs at least one <ItemLink id="uplink_array"/> with a launched satellite and clear sky, in any dimension. Until it has one, the node shows **No core** and moves nothing.

***

## <Color id="gold">Input and Output</Color>

* **Input:** accepts laser beams through any face and FE from cables. The node sends both to uplinks in its own dimension first. AP sent to an uplink in another dimension loses 5% of its purity.
* **Output:** takes AP and FE from the network. It sends a beam out through the tip of its crystal and supplies FE to anything touching the node.

Output nodes share the network's power with Resonance Charms, in priority order. 10% is lost on the way, and a node in a dimension with no uplink of its own gets its AP with 5% less purity.

***

## <Color id="gold">Buffers, Priority, and Limits</Color>

A node starts with room for 200,000 AP and 1,000,000 FE. An input node can store power until the uplinks have room. An output node stores power from the network until it can send it on.

Use the controls at the top of the screen to set priority (-100 to 100) and the per-tick transfer limit. The limit applies separately to AP and FE. Higher priorities fill first. Click either number to reset it.

***

## <Color id="gold">Upgrades</Color>

An unupgraded node can move 100,000 AP and 100,000 FE per tick. Hover a conduit upgrade in JEI to see its node transfer limit. With default settings, a node can store ten times that limit in FE and twice the limit in AP, up to a billion each.

| Upgrade | Moves per tick | FE buffer | AP buffer |
|---|---|---|---|
| None | 100,000 | 1,000,000 | 200,000 |
| <ItemLink id="eddy_upgrade"/> | 500,000 | 5,000,000 | 1,000,000 |
| <ItemLink id="maelstrom_upgrade"/> | no limit | 1,000,000,000 | 1,000,000,000 |

Right-click the node with an upgrade to install it. If there's already one fitted, you'll get it back. Sneak and right-click with an empty hand to remove it. The fitted upgrade appears under the mode button.

Each <ItemLink id="uplink_array"/> holds 5,000,000 FE, so a network moving more than that each tick needs more than one uplink.

Turn on **Load** to keep the node's own chunk loaded, so it works while nobody is nearby.

A <ItemLink id="configuration_card"/> copies a node's network, mode, priority, limit, chunk loading, and upgrade onto another node.

***

## <Color id="gold">Recipe</Color>

<RecipeFor id="resonance_node"/>
