# Ability FX (special monsters)

All strips are horizontal, same format as the monsters (`fx.json`), so the same loader works:

```java
EnemySprite fx = new EnemySprite("assets/enemies/fx");   // reads fx/fx.json
// start time of an effect = the moment it is triggered
fx.draw(g, "ifrit_revive", now - reviveStart, (int) x, (int) y, false);
if (fx.isFinished("ifrit_revive", now - reviveStart)) { /* stop drawing */ }
```

The pivot is the monster's feet (`x, y` = the same point you pass to the monster's `draw`).
`monk_pulse` is the one exception: its pivot is the ring's centre, so also draw it at the monk's feet.

| Name | Frames | Size | fps | Loop | When | Draw order |
|---|---|---|---|---|---|---|
| `ifrit_revive` | 16 | 128x144 | 16 | no | Ifrit hits 0 HP for the first time → set HP to 30% | over Ifrit |
| `golem_armor_break` | 14 | 128x120 | 16 | no | a fire hit disables the armour (3 s) | over Golem |
| `golem_armor_regrow` | 12 | 128x120 | 16 | no | the 3 s are over, armour returns | over Golem |
| `monk_pulse` | 14 | 192x192 | 16 | no | every 4 s (radius 80 px ≈ 1 cell + body) | **under** the monsters |
| `heal_sparkle` | 12 | 48x68 | 14 | no | on every unit the pulse heals, start ~250 ms after the pulse | over each unit |
| `orc_enrage` | 10 | 128x120 | 16 | no | once, when the Orc drops below 50% HP | over Orc |
| `orc_rage_aura` | 8 | 120x120 | 12 | yes | while enraged | **under** (before) the Orc |

Shieldbearer shield sprites are in `wind/skeleton_shieldbearer/` (`shield`, `shield_hit`, `shield_drop`).

Tip: keep a small list of "active fx" objects `{name, x, y, startMs}`; draw them every frame and remove the ones where
`isFinished` is true. Effects that follow a moving monster should read `x, y` from the monster each frame.
