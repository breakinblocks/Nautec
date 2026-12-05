---
navigation:
  title: Sea Scout Dock
  icon: nautec:submarine_dock
  position: 4
  parent: submarine/submarine-index.md
item_ids:
  - nautec:submarine_dock
---

# <Color id="light_purple">Sea Scout Dock</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="submarine_dock" scale="2"/>
  Recharge your Sea Scout at the dock without picking it up.
</Column>

***

## <Color id="gold">Setting It Up</Color>

Place the dock where you can park above it, including underwater. Aim a steady beam of at least 20 AP at any side (see [Laser Power](nautec:getting_started/laser_power.md)). The dock needs the beam but doesn't consume its power.

Park the hull over the pad so it overlaps the 3 by 3 area above it, no more than 3 blocks up. You'll hear a clunk when the dock clamps onto the hull. If you drive away or the beam drops below 20 AP, the clamp will release. Look at the pad through a <ItemLink id="prism_monocle"/> to check whether the hull is docked.

***

## <Color id="gold">What It Does</Color>

* A 20 AP beam charges the hull at 40 power per tick, about 21 minutes from empty to full. A more powerful beam charges it faster.
* Holds an empty hull still. Once you're in the pilot's seat, you can drive straight off the pad.
* Keeps everyone aboard breathing on the dock's power, even with the hull's cell empty.

***

### <Color id="aqua">Sea Scout Dock Recipe</Color>

<Recipe id="nautec:submarine_dock"/>

***

## <Color id="gold">Stronger Beams</Color>

Charging speed scales with the square root of (beam AP ÷ 20). For example, a steady 80 AP beam will charge the hull at 80 power per tick.

| Beam | Speed |
|---|---|
| 20 AP | ×1 (normal) |
| 80 AP | ×2 |
| 180 AP | ×3 |
| 320 AP | ×4 |

See [Stronger Beams](nautec:getting_started/stronger_beams.md) for the rule and every machine it applies to.
