---
navigation:
  title: Solar Module
  icon: nautec:solar_module
  position: 7
  parent: submarine/submarine-index.md
item_ids:
  - nautec:solar_module
---

# <Color id="light_purple">Solar Module</Color>

<Column alignItems="center" fullWidth={true}>
  <ItemImage id="solar_module" scale="2"/>
  Use sunlight to recharge a Sea Scout, even when nobody's aboard.
</Column>

The Solar Module adds 2,000 power (0.2% of the cell, about 20 per tick) to the hull every 5 seconds while the sun is up and the hull can see the sky.

***

## <Color id="gold">How It Charges</Color>

Install it in any slot. Water lets sunlight through, so you can charge underwater. A solid block overhead stops charging. You'll need daylight in a dimension with a day cycle, which rules out the Nether and the End.

It keeps charging with nobody aboard. A hull parked in open water fills from empty in about 42 minutes of sunlight. A [Sea Scout Dock](submarine_dock.md) charges twice as fast on its minimum 20 AP beam.

***

### <Color id="aqua">Solar Module Recipe</Color>

<Recipe id="nautec:solar_module"/>
