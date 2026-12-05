---
navigation:
  title: Energy Converter
  icon: nautec:energy_converter
  position: 1
  parent: laser_chemistry/laser_chemistry-index.md
item_ids:
  - nautec:energy_converter
  - nautec:creative_power_source
  - nautec:creative_energy_source
  - nautec:energy_conversion_upgrade
  - nautec:advanced_energy_conversion_upgrade
  - nautec:ultimate_energy_conversion_upgrade
---

# <Color id="light_purple">Energy Converter</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="energy_converter" scale="2"/>
  Turns Forge Energy (FE) from other mods into a laser beam.
</Column>

Connect a cable or generator to any side to convert FE into AP. The converter can't turn AP back into FE.

***

## <Color id="gold">Using It</Color>

The converter stores up to 4,000,000 FE.

It converts 10 FE to 1 AP and sends a beam through each face that points toward a receiver within 16 blocks. Receivers split the AP evenly, rounded down. If you set the output to 150 AP, two receivers will get 75 AP each, or four will get 37 each. If you disconnect every receiver, the converter will keep the FE in its buffer.

Right-click the converter to set the AP it sends each tick. The buttons adjust by 1 or 10, with Shift by 10 or 100, and with Ctrl by 100 or 1,000. Read the FE per tick on the screen and choose a rate your generators can sustain. Otherwise the beam cuts out when the buffer empties. Set the rate to 0 to switch it off.

***

## <Color id="gold">Upgrades</Color>

A converter without upgrades sends up to 150 AP per tick. Each upgrade tier has its own slot, with room for eight upgrades of that tier.

| Upgrade | Adds per upgrade | 8 of them add |
|---|---|---|
| <ItemLink id="energy_conversion_upgrade"/> | 150 AP/t | 1,200 AP/t |
| <ItemLink id="advanced_energy_conversion_upgrade"/> | 500 AP/t | 4,000 AP/t |
| <ItemLink id="ultimate_energy_conversion_upgrade"/> | 1,500 AP/t | 12,000 AP/t |

Fill all three slots for 17,350 AP per tick at a cost of 173,500 FE per tick. Removing upgrades brings the rate down to the new limit.

<Recipe id="nautec:energy_conversion_upgrade"/>
<Recipe id="nautec:advanced_energy_conversion_upgrade"/>
<Recipe id="nautec:ultimate_energy_conversion_upgrade"/>

***

## <Color id="gold">Purity</Color>

Its beam has a purity of 0. That runs the [Mixer](mixer.md), the [Deep Sea Drain](drain.md), the [Charger](charger.md), and any Item Transformation that needs no purity. A Focusing Lens can't raise it, since a lens only adds purity to a beam that already has some.

Aim a converter and a pure source into the same block, such as a [Laser Junction](laser_manipulation.md). A Prismarine Crystal at 3.0 purity and a converter together give about 2.6 purity with the power of both beams. See [Beam Optics](nautec:deep_engineering/beam_optics.md) for other pure sources.

<Recipe id="nautec:energy_converter"/>


