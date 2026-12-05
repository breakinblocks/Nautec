---
navigation:
  title: Fusion Plant
  icon: nautec:fusion_controller
  position: 8
  parent: deep_engineering/deep_engineering-index.md
item_ids:
  - nautec:fusion_controller
  - nautec:fusion_casing
  - nautec:aquamarine_structural_glass
  - nautec:laser_injector
  - nautec:fusion_collector
  - nautec:containment_coil
  - nautec:fusion_port
---

# <Color id="light_purple">Fusion Plant</Color>

<Column alignItems="center" fullWidth={true}>
  <Row>
    <ItemImage id="fusion_controller" scale="2"/>
    <ItemImage id="laser_injector" scale="2"/>
    <ItemImage id="containment_coil" scale="2"/>
  </Row>
  The Fusion Plant generates Forge Energy (FE) for other mods' machines from Salt Water and laser beams. A Cultivated Prismarine Crystal sits at its core.
</Column>

The Laser Injectors fire into the crystal heart, which sends plasma beams to the two Fusion Collectors. Expect around 20,000 FE/t from a small chamber. A large chamber with a full set of Containment Coils can generate 300,000 FE/t, or up to 700,000 FE/t with satellite crystals in its corners.

***

## <Color id="gold">What It Needs</Color>

* Grow a Cultivated Prismarine Crystal for the heart ([Crystal Cultivation](crystal_cultivation.md)).
* Supply beams of purity 2.0 or higher. At purity 3.0, the base yield is 50 FE per AP. A [Bacterial Fuel Cell](nautec:aquatic_biology/bacterial_fuel_cell.md) at its highest purity (2.5) gives five sixths of that. For more FE per AP, route the beams through another crystal before they reach the injectors. See Running It for yields above 3.0.
* A steady supply of Salt Water from [Deep Sea Drains](nautec:laser_chemistry/drain.md).
* Build the parts shown below and set aside a Nether Star for the controller. Check each part's crafting recipe in JEI.

***

## <Color id="gold">Building the Chamber</Color>

Center the crystal in a hollow chamber with a square floor. Leave 6 blocks of interior height for the crystal and choose an interior width and depth of 3, 5, 7, or 9 blocks. Build the walls, floor, and ceiling one block thick.

