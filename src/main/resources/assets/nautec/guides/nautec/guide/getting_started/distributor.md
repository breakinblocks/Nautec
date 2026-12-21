---
navigation:
  title: Nautechnical Distributor
  icon: nautec:nautechnical_distributor
  position: 8
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:nautechnical_distributor
---

# <Color id="light_purple">Nautechnical Distributor</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="nautechnical_distributor" scale="2"/>
  The Distributor collects machine outputs and supplies the items and fluids each machine requests.
</Column>

Link the Distributor to machines in the same dimension, up to 256 blocks away. Every few ticks it takes their outputs to adjacent chests and tanks and restocks their inputs on request. It can move as many items or as much fluid as will fit in one transfer. Machines from other mods work too.

***

## <Color id="gold">Linking</Color>

Linking is done with a wrench. The [Aquarine Steel Wrench](utilities.md) works in any of its modes, and so does any other mod's wrench.

1. Right-click the Distributor with the wrench.
2. Right-click each block you want to link. The face you click is the face the Distributor uses, just like the side a pipe connects to.
3. Right-click the Distributor again when you're done.

To remove a link, right-click the linked block with the wrench again during linking, or remove it from the Distributor's screen. While linking is on, the wrench links blocks instead of turning them. Linking mode ends after a minute without a new link. A Distributor can keep up to 64 links.

For machines from other mods the face matters so pick the face that outputs the results, such as the bottom of a furnace. NauTec machines follow their [Side Configuration](utilities.md), so only their outputs are ever collected.

***

## <Color id="gold">Collecting Outputs</Color>

Each link collects from the face you clicked and delivers to inventories or tanks on the Distributor's six sides. If there's no room, the output stays in the machine. The Distributor skips linked blocks when checking adjacent storage.

***

## <Color id="gold">Supplying Inputs</Color>

There are two ways to set inputs.

Open a NauTec machine and hold Sneak as you click an empty input slot with an item, or drag the item onto the slot from JEI. The faint copy is a ghost input. The slot now takes only the requested item, and the Distributor tries to keep it full. Sneak and click it empty-handed to clear it, or hover over the slot for a reminder.

Ghost inputs and requests match the exact item, including enchantments and other data. For a Petri Dish, the contents matter. An empty ghost dish accepts empty dishes. A dish with a colony accepts any colony of that strain, regardless of size or stats. In a Bacterial Analyzer, an empty ghost dish accepts any colony that still needs analysis.

To supply any linked block, select it in the Distributor's screen. On the right you can request up to nine items and three fluids and say how much to keep on hand. Click a request slot with an item or filled bucket, or drag one in from JEI. Scroll to adjust the amount. Hold Shift to adjust items by 16 or fluids by 10,000 mB. Right-click to clear the request. This also works on machines without a screen, for example to supply Etching Acid to an Abyssal Pressure Forge.

For each request, the Distributor tries other linked machines' outputs first, then adjacent chests and tanks, then an adjacent storage network. The Distributor can move output straight from one machine into another. Only leftover output goes into storage, and the Distributor leaves requested supplies in their destination.

***

## <Color id="gold">Storage Networks</Color>

Place an Applied Energistics 2 ME Interface or a Refined Storage Interface against the Distributor, and it pulls the ghost inputs and requests its materials directly from the network. An ME Interface part on a cable works too, as long as it faces the Distributor. The interface needs a channel and power, as it would for anything else.

The Distributor checks how much the destination can accept before taking anything out of network storage. If an item is missing, it gradually backs off to checking every 5 seconds.

***

<RecipeFor id="nautechnical_distributor"/>
