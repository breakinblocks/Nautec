---
navigation:
  title: Hull and Repair
  icon: nautec:submarine
  position: 3
  parent: submarine/submarine-index.md
---

# <Color id="light_purple">Hull and Repair</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="submarine" scale="2"/>
  Check the Sea Scout's hull health and repair it before launching after a breach.
</Column>

While you're aboard, attackers hit the hull. Its own health and armor protect the crew.

***

## <Color id="gold">Hull Strength</Color>

| | Default |
|---|---|
| Hull points | 80 (40 hearts) |
| Armor | 20, the same as full diamond |
| Armor toughness | 8, the same as full diamond |

Fit an [Armor Module](armor_module.md) to increase toughness and prevent knockback, or a [Shield Module](shield_module.md) to absorb hits using the hull's power.

When you board, creatures hunting you within 32 blocks will switch to the hull. New attackers will target it too. Fire the [Stealth Module](stealth_module.md) to shake them.

The hull takes no damage from drowning, freezing, suffocating in blocks, crowding, or falling, and nobody aboard can damage it. Potions and healing have no effect on it.

***

## <Color id="gold">Self Repair</Color>

By default, the hull recovers 1% of its health every 10 seconds, even while it's empty. You can leave a lightly damaged Sea Scout parked to let it recover.

Check the HULL row on the pilot's readout for the remaining hull percentage (see [Piloting](submarine_controls.md)).

***

## <Color id="gold">Breaching</Color>

If the hull runs out of points, you and your passenger will land outside unharmed. Pick up the breached hull to recover its modules and stored charge. You'll need to repair it on an anvil before you can launch it again.

<Color id="gold">Tip</Color>: Wear a [Diving Suit](nautec:getting_started/diving_gear.md) if you plan to keep piloting a damaged hull. If it breaks, you'll be in the water where it went down.

***

## <Color id="gold">Repairing on an Anvil</Color>

<ItemImage id="deep_steel_plating" scale="1"/>

Put the damaged hull in the left anvil slot and <ItemLink id="deep_steel_plating"/> in the right. Each plate repairs 20% of the hull for 2 levels. Five will restore a breached hull to full health. The anvil uses only as many as the hull needs.

You can also use the anvil before a breach. Make Deep Steel Plating in the [Abyssal Pressure Forge](nautec:deep_engineering/pressure_forge.md).
