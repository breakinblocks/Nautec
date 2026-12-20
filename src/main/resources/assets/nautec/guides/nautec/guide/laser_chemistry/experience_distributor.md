---
navigation:
  title: Experience Distributor
  icon: nautec:experience_distributor
  position: 13
  parent: laser_chemistry/laser_chemistry-index.md
item_ids:
  - nautec:experience_distributor
---

# <Color id="light_purple">Experience Distributor</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="experience_distributor" scale="2"/>
  Turn liquid experience in your tanks into levels, and store levels as liquid experience.
</Column>

The Experience Distributor doesn't have a tank of its own. You need to link it to tanks that hold liquid experience, such as a [Confined Spawner](confined_spawner.md) or a [Deep Sea Reservoir](nautec:deep_engineering/deep_sea_reservoir.md), and it will move experience between those tanks and you. It doesn't require FE or AP to function.

The glass tank on the block will show how full your linked tanks are as a combined value so it acts like a gauge. Breaking the Experience Distributor doesn't change any experience available so you don't have to worry about losing XP or anything like that.

Each experience point is exactly 20 mB of liquid experience, the same rate the Confined Spawner uses, which is also pretty much the standard conversion rate for most mods that use liquid experience. It's compatible with any other mod's liquid experience that uses the NeoForge tag.

***

## <Color id="gold">Linking Tanks</Color>

Linking is done with a wrench. The [Aquarine Steel Wrench](nautec:getting_started/utilities.md) works in any of its modes, and so does any other mod's wrench.

1. Right-click the Experience Distributor with the wrench.
2. Right-click each tank you want to link.
3. Right-click the Experience Distributor again when you're done.

Tanks can be up to 64 blocks away in the same dimension, and one Experience Distributor keeps up to 8 links. Any block with a fluid tank works, including tanks from other mods. While you're linking, every tank that's already linked will be outlined in the world.

While linking is on, the wrench links blocks instead of turning them. Linking ends after a minute without a new link.

A tank that already holds liquid experience and touches the Experience Distributor's side is automatically linked when you place the Experience Distributor.

To remove a link, right-click the tank with the wrench again during linking, or click the **x** on its row in the Links panel.

***

## <Color id="gold">Retrieving and Storing</Color>

Right-click the Experience Distributor without a wrench to open its screen. The top row shows how much experience your linked tanks hold, in points and in the levels it would give a player starting from zero. The second row shows your own level.

* **Retrieve** gives you 1 level, 10 levels, or everything the tanks hold.
* **Store** takes 1 level, 10 levels, or everything you have.
* **Go to level** sets you to an exact level. Type a level and press **Set** or Enter. The Experience Distributor retrieves or stores whatever that takes. The button beside **Set** goes straight to level 30.

Hover over a button before you click. The readout shows the level you'd end up at and what would be left in storage. A button is grayed out when it would do nothing.

If the tanks don't hold enough for the full amount, you get whatever is available. Fluid worth less than one point stays in the tank. Retrieving stops at level 21,863, which is the most experience a player can hold.

Retrieving drains the tanks in the order they're listed. Storing fills the first listed tank that accepts liquid experience. An empty tank receives Experience Algae unless your pack uses another mod's liquid experience. A Confined Spawner's tank only supports extraction (other mods may add tanks that work similarly so something to keep in mind), so you can retrieve from it but storing passes over it.

***

## <Color id="gold">Enchanting Tables</Color>

Link an Enchanting Table the same way as a tank, and the stored experience will count toward enchanting there instead of your own experience levels.

* When an enchantment asks for more levels than you have, the Experience Distributor boosts you to that level while the table is open. If storage can't reach the highest option, it boosts your experience to the highest one it can.
* When you close the table, your levels go back to what they were before you opened it. Storage has paid for the enchant, and any levels you didn't use are returned.
* If you already had enough levels, the table takes them as usual and storage repays you when you close it.

An Enchanting Table counts toward the 8 links and doesn't hold any actual experience itself since it doesn't have a tank as it exists in vanilla minecraft.

Levels that can't be put back into a tank, for example when the only linked tank is a Confined Spawner, are held inside the Experience Distributor. Held experience counts as stored, is used first, and moves into a tank as soon as one accepts it. Breaking the Experience Distributor drops the held experience as orbs.

***

## <Color id="gold">Links Panel</Color>

Click **Links** beside the title to open the panel. Each row shows a linked block and how much experience it holds. Large amounts are shortened, for example 4.8M, and the full number appears when you hover.

* The cross on a row highlights that tank in the world.
* The **x** removes the link.
* **Show in World** highlights every linked tank.

Highlighting lasts 30 seconds and will be visible through walls. Each tank is outlined and a line back to the Experience Distributor + a label with its amount will be rendered. Green tanks hold experience, gray tanks are empty, purple marks an Enchanting Table, and red links are missing or in an unloaded chunk.

***

<RecipeFor id="experience_distributor"/>
