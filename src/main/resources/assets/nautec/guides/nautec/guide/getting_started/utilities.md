---
navigation:
  title: Tools and Utilities
  icon: nautec:aquarine_steel_wrench
  position: 7
  parent: getting_started/getting_started-index.md
item_ids:
  - nautec:aquarine_steel_wrench
  - nautec:configuration_card
---

# <Color id="light_purple">Tools and Utilities</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="aquarine_steel_wrench" scale="2"/>
  Turn blocks, link laser connections, and choose which faces a pipe can use. Compatible with most modded items that allow the use of a wrench.
</Column>

***

<Row>
  <ItemImage id="aquarine_steel_wrench"/>
  ### <Color id="aqua">Aquarine Steel Wrench</Color>
</Row>

Sneak and right-click the air to cycle through the wrench's four modes. Check its tooltip or the message above your hotbar for the selected mode.

* Rotate: right-click any block with a facing, such as the <ItemLink id="aquatic_catalyst"/>, a relay, or a machine, to turn it to its next direction. Keep clicking to go all the way round.
* Item Sides and Fluid Sides: right-click a face of a machine to change what hoppers and pipes can do through it, and sneak right-click to step back. In Item Sides mode, any block of a formed Bio Reactor or Industrial Bio Reactor sets that side of the whole reactor. See Side Configuration below.
* Link: right-click the sender, such as a <ItemLink id="prismarine_laser_relay"/>, a <ItemLink id="laser_junction"/>, or an <ItemLink id="aquatic_catalyst"/>, then right-click the relay or machine you want to power. The wrench turns the two blocks to face each other. On a junction it opens the matching input or output instead. The blocks must line up within beam range. Check the message above your hotbar for obstructions.

  While you're linking blocks, the wrench tooltip shows which sender you selected. To cancel, right-click the air or a block that neither sends nor accepts beams. In Link mode you can click a machine without opening its screen. Watch for the warning when you try to turn a relay around a corner. Turning its front toward the new target turns its back away from the incoming beam. Use a <ItemLink id="laser_junction"/> for the corner.

You can also use the wrench on these blocks in any mode:

* An unformed Augmentation Station, Bio Reactor, Industrial Bio Reactor, or Deep Sea Drain forms its multiblock when you click the controller block without sneaking.
* A <ItemLink id="gateway"/> forms its ring when you click it, and a sneak right-click on a formed ring will cause the segments to retract and packs the whole ring into one item. See [Gateway](nautec:deep_engineering/gateway.md).
* Sneak right-clicking a Prismarine Crystal you grew yourself picks the whole crystal up. Wild crystals can't be moved. See [Crystal Cultivation](nautec:deep_engineering/crystal_cultivation.md).
* Right-clicking a Sea Scout opens its module screen. See [Sea Scout](nautec:submarine/submarine.md).
* A <ItemLink id="laser_junction"/> face becomes an input with a right-click and an output with a sneak right-click. Clicking a face again the same way turns it off.
* To open a laser port on a formed [Bio Reactor](nautec:aquatic_biology/bio_reactor.md), click a top edge block. On a formed [Industrial Bio Reactor](nautec:aquatic_biology/industrial_bio_reactor.md), click a roof block. A second click closes either reactor port. Switch out of Item Sides mode first, or you'll change the reactor's item settings. On a formed [Deep Sea Drain](nautec:laser_chemistry/drain.md), click any face of a middle wall block. Aim the beam at the outer side of that wall.

<Recipe id="nautec:aquarine_wrench"/>

***

## <Color id="gold">Side Configuration</Color>

Every NauTec machine that holds items or fluids lets you choose, face by face, what automation can occur on that face. Items and fluids are set separately. Each face has one of four modes:

* Insert and Extract (green): hoppers and pipes can insert into the input slots and extract from the output slots. Every face starts like this.
* Insert (blue): hoppers and pipes can insert, nothing comes out.
* Extract (orange): hoppers and pipes can extract, nothing goes in.
* Off (gray): Automation can't interact with this at all

A pipe can only insert ingredients and extract results. Changing a face mode won't let it pull ingredients back out.

Change a face with the wrench in Item Sides or Fluid Sides mode, or open the machine and click the small tab on the right edge of its screen. The tab opens a cross of six faces. There should be a selector for front, back, left, right, top, and bottom. These are all relative to you standing on front of the machine. Left-click a face for the next mode and right-click for the previous one. Machines that hold both items and fluids have Items and Fluids buttons above the faces. Machines without a facing, or facing straight up or down, treat north as their front.

The Bio Reactor and Industrial Bio Reactor have one item setting per side for the whole structure. The faces in the reactor's screen stand for the six outer sides of the multiblock, with its north side as the front. Other multiblocks such as the Deep Sea Drain and the Fusion Plant keep their own rules, described on their pages.

***

<Row>
  <ItemImage id="configuration_card"/>
  ### <Color id="aqua">Configuration Card</Color>
</Row>

Sneak and right-click a machine to copy its settings onto the card. Right-click another block to paste them, even if it normally opens a screen. The tooltip lists the source and the settings you copied. Sneak and right-click the air to clear the card.

* The side configuration pastes onto any machine with side configuration, so one card can set up a whole row of different machines the same way.
* A block's settings only paste onto the same kind of block:
  * a <ItemLink id="confined_spawner"/>'s filter and whitelist mode
  * a <ItemLink id="resonance_node"/>'s network, input or output mode, priority, limit, and chunk loading
  * an <ItemLink id="uplink_array"/>'s network and chunk loading
  * a <ItemLink id="laser_junction"/>'s input and output faces
  * a Conduit Tap's faces
  * a <ItemLink id="laser_purification_smelter"/>'s auto-distribute setting
* Upgrades and filters copy as well, onto the same kind of block so a Conduit Tap's upgrade and filter, an <ItemLink id="energy_converter"/>'s upgrades, a Bio Reactor's upgrades, and a Laser Purification Smelter's conduit upgrade. Pasting takes them from your inventory and gives you back whatever the target had in those slots, if anything. If you're missing any, nothing gets pasted and the card will instead tell you what you need.

Pasting a resonance network checks that you're allowed to use it, the same as choosing it in the screen.

<Recipe id="nautec:configuration_card"/>
