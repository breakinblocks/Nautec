---
navigation:
  title: Resonance Network
  icon: nautec:resonance_node
  position: 9
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:prismatic_emitter
  - nautec:tuning_fork
  - nautec:resonance_charm
---

# <Color id="light_purple">Resonance Network</Color>

<Column alignItems="center" fullWidth={true}>
  <Row>
    <ItemImage id="uplink_array" scale="2"/>
    <ItemImage id="resonance_node" scale="2"/>
  </Row>
  Send laser power (AP) and Forge Energy (FE) between your bases without cables.
</Column>

Link <ItemLink id="uplink_array"/>s, [Resonance Nodes](resonance_node.md), and Resonance Charms across any distance or dimension. Input nodes and cables power an Uplink Array with a launched satellite. Output nodes draw power from it, and charms use its stored FE to charge the items you carry. See [Prism Satellite](prism_satellite.md) to launch the satellite or [Resonance Node](resonance_node.md) to set up inputs and outputs.

***

## <Color id="gold">Setting Up</Color>

1. Place a <ItemLink id="resonance_node"/> or an <ItemLink id="uplink_array"/> and right-click it with an empty hand.
2. Type a name and press **Create**. You'll own the new network, with this block as its first member.
3. Open the next node or array, wherever it is, and use the arrows to pick the same network.

Nodes and arrays need loaded chunks. If your server allows it, turn on **Load** in each block's screen to keep its chunk loaded while you're away.

***

## <Color id="gold">Who Can Use It</Color>

The owner and players with access can link blocks or open blocks already on the network. Other players see a message naming the network and owner.

The owner manages access from any node or array on the network:

* **Trust**: type the name of an online player and press Trust. They can now link blocks to the network. Remove them with the red x beside their name.
* **Team**: with FTB Teams installed, turning this on lets everyone in the owner's team use the network without trusting each of them.
* **Delete**: removes the network and unlinks every block on it. Click it twice.

Each player can own up to 16 networks.

***

<Row>
  <ItemImage id="prismatic_emitter"/>
  ### <Color id="aqua">Prismatic Emitter</Color>
</Row>

Supply the emitter with FE through a cable or an adjacent output Resonance Node. It shares up to 10,000 FE/t among the machines you link. Each crystal tether delivers its share without loss.

1. Hold a <ItemLink id="tuning_fork"/> and right-click the emitter to tune the fork to it.
2. Right-click each machine to link it. Right-click a linked machine again to unlink it.

Link another emitter with the tuned fork to extend your reach. An emitter chain can't loop back to its starting emitter. Breaking a linked machine or emitter removes its tether.

You can link up to 16 machines within 64 blocks of an emitter. You can only tune the fork to an emitter you placed. Sneak-right-click the emitter with the fork to remove every link, or sneak-right-click the air to clear the fork before tuning it to another emitter.

***

<Row>
  <ItemImage id="resonance_charm"/>
  ### <Color id="aqua">Resonance Charm</Color>
</Row>

Right-click a Resonance Node or an Uplink Array with the charm to bind it to a network you can access, then wear it in a charm slot. Every half second, the charm draws FE from the network's [Uplink Arrays](prism_satellite.md), even across dimensions. It charges FE items in your inventory, armor, and curio slots, as well as NauTec laser-powered items such as the <ItemLink id="atlantean_rifle"/> and the <ItemLink id="prismatic_battery"/>. Transfer is capped at 2,000 FE/t with a 10% loss, as on an output node.

The charm doubles as a <ItemLink id="prism_monocle"/>. While wearing it, you can read laser power and purity on blocks and see more clearly underwater.

Right-click the air with the charm to check its network, owner, uplink and output node counts, and stored FE. Raise its priority if you want your items to charge before other nodes or charms. If you lose network access, charging won't resume until you get it back. Sneak-right-click the air to unbind the charm.

### <Color id="aqua">Resonance Augment</Color>

To free the charm slot, load the charm into an [Augmentation Station](nautec:laser_augmentation/augmentation_station.md) and fit it in your Head slot. The augment keeps the charm's network and priority, charges the same items, and gives the same monocle readouts. You keep it when you die.

To bind the augment to a different network, sneak-right-click a Resonance Node or an Uplink Array with an empty hand. Open the Augmentation Screen (B by default) and click the Head row to check its network or change its priority. If you also wear a bound charm, your items will charge from the worn charm instead.
