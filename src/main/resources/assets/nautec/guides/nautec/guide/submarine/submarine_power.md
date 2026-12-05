---
navigation:
  title: Power and Air
  icon: nautec:prismatic_battery
  position: 2
  parent: submarine/submarine-index.md
---

# <Color id="light_purple">Power and Air</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="prismatic_battery" scale="2"/>
  The Sea Scout's power cell supplies the thrusters, life support, and modules.
</Column>

A full cell holds 1,000,000 power.

***

## <Color id="gold">Running Costs</Color>

An empty hull keeps its charge, whether it's parked or drifting.

| While aboard | Power per tick |
|---|---|
| Sitting still | 1 |
| Moving | 6 more |
| Keeping the crew breathing | 2 more |
| Flying, with a [Flight Module](flight_module.md) | 4 more |

With the thrusters and life support running, you'll use 9 power per tick. A full cell lasts about an hour and a half at that rate. Firing [modules](submarine_modules.md) draws from the same cell and can shorten your trip considerably.

Piloting in creative mode uses no power.

***

## <Color id="gold">Air</Color>

While the cell has any charge, the hull is sealed and everyone aboard keeps a full air bar, however deep you go.

If the cell runs out of power, the readout will show CHG, the thrusters will stop, and you'll start using air just as you would while swimming. Surface or reach a [Sea Scout Dock](submarine_dock.md) before that happens. A [Diving Suit](nautec:getting_started/diving_gear.md) gives you a backup.

***

## <Color id="gold">Charging</Color>

| Source | Rate | Empty to full |
|---|---|---|
| [Sea Scout Dock](submarine_dock.md) | 40 per tick with a 20 AP beam | about 21 minutes at 20 AP |
| <ItemLink id="charger"/> (hull as an item) | what the beam delivers, up to 128 per tick | about 6 and a half minutes at 128 AP, longer with a weaker beam |
| [Solar Module](solar_module.md) | 2,000 every 5 seconds in daylight (about 20 per tick) | about 42 minutes |

Park the hull on the dock to charge it. To use a Charger, pick up the hull first. A 40 AP beam in the Charger matches a dock running on 20 AP. A stronger beam speeds up either machine. If you leave the hull in open water during the day, a Solar Module can recharge it with nobody aboard.
