---
navigation:
  title: Augmentation Station
  icon: nautec:augmentation_station
  position: 1
  parent: laser_augmentation/laser_augmentation-index.md
item_ids:
  - nautec:augmentation_station
  - nautec:augmentation_station_extension
  - nautec:claw_robot_arm
---

# <Color id="light_purple">Augmentation Station</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="augmentation_station" scale="2"/>
  Install or remove augments while standing on the station's center block.
</Column>

Load the parts into the four extensions around the center. Each extension you use needs a robot arm.

***

## <Color id="gold">Building It</Color>

The structure is one layer, 5 by 5, with the corners left empty:

* The Augmentation Station in the middle.
* Polished Prismarine directly north, south, east, and west of it.
* Aquarine Steel Blocks on the four diagonals.
* An Augmentation Station Extension two blocks out on each side.

<GameScene zoom="4" background="#333333" interactive={true}>
  <Block id="nautec:augmentation_station_extension" x="2" y="0" z="0"/>
  <Block id="nautec:aquarine_steel_block" x="1" y="0" z="1"/>
  <Block id="nautec:polished_prismarine" x="2" y="0" z="1"/>
  <Block id="nautec:aquarine_steel_block" x="3" y="0" z="1"/>
  <Block id="nautec:augmentation_station_extension" x="0" y="0" z="2"/>
  <Block id="nautec:polished_prismarine" x="1" y="0" z="2"/>
  <Block id="nautec:augmentation_station" x="2" y="0" z="2"/>
  <Block id="nautec:polished_prismarine" x="3" y="0" z="2"/>
  <Block id="nautec:augmentation_station_extension" x="4" y="0" z="2"/>
  <Block id="nautec:aquarine_steel_block" x="1" y="0" z="3"/>
  <Block id="nautec:polished_prismarine" x="2" y="0" z="3"/>
  <Block id="nautec:aquarine_steel_block" x="3" y="0" z="3"/>
  <Block id="nautec:augmentation_station_extension" x="2" y="0" z="4"/>
  <IsometricCamera yaw="225" pitch="30"/>
</GameScene>

Right-click the center block with the <ItemLink id="aquarine_steel_wrench"/> without sneaking. You need all four extensions to form the station, even for a recipe that uses just one. If part of the station breaks, replace it and use the wrench again.

***

## <Color id="gold">Loading an Extension</Color>

Right-click a formed extension to open it. It has two slots, each holding one item:

* Put a <ItemLink id="claw_robot_arm"/> in the top slot so the station can use the part below it.
* The bottom slot takes the part you want installed.

For a single-part augment, load one extension and leave the others empty. Vent Carapace needs a Chitin Plate in each of the four extensions. If the augment doesn't appear, check for an extra part.

***

## <Color id="gold">Powering It</Color>

Aim a beam of at least 25 AP up into each extension holding a part. Keep the beams on throughout installation. They won't lose any power, and empty extensions don't need a beam.

Since the beam has to enter through the bottom, put your catalyst or relay under the floor and fire it straight up. See [Laser Power](nautec:getting_started/laser_power.md) for getting a beam started.

***

## <Color id="gold">Using It</Color>

Stand on the middle block for half a second to open the station's screen. You can leave it open while adjusting parts or beams.

* The status bar at the top says whether the station is ready, and if not, what is wrong. Hover over it for the full explanation.
* The augment box shows what the loaded parts would install.
* Check the four columns for the loaded parts and their beams. A red frame means the extension has no Claw Robot Arm. The beam reading turns green at 25 AP and stays red below it. Hover over a column for details.
* Hover over yourself on the left to see the augments you already have.

Pick a body slot along the bottom and press Apply. If that slot is occupied, Apply will turn red. Hover over it to see which augment you'd replace. To reopen the screen, step off and back on. If you see a reminder above your hotbar, the station still needs to be formed.

The arms hold you in place during installation. With a 25 AP beam on each part, it takes four seconds. If you step off, remove a part, or lose beam power below 25 AP, the installation will stop and you'll keep the parts. A successful install consumes the parts and leaves the Claw Robot Arms in place.

To remove an augment, take every part out of the extensions first. With nothing loaded, the buttons along the bottom list your occupied slots and Apply becomes Remove. Select a slot and press Remove. You'll be held in place for four seconds. The parts then return to your inventory or drop at your feet if they won't fit. Removal doesn't require a beam.

See [Player Augmentation](augmentation.md) for slot conflicts and how to keep the old part when you replace an augment.

***

## <Color id="gold">Recipes</Color>

<Recipe id="nautec:augmentation_station"/>

<Recipe id="nautec:augmentation_station_extension"/>

<Recipe id="nautec:claw_robot_arm"/>

***

## <Color id="gold">Stronger Beams</Color>

Installation speed scales with the square root of (beam AP ÷ 25). If several extensions hold parts, the weakest of their beams will set the speed.

| Beam | Speed |
|---|---|
| 25 AP | ×1 (normal) |
| 100 AP | ×2 |
| 225 AP | ×3 |
| 400 AP | ×4 |

See [Stronger Beams](nautec:getting_started/stronger_beams.md) for the rule and every machine it applies to.