<GameScene zoom="2.5" background="#333333" interactive={true}>
  <Block id="nautec:fusion_casing" x="0" y="0" z="0"/>
  <Block id="nautec:fusion_casing" x="1" y="0" z="0"/>
  <Block id="nautec:fusion_casing" x="2" y="0" z="0"/>
  <Block id="nautec:fusion_casing" x="3" y="0" z="0"/>
  <Block id="nautec:fusion_casing" x="4" y="0" z="0"/>
  <Block id="nautec:fusion_casing" x="0" y="0" z="1"/>
  <Block id="nautec:aquamarine_structural_glass" x="1" y="0" z="1"/>
  <Block id="nautec:aquamarine_structural_glass" x="2" y="0" z="1"/>
  <Block id="nautec:aquamarine_structural_glass" x="3" y="0" z="1"/>
  <Block id="nautec:fusion_casing" x="4" y="0" z="1"/>
  <Block id="nautec:fusion_casing" x="0" y="0" z="2"/>
  <Block id="nautec:aquamarine_structural_glass" x="1" y="0" z="2"/>
  <Block id="nautec:fusion_collector" x="2" y="0" z="2"/>
  <Block id="nautec:aquamarine_structural_glass" x="3" y="0" z="2"/>
  <Block id="nautec:fusion_casing" x="4" y="0" z="2"/>
  <Block id="nautec:fusion_casing" x="0" y="0" z="3"/>
  <Block id="nautec:aquamarine_structural_glass" x="1" y="0" z="3"/>
  <Block id="nautec:aquamarine_structural_glass" x="2" y="0" z="3"/>
  <Block id="nautec:aquamarine_structural_glass" x="3" y="0" z="3"/>
  <Block id="nautec:fusion_casing" x="4" y="0" z="3"/>
  <Block id="nautec:fusion_casing" x="0" y="0" z="4"/>
  <Block id="nautec:fusion_casing" x="1" y="0" z="4"/>
  <Block id="nautec:fusion_casing" x="2" y="0" z="4"/>
  <Block id="nautec:fusion_casing" x="3" y="0" z="4"/>
  <Block id="nautec:fusion_casing" x="4" y="0" z="4"/>
  <Block id="nautec:fusion_casing" x="0" y="1" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="1" y="1" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="2" y="1" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="3" y="1" z="0"/>
  <Block id="nautec:fusion_casing" x="4" y="1" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="1" z="1"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="1" z="2"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="1" z="3"/>
  <Block id="nautec:fusion_casing" x="0" y="1" z="4"/>
  <Block id="nautec:fusion_casing" x="4" y="1" z="4"/>
  <Block id="nautec:fusion_casing" x="0" y="2" z="0"/>
  <Block id="nautec:containment_coil" x="1" y="2" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="2" y="2" z="0"/>
  <Block id="nautec:containment_coil" x="3" y="2" z="0"/>
  <Block id="nautec:fusion_casing" x="4" y="2" z="0"/>
  <Block id="nautec:fusion_port" x="0" y="2" z="1"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="2" z="2"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="2" z="3"/>
  <Block id="nautec:fusion_casing" x="0" y="2" z="4"/>
  <Block id="nautec:fusion_casing" x="4" y="2" z="4"/>
  <Block id="nautec:fusion_casing" x="0" y="3" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="1" y="3" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="2" y="3" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="3" y="3" z="0"/>
  <Block id="nautec:fusion_casing" x="4" y="3" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="3" z="1"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="3" z="2"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="3" z="3"/>
  <Block id="nautec:fusion_casing" x="0" y="3" z="4"/>
  <Block id="nautec:fusion_casing" x="4" y="3" z="4"/>
  <Block id="nautec:fusion_casing" x="0" y="4" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="1" y="4" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="2" y="4" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="3" y="4" z="0"/>
  <Block id="nautec:fusion_casing" x="4" y="4" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="4" z="1"/>
  <Block id="nautec:laser_injector" x="0" y="4" z="2" p:facing="east"/>
  <Block id="nautec:laser_injector" x="4" y="4" z="2" p:facing="west"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="4" z="3"/>
  <Block id="nautec:fusion_casing" x="0" y="4" z="4"/>
  <Block id="nautec:fusion_casing" x="4" y="4" z="4"/>
  <Block id="nautec:fusion_casing" x="0" y="5" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="1" y="5" z="0"/>
  <Block id="nautec:fusion_controller" x="2" y="5" z="0" p:facing="north"/>
  <Block id="nautec:aquamarine_structural_glass" x="3" y="5" z="0"/>
  <Block id="nautec:fusion_casing" x="4" y="5" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="5" z="1"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="5" z="2"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="5" z="3"/>
  <Block id="nautec:fusion_casing" x="0" y="5" z="4"/>
  <Block id="nautec:fusion_casing" x="4" y="5" z="4"/>
  <Block id="nautec:fusion_casing" x="0" y="6" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="1" y="6" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="2" y="6" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="3" y="6" z="0"/>
  <Block id="nautec:fusion_casing" x="4" y="6" z="0"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="6" z="1"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="6" z="2"/>
  <Block id="nautec:aquamarine_structural_glass" x="0" y="6" z="3"/>
  <Block id="nautec:fusion_casing" x="0" y="6" z="4"/>
  <Block id="nautec:fusion_casing" x="4" y="6" z="4"/>
  <Block id="nautec:fusion_casing" x="0" y="7" z="0"/>
  <Block id="nautec:fusion_casing" x="1" y="7" z="0"/>
  <Block id="nautec:fusion_casing" x="2" y="7" z="0"/>
  <Block id="nautec:fusion_casing" x="3" y="7" z="0"/>
  <Block id="nautec:fusion_casing" x="4" y="7" z="0"/>
  <Block id="nautec:fusion_casing" x="0" y="7" z="1"/>
  <Block id="nautec:fusion_casing" x="4" y="7" z="1"/>
  <Block id="nautec:fusion_casing" x="0" y="7" z="2"/>
  <Block id="nautec:fusion_collector" x="2" y="7" z="2"/>
  <Block id="nautec:fusion_casing" x="4" y="7" z="2"/>
  <Block id="nautec:fusion_casing" x="0" y="7" z="3"/>
  <Block id="nautec:fusion_casing" x="4" y="7" z="3"/>
  <Block id="nautec:fusion_casing" x="0" y="7" z="4"/>
  <Block id="nautec:fusion_casing" x="1" y="7" z="4"/>
  <Block id="nautec:fusion_casing" x="2" y="7" z="4"/>
  <Block id="nautec:fusion_casing" x="3" y="7" z="4"/>
  <Block id="nautec:fusion_casing" x="4" y="7" z="4"/>
  <BoxAnnotation min="2 1 2" max="3 7 3" color="#52e8ff" thickness="0.6">
    The Cultivated Prismarine Crystal stands here, filling the chamber from floor to ceiling.
  </BoxAnnotation>
  <BlockAnnotation x="2" y="5" z="0" color="#ffd86b">
    Fusion Controller, in a side wall, facing out.
  </BlockAnnotation>
  <BlockAnnotation x="0" y="4" z="2" color="#52e8ff">
    Laser Injector, in the middle of a side wall at the height of the crystal core, pointing at it.
  </BlockAnnotation>
  <BlockAnnotation x="2" y="0" z="2" color="#b8a6ff">
    Fusion Collector, in the middle of the floor. Another goes in the middle of the ceiling.
  </BlockAnnotation>
  <BlockAnnotation x="1" y="2" z="0" color="#ffd86b">
    Containment Coil, anywhere in a wall, floor, or ceiling.
  </BlockAnnotation>
  <BlockAnnotation x="0" y="2" z="1" color="#8cc4f2">
    Fusion Port, anywhere in a wall, floor, or ceiling.
  </BlockAnnotation>
  <IsometricCamera yaw="135" pitch="25"/>
