---
navigation:
  title: Extradimensional Energy Storage
  icon: nautec:extradimensional_energy_storage
  position: 14
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:extradimensional_energy_storage
  - nautec:rift_containment_frame
  - nautec:void_containment_frame
  - nautec:abyssal_containment_frame
  - nautec:event_horizon_containment_frame
---

# <Color id="light_purple">Extradimensional Energy Storage</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="extradimensional_energy_storage" scale="2"/>
  The containment yoke holds a singularity that stores FE. Start with a single block and expand it to a 9x9 pad.
</Column>

The storage block works as soon as you place it. It holds only FE. Each ring of frames raises its tier, capacity, and transfer rate. The singularity above the block grows with each upgrade.

***

## <Color id="gold">Tiers</Color>

| Tier | Size | Ring to add | Holds | Each port per tick |
|---|---|---|---|---|
| 1 | 1x1 | none | 10,000,000 FE | 50,000 FE |
| 2 | 3x3 | 8 <ItemLink id="rift_containment_frame"/> | 1,000,000,000 FE | 500,000 FE |
| 3 | 5x5 | 16 <ItemLink id="void_containment_frame"/> | 100,000,000,000 FE | 5,000,000 FE |
| 4 | 7x7 | 24 <ItemLink id="abyssal_containment_frame"/> | 10,000,000,000,000 FE | 50,000,000 FE |
| 5 | 9x9 | 32 <ItemLink id="event_horizon_containment_frame"/> | 1,000,000,000,000,000 FE | 2,147,483,647 FE |

Build each ring around the last on the same level as the storage block, starting with Rift frames against its sides. When the last frame of the right type is in place, the pad will form within a second and change appearance. If you break a frame, capacity will drop to the last complete tier. You'll keep the stored FE, but if it exceeds the new capacity, you'll need to draw some off before adding more.

Right-click the storage block, or any formed frame, to open its screen.

***

## <Color id="gold">Ports</Color>

On a lone storage block, you can connect cables to any of the four sides. Once you've added rings, connect to the outer face of the middle block on each edge of the pad.

The four buttons at the top of the screen set each port to **Input**, **Output**, or **Off**. An input port takes FE from cables and machines. An output port pushes FE into whatever its face touches, and lets cables pull from it. Ports start as inputs.

***

## <Color id="gold">Resonance Networks</Color>

Pick or create a network in its screen, the same way as on a [Resonance Node](resonance_node.md). The storage then acts as the network's battery, with no mode to set:

* If the input nodes supply more FE than the output nodes need, the surplus goes into storage before it fills the uplinks.
* If the input nodes supply too little FE for output nodes or Resonance Charms, the rest will come from storage.

The network can charge and discharge the storage at up to its port rate in each direction. You lose 10% of the FE you draw from storage through the network. FE going into storage arrives in full. If the screen shows **No core**, the network needs an <ItemLink id="uplink_array"/> with a launched satellite in any dimension. Turn on **Load** to keep the storage chunk loaded.

***

## <Color id="gold">Moving It</Color>

Mine the storage block with a diamond pickaxe or better. Its FE stays in the item, ready to use when you place it at your new base. The frames drop as themselves.

A <ItemLink id="configuration_card"/> copies its network, port settings, and chunk loading.

***

## <Color id="gold">Recipes</Color>

<RecipeFor id="extradimensional_energy_storage"/>
<RecipeFor id="rift_containment_frame"/>
<RecipeFor id="void_containment_frame"/>
<RecipeFor id="abyssal_containment_frame"/>
<RecipeFor id="event_horizon_containment_frame"/>
