---
navigation:
  title: Current Conduits
  icon: nautec:current_conduit
  position: 12
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:current_conduit
  - nautec:aquarine_copper_ingot
  - nautec:aquarine_copper_compound
  - nautec:clay_gasket
  - nautec:eddy_upgrade
  - nautec:surge_upgrade
  - nautec:riptide_upgrade
  - nautec:maelstrom_upgrade
  - nautec:filter
  - nautec:intricate_filter
---

# <Color id="aqua">Current Conduits</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="current_conduit" scale="2"/>
  Use one conduit line for items, fluids, and FE. Fit Conduit Taps where you want resources to enter or leave the line.
</Column>

Lay <ItemLink id="current_conduit"/> between the taps you want to connect. Items, fluids, and FE travel directly from one tap to another. If part of the line crosses an unloaded chunk, resources won't travel past it until that chunk loads again.

You can run conduits underwater and waterlog them.

***

## <Color id="gold">Making a Conduit Tap</Color>

1. Lay conduit next to the blocks you want to connect.
2. Sneak-use an <ItemLink id="aquarine_steel_wrench"/> on the conduit touching those blocks. It turns into a Conduit Tap.
3. One tap can connect to all the blocks it touches, up to five machines alongside the conduit line.

Sneak-use the wrench on a tap to turn it back into plain conduit. You get the upgrade and filter back. Breaking a tap drops the conduit and anything inside it.

Use the wrench without sneaking to toggle the side you're facing. Disconnect the adjacent sides of two conduits to run the lines side by side. On a tap, the wrench toggles that face.

***

## <Color id="gold">Faces</Color>

Right-click a tap with an empty hand to open it. Pick a face on the left, then set each resource on the Setup page:

* **Insert:** the network puts this resource into the block.
* **Extract:** the network takes this resource out of the block. Generators and hoppers can also push into an Extract face.
* **Extract & Insert:** takes and gives, but never sends something back to the block it came from.
* **Off:** no transfer of this resource through this face.

New taps start with every face on Insert, so set the source faces to Extract.

Check the connector on the block. Orange means insert, blue means extract, purple means both, and plain copper means neither. The color reflects only resources the block can hold, so changing the energy setting on a chest won't change its connector.

**Priority** runs from -99 to 99. Higher-priority destinations fill first. For destinations with the same priority, choose a **Distribution** mode. Round Robin takes turns, Nearest First fills the closest, and Random can start at any of them on each transfer. Use **Redstone** to choose whether the face runs while the tap receives a redstone signal or while the signal is off.

A <ItemLink id="configuration_card"/> copies every face of one tap onto another, along with its upgrade and filter. Pasting takes the upgrade and filter from your inventory and gives back the ones the target tap held.

***

## <Color id="gold">Speed</Color>

Each face transfers resources independently. One upgrade speeds up all the faces on that tap. Hover the upgrade in JEI for items per batch, time between batches, and the fluid and FE rates.

| Upgrade | Items | Fluids | FE |
| --- | --- | --- | --- |
| None | 8 every 20 ticks | 1,000 mB/t | 5,000/t |
| <ItemLink id="eddy_upgrade"/> | 16 every 10 ticks | 5,000 mB/t | 25,000/t |
| <ItemLink id="maelstrom_upgrade"/> | 256 every tick | 1,000,000 mB/t | 5,000,000/t |

***

## <Color id="gold">Filters</Color>

Put a <ItemLink id="filter"/> in the tap to unlock 9 item slots and 9 fluid slots on the Filter page for each face. A <ItemLink id="intricate_filter"/> opens all 27 item slots.

* Click a slot with an item, bucket, or tank, or drag one in from JEI. Right-click clears it.
* Shift-click an item slot to make it match components exactly, such as an enchanted book or a filled dish. A gold corner marks those slots.
* A Petri Dish holding a colony starts out matching its strain, at any colony size. Shift-click it once to match by minimum stats, and again to take any dish. An empty dish set to match exactly takes only empty dishes.
* A dish slot set to minimum stats takes only analyzed dishes of that strain with Growth Rate, Mutation Resistance, Production Rate, and Lifespan all at or above their minimums. The minimums start at the stats of the dish you set and show in a panel on the right. Use the - and + buttons or scroll over a stat, and hold Shift for bigger steps. Click the slot to open the panel again. A blue corner marks these slots.
* **Whitelist** lets only the listed things through that face, **Blacklist** blocks them. A face with no filter set lets everything through.

Filters limit both what an Extract face sends out and what an Insert face accepts.

To refine a strain until it reaches the stats you want, send the Mutator's output through a <ItemLink id="bacterial_analyzer"/>. Give the face into the chest for finished colonies a whitelist with the minimums, and the face back into the <ItemLink id="mutator"/> a blacklist with the same dish slot. A dish then goes back to the Mutator until its stats qualify.

***

## <Color id="gold">Materials</Color>

Fire a beam of purity 2.1 or higher through dropped <ItemLink id="aquarine_copper_compound"/> to get 4 <ItemLink id="aquarine_copper_ingot"/> per compound. For batches of 6 compound, use <ItemLink id="kelp_slurry"/> in a <ItemLink id="mixer"/>. JEI shows both the crafting and Mixing recipes for the compound.

<RecipeFor id="aquarine_copper_compound"/>
<RecipeFor id="clay_gasket"/>
<RecipeFor id="current_conduit"/>
<RecipeFor id="eddy_upgrade"/>
<RecipeFor id="filter"/>