</GameScene>

The scene leaves out two walls and the ceiling so you can see inside.

* <ItemLink id="fusion_casing"/> goes on every edge of the box.
* The rest of the walls, floor, and ceiling can be <ItemLink id="aquamarine_structural_glass"/>, Fusion Casing, Containment Coils, or Fusion Ports. Glass lets you watch the plasma.
* A <ItemLink id="fusion_collector"/> goes in the middle of the ceiling and another in the middle of the floor, in line with the crystal.
* A <ItemLink id="laser_injector"/> goes in the middle of any side wall, level with the crystal's core (the fourth block up from its base). Place it while looking into the chamber so it points at the crystal. Up to four fit, one per wall.
* Set the <ItemLink id="fusion_controller"/> in a side wall away from the edges, facing out. The crystal must be 2 to 5 blocks behind it.
* Leave the inside empty apart from the crystal and any satellite crystals in its corners (see Satellite Crystals below). Air and water are both fine, so the plant can be built underwater.

Right-click the controller or any Fusion Port to open the screen. If the chamber won't form, check the bottom line for the first part to fix.

***

## <Color id="gold">Running It</Color>

1. **Fuel.** Pipe Salt Water into the controller or a <ItemLink id="fusion_port"/>. They don't require anything else.
2. **Ignition.** From outside the plant, send a beam through the back of each injector you use. A cold plant stores its first 5,000,000 AP as heat. Watch the left bar on the screen. Heating takes about 40 seconds at 6,000 AP/t or several minutes with a small supply.
3. **Power.** Once the heat bar fills, the plant generates 50 FE per AP at purity 3.0, or 40 FE per AP at purity 2.4. Above purity 3.0, each extra point adds less to the yield. Compared with purity 3.0, you'll get about 1.35 times as much FE per AP at purity 6, 1.55 times at 9, and 1.69 times at 12. See [Bacterial Enrichment Catalyst](bacterial_enrichment_catalyst.md) for purer beams.
4. **Burn.** Each mB of Salt Water produces 2,000 FE. At 300,000 FE/t, allow 150 mB of Salt Water per tick, the output of six Deep Sea Drains.
5. **Output.** The controller and every Fusion Port push FE into any cable or machine touching them.

If you lose fuel or beam power, a fully heated plant will cool in 20 seconds. Restart sooner and you'll only need to replace the missing heat.

***

## <Color id="gold">Output Ceiling</Color>

When the screen shows **At ceiling**, you've reached the chamber's output limit. A stronger beam won't generate more FE until you raise that limit.

| Inside | Ceiling |
|---|---|
| 3 x 3 | 20,000 FE/t |
| 5 x 5 | 50,000 FE/t |
| 7 x 7 | 100,000 FE/t |
| 9 x 9 | 200,000 FE/t |

Each <ItemLink id="containment_coil"/> in the shell adds 4,000 FE/t, up to 300,000 FE/t in total. A 9 x 9 chamber reaches that with 25 coils and 6,000 AP/t from beams of purity 3.0.

***

## <Color id="gold">Heart Purity</Color>

The heart's own purity raises the chamber ceiling and maximum output by 10% per point above 3.0. A purity 6 heart adds 30%. An enriched purity 12 heart adds 90%.

A crystal in a formed plant can't be enriched. Use a [Bacterial Enrichment Catalyst](bacterial_enrichment_catalyst.md) outside, then pick up the crystal with a wrench and install it as the heart.

***

## <Color id="gold">Satellite Crystals</Color>

A 7 x 7 or 9 x 9 chamber has room for more crystals. Set a Cultivated Prismarine Crystal in each of the four inner corners, standing on the floor and reaching the ceiling the same way the heart does. Each satellite crystal:

