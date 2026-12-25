---
navigation:
  title: Stronger Beams
  icon: nautec:focusing_lens
  position: 2
  parent: getting_started/getting_started-index.md
---

# <Color id="light_purple">Stronger Beams</Color>

Each laser-powered machine needs a minimum number of AP per tick to start. Above that, most machines run faster. The Deep Sea Drain pumps more Salt Water.

***

## <Color id="gold">The Rule</Color>

**Speed = the square root of (beam ÷ what the machine needs).**

Four times the required power gives twice the speed. At nine times the power, you get three times the speed. Only the Confined Spawner has an upper limit by default, but each speed increase takes more power than the last.

| Beam, as a multiple of what the machine needs | Speed |
|---|---|
| less than 1× | does not run |
| 1× | ×1 (normal) |
| 2× | ×1.41 |
| 4× | ×2 |
| 9× | ×3 |
| 16× | ×4 |
| 25× | ×5 |
| 100× | ×10 |

A machine on a 40 AP beam that needs 10 AP runs at ×2. The same machine on 90 AP runs at ×3.

Extra AP won't make up for low purity. The Advanced Bacterial Analyzer, Colony Replicator and Grafting Station all stop below their required purity. Extra purity doesn't increase speed.

***

## <Color id="gold">Which Machines</Color>

| Machine | Needs (default) | What a stronger beam speeds up |
|---|---|---|
| [Mixer](nautec:laser_chemistry/mixer.md) | 10 AP | more crafts per cycle, one per 10 AP up to 64; past 640 AP each cycle runs faster |
| [Mutator](nautec:aquatic_biology/mutator.md) | 10 AP | mutation attempts, so more tries per minute |
| [Incubator](nautec:aquatic_biology/incubator.md) | 20 AP | growth cycles, and the nutrient each cycle eats |
| [Bacterial Analyzer](nautec:aquatic_biology/bacterial_analyzer.md) | 5 AP | analysis |
| [Advanced Bacterial Analyzer](nautec:aquatic_biology/bacterial_analyzer.md) | 40 AP at purity 2.1 | analysis of all nine dishes |
| [Pressure Forge](nautec:deep_engineering/pressure_forge.md) | 40 AP | forging |
| [Colony Replicator](nautec:aquatic_biology/colony_replicator.md) | 80 AP at purity 2.0 | each copy |
| [Grafting Station](nautec:aquatic_biology/bacteria_grafting.md) | 100 AP at purity 2.8, 500 AP with an Advanced Grafting Anchor | each graft |
| [Bio Reactor](nautec:aquatic_biology/bio_reactor.md) | 5 AP, plus 15 per colony, times its upgrades | production |
| [Industrial Bio Reactor](nautec:aquatic_biology/industrial_bio_reactor.md) | 100 AP, plus 50 per colony, times its upgrades | production |
| [Augmentation Station](nautec:laser_augmentation/augmentation_station.md) | 25 AP into each extension in use | installing an augment, at the pace of the weakest extension |
| [Submarine Dock](nautec:submarine/submarine_dock.md) | 20 AP | how fast it charges a docked submarine |
| [Confined Spawner](nautec:laser_chemistry/confined_spawner.md) | 50 AP; less runs it in bursts | spawn cycles, up to ×10 |
| [Deep Sea Drain](nautec:laser_chemistry/drain.md) | more than 20 AP | Salt Water pumped each second, in direct proportion to the beam |
| [Osmosis Filter](nautec:laser_chemistry/osmosis_filter.md) | none | water output doubles every 40 AP |

**Stacking.** On a Bio Reactor, use the power requirement after counting its colonies and upgrades. If Speed Upgrades give ×1.5 and you supply four times the required power, the reactor runs at ×3. The colonies still consume nutrients at the same rate. An Advanced Grafting Anchor raises the station's requirement to 500 AP and speeds up each graft. Extra AP above 500 increases that speed again.

**No speed-up.** The [Laser Purification Smelter](nautec:deep_engineering/laser_purification_smelter.md) runs at the speed of its conduit upgrade, however strong the beam. A purer beam lowers the AP it needs instead.

**Already scaling.** The [Resonance Chamber](nautec:deep_engineering/resonance_chamber.md) charges in direct proportion to incoming power. A [Crystal Cradle](nautec:deep_engineering/crystal_cultivation.md) grows according to the total power it's received, so doubling the beam doubles its growth rate.

***

## <Color id="gold">Seeing It</Color>

Jade shows each machine's speed, incoming power and required AP. For example, "Speed x2.00 on a 40 AP beam (needs 10)". Red means the beam is too weak. A <ItemLink id="prism_monocle"/> shows the incoming power and purity at any laser block.

To get a stronger beam, merge several sources with a [Laser Junction](nautec:laser_chemistry/laser_manipulation.md), or power the machine with a stronger source such as an [Energy Converter](nautec:laser_chemistry/energy_converter.md).

***

## <Color id="gold">For Pack Makers</Color>

`beamOverclock` in `config/nautec-common.toml` turns the speed-up off, so every machine runs at normal speed above its minimum. `beamOverclockMaxSpeed` caps the speed multiplier; 0 means no cap. `confinedSpawnerMaxSpeed` is a separate cap for the Confined Spawner, 10 by default. The Deep Sea Drain's pumping has its own settings, described on its page.
