---
navigation:
  title: Shield Module
  icon: nautec:shield_module
  position: 12
  parent: submarine/submarine-index.md
item_ids:
  - nautec:shield_module
---

# <Color id="light_purple">Shield Module</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="shield_module" scale="2"/>
  Use the Sea Scout's power cell to absorb hits or drive nearby creatures back.
</Column>

***

## <Color id="gold">Passive Shield</Color>

Install the shield in any slot. The hull's armor reduces each hit first. The shield then draws 10,000 power from the Sea Scout's cell for each heart it absorbs. If there's too little charge left, the hull takes the remaining damage.

A full cell absorbs up to 100 hearts, but the same cell also runs the thrusters and keeps the crew breathing. Watch the PWR row in a fight, because a long one can drain the cell and cut your air.

Damage that bypasses armor goes straight through the shield to the hull. That includes magic, fire, and a Warden's sonic boom.

***

## <Color id="gold">Discharge</Color>

| | Default |
|---|---|
| Power per discharge | 25,000 |
| Radius | 5 blocks around the hull |
| Damage | 10 (5 hearts) |
| Stun | 3 seconds |
| Cooldown | 5 seconds |

Fire the module to send a ring out from the hull. It knocks back every living thing within 5 blocks except your crew, deals 10 damage, and applies Stunned for 3 seconds. A stunned creature loses its target and can't move or attack.

Other players, pets, and passive creatures can all be hit. Give them room before you fire.

***

### <Color id="aqua">Shield Module Recipe</Color>

<Recipe id="nautec:shield_module"/>