* adds 100,000 FE/t to the ceiling and raises the 300,000 FE/t limit by the same amount
* adds 10 FE to what each AP injected makes, so 50 becomes 60 with one satellite and 90 with all four

<GameScene zoom="2.5" background="#333333" interactive={true}>
  <ImportStructure src="fusion_plant_satellites.nbt" />
  <IsometricCamera yaw="225" pitch="30" />
  <BoxAnnotation min="3.97 0.97 3.97" max="5.03 7.03 5.03" color="#52e8ff" thickness="0.06" alwaysOnTop={true}>
    **Heart.** The Cultivated Prismarine Crystal the plant is built around stands here, floor to ceiling.
  </BoxAnnotation>
  <BoxAnnotation min="0.97 0.97 0.97" max="2.03 7.03 2.03" color="#ff6ec7" thickness="0.06" alwaysOnTop={true}>
    **Satellite crystal.** A Cultivated Prismarine Crystal stands here, floor to ceiling.
  </BoxAnnotation>
  <BoxAnnotation min="6.97 0.97 0.97" max="8.03 7.03 2.03" color="#ff6ec7" thickness="0.06" alwaysOnTop={true}>
    **Satellite crystal.** A Cultivated Prismarine Crystal stands here, floor to ceiling.
  </BoxAnnotation>
  <BoxAnnotation min="0.97 0.97 6.97" max="2.03 7.03 8.03" color="#ff6ec7" thickness="0.06" alwaysOnTop={true}>
    **Satellite crystal.** A Cultivated Prismarine Crystal stands here, floor to ceiling.
  </BoxAnnotation>
  <BoxAnnotation min="6.97 0.97 6.97" max="8.03 7.03 8.03" color="#ff6ec7" thickness="0.06" alwaysOnTop={true}>
    **Satellite crystal.** A Cultivated Prismarine Crystal stands here, floor to ceiling.
  </BoxAnnotation>
  <BoxAnnotation min="3.97 4.97 -0.03" max="5.03 6.03 1.03" color="#ffd86b" thickness="0.06" alwaysOnTop={true}>
    **Fusion Controller.** In a side wall away from the edges, facing out.
  </BoxAnnotation>
  <BoxAnnotation min="3.97 3.97 -0.03" max="5.03 5.03 1.03" color="#52e8ff" thickness="0.06" alwaysOnTop={true}>
    **Laser Injector.** In the middle of a side wall, level with the crystal core, pointing at it. This plant has one on each wall.
  </BoxAnnotation>
  <BoxAnnotation min="3.97 -0.03 3.97" max="5.03 1.03 5.03" color="#b8a6ff" thickness="0.06" alwaysOnTop={true}>
    **Fusion Collector.** In the middle of the floor, and another in the middle of the ceiling.
  </BoxAnnotation>
  <BoxAnnotation min="7.97 1.97 0.97" max="9.03 3.03 2.03" color="#ffb74d" thickness="0.06" alwaysOnTop={true}>
    **Containment Coil.** The east wall has two rows of them. Each adds 4,000 FE/t to the ceiling.
  </BoxAnnotation>
  <BoxAnnotation min="-0.03 1.97 3.97" max="1.03 3.03 5.03" color="#8cc4f2" thickness="0.06" alwaysOnTop={true}>
    **Fusion Port.** Takes Salt Water and gives FE, like the controller.
  </BoxAnnotation>
</GameScene>

This 7 x 7 plant uses 88 Fusion Casings on the edges, 244 Aquarine Structural Glass, 14 Containment Coils, 4 Laser Injectors, 2 Fusion Collectors, a Fusion Port, and the controller. That's 354 blocks plus the heart and four satellites. The colored markers show where to place the five crystals.

| Satellites | Most output | FE per AP | AP/t of purity 3.0 to reach it |
|---|---|---|---|
| 0 | 300,000 FE/t | 50 | 6,000 |
| 1 | 400,000 FE/t | 60 | 6,667 |
| 2 | 500,000 FE/t | 70 | 7,143 |
| 3 | 600,000 FE/t | 80 | 7,500 |
| 4 | 700,000 FE/t | 90 | 7,778 |

Grow each satellite in a cradle with 10,000,000 AP (see [Crystal Cultivation](crystal_cultivation.md)). Check the Satellites line on the plant screen after placing them. If a satellite is outside the four inner corners, the chamber won't form. For 700,000 FE/t, supply 350 mB of Salt Water per tick, the output of 14 Deep Sea Drains.

<Color id="gold">Tip</Color>: an [Energy Converter](nautec:laser_chemistry/energy_converter.md) can convert some of the plant's FE back into AP to power its injectors. Converter beams have a purity of 0, so send them through another Prismarine Crystal first to bring them up to its purity.
