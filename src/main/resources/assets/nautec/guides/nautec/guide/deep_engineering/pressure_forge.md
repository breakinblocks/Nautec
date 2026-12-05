---
navigation:
  title: Abyssal Pressure Forge
  icon: nautec:pressure_forge
  position: 3
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:pressure_forge
  - nautec:pressure_synthesizer
  - nautec:atlantean_pressure_synthesizer
---

# <Color id="light_purple">Abyssal Pressure Forge</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="pressure_forge" scale="2"/>
  Use a laser beam and Etching Acid to press materials in deep water.
</Column>

The Abyssal Pressure Forge makes Flawless Prismarine Crystals, Atlantic Gold Ingots, and Deep Steel Plating. For your first Forge, choose a deep seafloor or flood a deep shaft.

***

## <Color id="gold">Requirements</Color>

Keep all five requirements met throughout the press. If one fails, you'll have to start that item over.

* **Depth.** Build at Y 0 or lower. Each recipe also has its own maximum Y, listed below.
* **Water.** Fill the 8 blocks directly above the Forge with water sources, or fit a Pressure Synthesizer.
* **Power.** Aim a beam of at least 40 AP/t at the top or any of the four sides.
* **Purity.** Match or exceed the recipe's beam purity.
* **Etching Acid.** Each press uses 250 mB. The tank holds 4,000 mB.

***

## <Color id="gold">Recipes</Color>

| Input | Output | Purity | Max Y | Time |
|---|---|---|---|---|
| Resonant Shard | Flawless Prismarine Crystal | 2.0 | -20 | 10 seconds |
| Block of Gold | 2 Atlantic Gold Ingots | 2.0 | -20 | 15 seconds |
| Aquarine Steel Ingot | Deep Steel Plating | 2.5 | -40 | 15 seconds |

The recipes are also shown in JEI. See [Deep Materials](materials.md) for what the outputs are used for.

***

## <Color id="gold">Using It</Color>

Right-click the Forge with an empty hand. Below the slots and acid tank, the checklist shows which requirements you've met in green. Hover over a red line to see what's missing, or click the progress arrow to open the Forge recipes in JEI.

To load by hand, right-click with a forgeable item or fill the tank with an <ItemLink id="etching_acid_bucket"/>.

Hoppers and item pipes can insert ingredients and extract finished items through any face. Fluid pipes can supply Etching Acid through any face too. Use [Side Configuration](nautec:getting_started/utilities.md) to set each face separately for items and fluids. Connect to the sides of the Forge if it needs water above it. It presses one item at a time and won't finish until there's room in the output.

Look through a <ItemLink id="prism_monocle"/> for "Under pressure", the acid level, and beam purity. If the Forge lacks pressure, the monocle shows the depth and water still required.

## <Color id="gold">Pressure Synthesizers</Color>

Right-click the Forge with a synthesizer to fit it, or place it in the synthesizer slot. To remove it, empty that slot or sneak and right-click with an empty hand. If you swap synthesizers or break the Forge, you'll get the fitted synthesizer back. Look through a <ItemLink id="prism_monocle"/> to check which upgrade is fitted.

<Row>
  <ItemImage id="pressure_synthesizer"/>
  <ItemImage id="atlantean_pressure_synthesizer"/>
</Row>

* The <ItemLink id="pressure_synthesizer"/> replaces the column of water above the Forge. The Forge still has to be at Y 0 or lower, and each recipe's own maximum Y still applies.
* The <ItemLink id="atlantean_pressure_synthesizer"/> lets the Forge run at any height without water above it. Recipes ignore their maximum Y.

Make both upgrades in the [Mixer](nautec:laser_chemistry/mixer.md). Check their Mixing recipes in JEI. You'll need a working Forge under real water to make your first Flawless Prismarine Crystal.

<Color id="gold">Tip</Color>: Laser beams pass through water. A <ItemLink id="bacterial_fuel_cell"/> at full purity (2.5) covers all three recipes, and so does a <ItemLink id="prismarine_crystal"/> (3.0), routed through relays or a [Laser Junction](nautec:laser_chemistry/laser_manipulation.md) to turn corners.

***

### <Color id="aqua">Abyssal Pressure Forge Recipe</Color>

<Recipe id="nautec:pressure_forge"/>

***

## <Color id="gold">Stronger Beams</Color>

Pressing speed scales with the square root of (incoming AP ÷ 40).

| Beam | Speed |
|---|---|
| 40 AP | ×1 (normal) |
| 160 AP | ×2 |
| 360 AP | ×3 |
| 640 AP | ×4 |

The recipe times assume a 40 AP beam. A faster press uses the same amount of Etching Acid.

Compare other machines in [Stronger Beams](nautec:getting_started/stronger_beams.md).
