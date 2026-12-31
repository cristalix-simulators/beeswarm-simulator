# Feature: bee abilities

Ideas for bee abilities that can be built on the current ability system, each one drawn with an
effect wada already ships. Nothing here is implemented except `bomb`, `buff`, `beam-storm`, `mark`,
`token-link`, `glob`, `gumdrop-barrage`, `red-pulse`, `blue-pulse`, `lightning-strike`,
`electric-field` and `tornado`; the rest is a backlog.

## How an ability works today

- A bee definition lists abilities by name (`BeeAbilityProperties`: `name`, `probability`,
  `spawnCooldown`); the abilities themselves live in `simulator.beeswarm.bee.abilities`
  (`configs/beeswarm/abilities/*.yml`, lists merge across files).
- `BeeAbilityService` rolls each ability once per cooldown while the bee is in one of the
  ability's spawn types. Providers exist for `GATHERING` and `IDLING`; **`ATTACKING` has no
  provider, so attacking abilities never spawn** until one is added.
- The rolled ability lies as a token at the bee's feet, visible to the owner only. Walking into it
  calls `BeeAbilityHandler.onCollect(player, bee, ability)`.

Adding an ability is the same five steps as the bomb:

1. `XxxAbility extends BeeAbility` (plugin, `bee/ability/xxx/`) with its fields and a `TYPE`.
2. `XxxAbilityDefinition extends BeeAbilityDefinition`: validated fields, `getSpawnTypes()`,
   `build()` via `copyTo()`. Use `@Getter @Setter`, never `@Data`: definitions are equal by name.
3. `XxxAbilityHandler implements BeeAbilityHandler<XxxAbility>`.
4. Register `NamedType(XxxAbilityDefinition.class, XxxAbility.TYPE)` in `BeeSwarmPlugin` and the
   handler in `BeeSwarmModule` (`beeAbilityService.registerHandler(...)`).
5. Example config under `configs/beeswarm/abilities/`.

## Particles

Wada `4.20.0` (pulled in by simulator-core) renders particles client side through
`Wada.get().getParticleManager()`:

- `WadaParticle` presets, tuned with `.with()` (`color`, `size`, `speed`, `duration`) and spawned
  with `spawn(effect, location, count, SpawnZone, viewers)`. `SpawnZone`: `point`, `cube`,
  `sphere`, `circle`, `line(to)`.
- `ParticleShape` shapes, `.create()` → `ShapeEffect` with `radius`, `height`, `color`, `size`,
  `speed`, `density`, `durationTicks`, played with `play(effect, location | entity, viewers)`.
  Lasting shapes are stopped through the returned `ParticleHandle`.

Show ability effects to the owner only (`viewers = player`), like the token itself. The client
gets an effect by ordinal, so the players' wada mod must know the effect.

## Shared building blocks

Several abilities need the same missing pieces; build each once:

| Piece | Needed by | Notes |
|---|---|---|
| Pattern collect helper | bomb, all bomb variants, scythe, tornado | Extract the bomb's "offsets → alive field flowers → `collectFlower`" loop so variants reuse it. |
| Timed buff | haste, focus, melody, inspire, … | **Done:** `BuffService` (`buff/`), buffs stored on `BeeSwarmPlayer` with its own `StatProvider`, expiry by `System.currentTimeMillis()` checked every 5 ticks, runtime only. Stats are recalculated on apply and on expiry. |
| Delayed / repeated task | tornado, rain cloud, sprinkle | **Done** for beam storm: `Bukkit.getScheduler()` on the main thread, cancelled in `BeeAbilityHandler.stop(player)`, which `BeeAbilityService.removePlayer` calls on quit. |
| Field lookup | rain cloud, guardian | `FieldService.getFieldAt(location)` already exists. |
| `ATTACKING` state provider | spike, impale, ice | Needs the combat side of the swarm first. |

## Ready now (only the bomb's pieces needed)

### Bomb (`bomb`) — implemented

Collects the `collectPattern` around the player at the `flowerColors` share per color.

- Effect: `ParticleShape.SHOCKWAVE.create().radius(r)` + `WadaParticle.POLLEN` in
  `SpawnZone.circle(r)`. Particles are not wired into `BombAbilityHandler` yet.
- Variants are pure config, no code: *Red bomb* (`RED: 1.0`), *Blue bomb* (`BLUE: 1.0`),
  *White bomb* (`WHITE: 1.0`), *Bomb+* (bigger pattern, every color). Tint the shockwave with
  `.color(...)` from the colors present.

### Scythe (`scythe`)

A long, narrow strip collected in the direction the player faces (a tool-style rotated pattern).

- Fields: `collectPattern`, `flowerColors`, `rotate: true`.
- Effect: `ParticleShape.SLASH` at the player, oriented by yaw (if it cannot be oriented, play it
  centered), plus `WadaParticle.LEAVES` along `SpawnZone.line(end of strip)`.
- Code: reuse `ToolService`'s yaw rotation — move `getQuarterTurns`/`rotate` next to
  `CollectPattern` so both use one copy.

### Honey gift (`honey-gift`)

Grants honey directly: `amount` or a share of the owner's current pollen converted on the spot.

- Fields: `amount` (BigNumber) or `pollenShare` (0..1).
- Effect: `WadaParticle.CARAMEL` burst on the player, `ParticleShape.REWARD` for large amounts.
- Code: `simulatorPlayer.addResource("honey", ...)`; reuse `PollenService`'s cursor message.

### Pollen gift (`pollen-gift`)

Fills part of the bag: `capacityShare` of the owner's `capacity`, clamped to free space.

- Effect: `ParticleShape.PICKUP` (sparkles fly into the player) tinted yellow.
- Code: `PollenService.getFreeSpace`, then `addResource("pollen", ...)`.

### Instant conversion (`convert`)

Converts `share` of the bag into honey at the owner's `conversion-multiplier`, wherever they are.

- Effect: `ParticleShape.SOUL_DRAIN` recolored amber (gathers into the player), or
  `WadaParticle.MAPLE` drip.
- Code: reuse `PollenConversionService`'s math instead of duplicating it.

### Treasure (`treasure`)

Rolls a reward from a weighted list (treats, royal jelly, sprout beans, eggs) through
`GameObjectService`.

- Fields: `rewards` (game object name + weight + amount).
- Effect: `ParticleShape.LOOT_BEAM` on the token spot; `JACKPOT` for rare rolls,
  `WadaParticle.GEMS` for common ones.
- Spawn type: `IDLING`, low probability.

### Bloom (`bloom`)

Instantly regrows every collected flower in the pattern (resets `nextRespawnTime` via
`FlowerService.respawnFlower`).

- Fields: `collectPattern`.
- Effect: `ParticleShape.GROVE` or `LOTUS` on the ground, `WadaParticle.BLOOM` above regrown
  flowers. On fields of one color, `CHERRY` / `PETALS` look closer to the flower.

### Pulse (`red-pulse`, `blue-pulse`) — implemented

Spawns while `GATHERING`. On collect, a pulse hops from the token to random swarm bees of its color
(`RedPulseAbility` → `BeeColor.RED`, `BluePulseAbility` → `BeeColor.BLUE`), each within `hopRange`
of where the pulse is and each at most once, up to `maxHops`. The route is planned on collect from
where the bees are then. One bee is hit every `hopInterval`; a hit collects `collectPattern` around
the flower under the bee at the `flowerColors` share × `1 + perLevelBonus × level` of the bee that
spawned the token. Nothing happens without a bee of the color in range of the token. One generic
`PulseAbilityHandler` is registered once per subclass. Example: `configs/beeswarm/abilities/pulse.yml`,
spawned by `crimson-bee` (red) and `cobalt-bee` (blue).

- Effect: no wada. The route goes to the owner as a `PulsePayload` (`bss:pulse`: color, start, slot
  ids, hop millis). The mod's `PulseRenderer` draws it in `RenderPass` with raw additive GL: a
  camera-facing glowing orb that arcs to where each bee is drawn this frame (read from
  `BeeSwarmService.getBeePosition`), a fading trail, and a ring flash on every hit.

## Timed buffs

### Buff (`buff`) — implemented

`stats` (stat name → bonus per stack), `duration` and `maxStacks` (default `1`). Every collect while
the buff lasts adds a stack, up to `maxStacks`, and restarts the duration. A buff is keyed by
ability name, so different buff abilities add up. Spawns while `GATHERING` or `IDLING`. Plays
`ParticleShape.BUFF` on the owner. Example: `configs/beeswarm/abilities/buff.yml`.

Most rows below are now pure `buff` config. Only haste (walk speed, not a stat) and the effects in
the table still need code. A lasting shape per buff would need the handle stored in `Buff`
and stopped on expiry.

| Ability | Buff | Effect |
|---|---|---|
| Haste (`haste`) | walk speed (Bukkit, not a stat) | `ParticleShape.GUST` anchored, `WadaParticle.SAND` trail via `trail(...)` |
| Focus (`focus`) | `critical-chance` + | `ParticleShape.HALO` while active, `CRIT` on gain |
| Inspire (`inspire`) | `critical-power` + | `ParticleShape.AURA_RINGS` |
| Melody (`melody`) | `pollen` + | `ParticleShape.MELODY` (notes spiral around the player) |
| Honey rush (`honey-rush`) | `instant-conversion` + | `ParticleShape.SPARKLER`, `WadaParticle.CARAMEL` |
| Baby love (`baby-love`) | `pollen` + `conversion-multiplier` + | `ParticleShape.HEART_BURST` on gain, `HEART` while active |
| Royal mark (`royal-mark`) | every gathering stat, rare | `ParticleShape.ASCEND` + `WadaParticle.ROYAL` |

## Needs delayed / repeated tasks

### Tornado (`tornado`) — implemented

Spawns while `GATHERING`. On collect, a tornado appears where the token lies (nothing happens off a
field) and for `duration` travels at `speed` blocks per second toward a random alive flower of that
field, then on to another one. Every `collectInterval` (the first time right away) it collects
`collectPattern` around itself, every alive field flower of any color for its harvest value capped at
`pollenAmount` × (1 + `pollenPerLevelPercent` / 100 × bee level), as lightning strike does. Every
tick, every token of the owner within `tokenRadius` of it is collected through
`BeeAbilityService.collectTokens`; a tornado token summons another tornado. Tornadoes are removed on
expiry, when the owner leaves or changes world. Spawned by `windy-bee`. Example:
`configs/beeswarm/abilities/tornado.yml`.

- Effect: a `TornadoEntity` (`SimpleFakeLivingEntity`, owner only, `entityTypeId`, default armor
  stand) drawn with the `tornadoModelDisplay` entity model, moved by `TornadoAbilityHandler` every
  tick, plus a small `WadaParticle.DANDELION` puff on each collect.

### Rain cloud (`rain-cloud`)

A cloud over the player's field for `duration`: every `interval`, regrows and collects a few random
flowers under it at `share`.

- Effect: `ParticleShape.RAIN_CLOUD` played at the field point, `WadaParticle.DRIP` on each
  collected flower.

### Sprinkler (`sprinkler`)

Like rain cloud, but stays where the token was and only regrows flowers (bloom over time).

- Effect: `ParticleShape.SPRING` (lasting fountain) + `WadaParticle.WATER`.

### Sparkle trail (`sparkle-trail`)

For `duration`, every flower the player's tool collects gives `bonus` extra pollen.

- Effect: `trail(WadaParticle.PIXIE, player, ...)` while active.
- Code: a hook in `ToolService.dig`; keep it as a per-player flag with an expiry tick.

## Needs the `ATTACKING` state

Attacking abilities wait for combat. Effects already exist:

| Ability | Idea | Effect |
|---|---|---|
| Spike (`spike`) | single heavy hit on the nearest mob | `ParticleShape.SLAM`, `WadaParticle.IMPACT` |
| Impale (`impale`) | line damage | `SpawnZone.line(target)` with `WadaParticle.CRIT`, `ParticleShape.SLASH` |
| Ice (`ice`) | slow mobs in radius | `ParticleShape.FROST_NOVA`, `WadaParticle.FROSTBITE` |
| Thunder (`thunder`) | chain hits | `ParticleShape.CHAIN`, `LIGHTNING_STRIKE` |
| Poison (`poison`) | damage over time | `ParticleShape.POISON`, `WadaParticle.TOXIC` |

The plugin already has empty packages for some of these (`bee/ability/spike`, `impale`, `ice`,
`water`, `tsunami`, `beamstorm`, `heartwave`, `goo`, `mark`, `tokenlink`, `boost`,
`triangulation`, `bearmorph`, `easterbunny`). Suggested effects for the non-combat ones:

| Package | Idea | Effect |
|---|---|---|
| `goo` | covers the pattern with goo: flowers in it give more pollen for a while | `WadaParticle.SLIME` / `CARAMEL` on the ground, `ParticleShape.FAIRY_RING` tinted amber |
| `glob` | **Implemented** (`glob`): spawns while `GATHERING`; on collect, `GooService.spawnBlob` covers a random blob up to `blobRadius` around the flower nearest to the token with goo for `gooDuration`. Nothing happens if the token lies off a field | `splashParticle` (default `WadaParticle.SLIME`) at the blob's center |
| `gumdropbarrage` | **Implemented** (`gumdrop-barrage`): spawns while `GATHERING`; on collect, `GooService.drop` drops free gumdrops around the owner with the same fields as a gumdrop item (`count`, `spreadRadius`, `blobRadius`, `gooDuration`, `fallHeight`, `fallTime`, `dropInterval`, `textures`, `size`, `splashParticle`). Nothing happens if the owner is off a field | Falling `CustomEffect` gumdrops, `splashParticle` where each one lands |
| `mark` | **Implemented** (`mark`, migrated from the legacy pollen mark): on collect, a mark `size` wide and 3 high is placed on a random flower of the field the token lies on (at the token if off a field) for `duration` + `perLevelDuration` × bee level. While the owner stands in it they get `stats`, one stack per overlapping mark of the same ability, up to `maxStacks`. Checked every 5 ticks; the buff is removed on leaving. Example: `configs/beeswarm/abilities/mark.yml` | No wada: each mark is a `MarkZoneModel` visual object (`MarkZoneData`, type `mark-zone`), owner only, removed by the server on expiry. The mod's `MarkZone` draws it raw, ported from the legacy client: a pulsing octagon outline (white, green while the player is inside) with the `markModelDisplay` model as a child |
| `boost` | short timed buff (see the table above) | `ParticleShape.BUFF` |
| `tokenlink` | **Implemented** (`token-link`, migrated from the legacy token link): spawns while `GATHERING` or `IDLING`; on collect, every other token of the owner is collected through `BeeAbilityService.collectTokens`, each applied by its own handler, except other token links. No fields of its own. Example: `configs/beeswarm/abilities/token-link.yml` | No wada: a white line, 3 px wide, from the token link to each collected token for 1.5 s, sent as a `LinesPayload` (`bss:lines`) to the owner only. The mod's `LineRenderer` draws lines raw in `RenderPass`, ported from the legacy client's `LineDrawer`, and any handler can reuse it |
| `triangulation` | bonus pollen if three marks are collected in a row | `ParticleShape.STAR` / `CONSTELLATION` |
| `heartwave` | heals / buffs, expanding wave | `ParticleShape.PULSE` colored pink + `HEARTS` |
| `water`, `tsunami` | big directional collect | `ParticleShape.WATER_SPLASH`; tsunami as a moving `WAVE` |
| `beamstorm` | **Implemented** (`beam-storm`): `beamCount` beams, one per `beamInterval`, each hits a random alive flower of the field the token was collected on (nothing happens if collected off a field) and collects `collectPattern` around it at the `flowerColors` share. Example: `configs/beeswarm/abilities/beam-storm.yml` | `ParticleShape.BEAM` per hit flower, `WadaParticle.SHINE` |
| `lightningstrike` | **Implemented** (`lightning-strike`): spawns while `GATHERING`; on collect, lightning strikes where the token lies (not where the owner stands) and collects `collectPattern` around it, every alive field flower of any color for its harvest value capped at `pollenAmount` × (1 + `pollenPerLevelPercent` / 100 × bee level), the same cap a tool's `gatherAmount` applies (`FlowerService.collectFlower(player, flower, gatherAmount)`). Example: `configs/beeswarm/abilities/lightning-strike.yml` | `ParticleShape.LIGHTNING_STRIKE` tinted light blue, `SHOCKWAVE` as wide as the pattern, `WadaParticle.ELECTRIC` in `SpawnZone.circle` |
| `electricfield` | **Implemented** (`electric-field`): spawns while `GATHERING` or `IDLING`; on collect, the owner gets an electric field of `radius` for `duration`, one per owner (collecting another one restarts it). Every 5 ticks every other token of the owner within `radius` is collected through `BeeAbilityService.collectTokens`, except other electric fields so a field cannot keep itself up. The owner also gets a `BuffService` buff of `stats` lasting `duration`, up to `maxStacks`. Example: `configs/beeswarm/abilities/electric-field.yml` | Light blue `SHOCKWAVE` on start, `WadaParticle.ELECTRIC` ring around the owner every 5 ticks, a mini `LIGHTNING_STRIKE` (4 blocks high) + sparks at each collected token |
| `bearmorph` | timed transformation buff | `ParticleShape.TELEPORT` on start and end, `POOF` |
| `easterbunny` | event: drops eggs/treats | `ParticleShape.CONFETTI_BLAST` + `WadaParticle.EGGS` |

## More ideas

New abilities beyond the classic set, sorted by the new piece each one needs. Every one keeps the
owner-only rule for tokens and effects unless it says otherwise.

### More building blocks

| Piece | Needed by | Notes |
|---|---|---|
| Spawn token from code | chain bomb, token rain, constellation, echo | `BeeAbilityService.spawn` is private and tied to a rolling bee. Expose `spawnToken(owner, bee, ability, location)` so a handler can place tokens. |
| Ability zone | fountain, honey puddle, goo | A timed `ZoneIntersectionListener` like `AbilityTokenZoneListener`, but staying after enter and ticking while the owner is inside. |
| Gather hooks | overflow, lucky streak, golden touch, flower trail | Per-player modifiers read by `PollenService.addPollen` / `ToolService.dig`: a list of short-lived effects with an expiry tick, runtime only. |
| Flower override | golden touch, recolor | `Flower.color` is final. Keep overrides in a side map (block key → override, expiry) that `collectFlower` consults, so the field stays unchanged. |
| Swarm hooks | frenzy, ghost bee | `FieldGathering` timings are constants (`MIN/MAX_GATHER_TICKS`, `GATHER_RADIUS`); a per-swarm multiplier makes them adjustable. |

### Needs nothing new

#### Bee training (`bee-training`)

Gives `xp` to the bee that spawned the token: the handler already receives it.

- Effect: `WadaParticle.XP` spiral on the player, `ParticleShape.LEVEL_UP` when the bee levels up.
- Code: the same path as `TreatService.feedBee`, so levels and the hive slot update.

#### Snack (`snack`)

The bee eats a treat from the owner's inventory for free, or a fixed treat from config.

- Fields: `treat` (name), `amount`.
- Effect: `WadaParticle.SWEETS` burst, `HEARTS` over the player.

#### Time warp (`time-warp`)

Resets every ability cooldown of the owner's swarm, so the next rolls come right away.

- Code: `swarm.getAbilityState(slotId).setReadyTick(name, now)` for every bee and ability. Skip
  the ability itself to avoid loops.
- Effect: `ParticleShape.CLOCK` on the ground, `PORTAL` on activation.

#### Rainbow (`rainbow`)

A bomb whose share grows with the number of distinct flower colors collected in the pattern
(`1 color → base`, `2 → base × k`, `3 → base × k²`). Fields of mixed colors are worth more.

- Fields: `collectPattern`, `baseShare`, `colorBonus`.
- Effect: `WadaParticle.RAINBURST`, then `RAINBOW` in `SpawnZone.circle(r)`.
- Code: collect the alive flowers first, count colors, then collect at the final share.

#### Synergy (`synergy`)

A bomb whose share grows with the number of swarm bees whose `BeeColor` matches the flower
color. A blue-heavy hive gets more from blue flowers.

- Fields: `collectPattern`, `sharePerBee`, `colorMapping` (`BeeColor` → `FlowerColor`).
- Effect: `ParticleShape.SATELLITES` (one sphere per matching bee, capped) + `SHOCKWAVE`.

#### Sprout seed (`sprout-seed`)

Small chance to plant a sprout on the player's field.

- Fields: `chance`, `sprout` (definition name).
- Code: `FieldService.getFieldAt` + `SproutService.generate(definition, field)`.
- Effect: `ParticleShape.GROVE` at the token, `WadaParticle.NATURE`.

#### Share (`share`)

Collects a small pattern for the owner and gives `share` of the same pollen to every player within
`radius`: the only ability that helps others.

- Effect: `ParticleShape.HEART_BURST` visible to everyone in range, `PULSE` tinted pink.
- Note: the receivers' free space and stats apply, not the owner's.

#### Wind gust (`gust`)

Collects a strip in front of the player (rotated like the tool) and pushes them along it.

- Effect: `ParticleShape.GUST` + `WadaParticle.DANDELION` along `SpawnZone.line(end)`.
- Code: `player.setVelocity(direction × power)` on the main thread.

### Needs spawn token from code

#### Chain bomb (`chain-bomb`)

A bomb that, with `chainChance`, drops another chain bomb `distance` blocks away; the chance
falls by `decay` per link.

- Effect: `ParticleShape.DETONATE` on each link, `SpawnZone.line(next token)` with
  `WadaParticle.SPARKS` to show where the next one fell.

#### Token rain (`token-rain`)

Drops `count` random tokens of the owner's swarm abilities around them.

- Effect: `ParticleShape.STAR_FALL` on activation, `SHOOTING_STAR` per dropped token.
- Rule: excludes itself, so it never chains.

#### Constellation (`constellation`)

Places `points` marker tokens across the field. Collecting all within `duration` gives a big
reward (pollen, honey or a treasure roll). Uncollected markers fade.

- Effect: `ParticleShape.STAR` under each marker, `CONSTELLATION` when the set is done,
  `WadaParticle.STARDUST` when it fails.

#### Echo (`echo`)

Repeats the last ability the owner collected (not echo itself) at the token's spot.

- Code: remember the last collected ability per player in `BeeAbilityService`.
- Effect: `ParticleShape.PORTAL` then the echoed ability's own effect, tinted `ENDER` violet.

### Needs ability zones

#### Pollen fountain (`fountain`)

A fountain stays where the token was for `duration`. Standing inside gives `amount` pollen every
`interval`.

- Effect: `ParticleShape.GEYSER` (lasting) + `WadaParticle.POLLEN` around it.

#### Honey puddle (`honey-puddle`)

A puddle that, while the owner stands in it, gives `instant-conversion` + for the time inside.

- Effect: `ParticleShape.FAIRY_RING` tinted amber, `WadaParticle.CARAMEL` dripping.

#### Safe circle (`sanctuary`)

During the vicious bee event, standing inside makes the owner ignored by attackers.

- Effect: `ParticleShape.SHIELD` (lasting), `HOLY` on enter.
- Depends on the event side (`ViciousBeeMetadata`) exposing a "can target" check.

### Needs gather hooks

#### Overflow (`overflow`)

For `duration`, pollen that does not fit the bag is converted into honey at `share` instead of
being lost (`PollenService.addPollen` currently drops it).

- Effect: `ParticleShape.SPRING` anchored to the player, recolored amber, plus
  `WadaParticle.MAPLE` drips.

#### Lucky streak (`lucky-streak`)

The next `swings` tool swings are critical hits.

- Effect: `WadaParticle.LUCKY` (dice) on each guaranteed crit, `STUN`-style stars over the head
  while charges remain.

#### Flower trail (`flower-trail`)

For `duration`, every alive flower the player walks over is collected, no swing needed.

- Effect: `trail(WadaParticle.PETALS, player, ...)`.
- Code: check the block under the player every few ticks; reuse the pattern collect helper with a
  single-cell pattern.

#### Combo (`combo`)

Each token collected within `window` of the last one adds a stack. At `stacks` the combo pops: a
big bomb plus a short `pollen` buff.

- Effect: `ParticleShape.CHARGE` growing with each stack, `FLARE` on the pop.

### Needs flower override

#### Golden touch (`golden-touch`)

Marks `count` random alive flowers of the player's field as golden for `duration`. A golden
flower gives `multiplier` × pollen to whoever collects it first (the owner's tool, bees or bombs).

- Effect: `WadaParticle.GOLDDUST` repeating over each golden flower (`repeat(...)`), `LOOT` on
  collect.

#### Recolor (`recolor`)

Turns the flowers in the pattern into `color` for `duration`, so color-based bombs and synergy
bees get more from them.

- Effect: `ParticleShape.ROSE` on the ground, `WadaParticle.BLOOM` tinted to the new color.
- Note: the block itself does not change; the override only affects gathering math. Changing the
  block too needs a per-player block view.

### Needs swarm hooks

#### Frenzy (`frenzy`)

For `duration`, the owner's bees gather faster and wander in a wider radius.

- Effect: `ParticleShape.SWARM` anchored to the player.

#### Ghost bee (`ghost-bee`)

A ghost copy of the spawning bee joins the swarm for `duration`: it gathers like the original but
cannot spawn abilities.

- Effect: `ParticleShape.SPIRIT` on arrival, `WadaParticle.GHOST` following it, `POOF` when it
  leaves.
- Code: a runtime-only swarm entry without a hive slot. `BeeSwarm` assumes every bee has a slot,
  so this is the biggest change in this list.

## Open questions

- **Client payload:** `Bee.abilities` goes to the mod in `OpenHiveSlotMenuPayload`, and Gson
  cannot build the abstract `BeeAbility`. Either keep abilities out of what is sent or give them a
  type registry on the mod side before any bee gets an ability in config.
- **Token models:** the resource pack has no token model yet; the bomb example uses
  `bedrock/pets/pet.model` as a stand-in.
- **Effect radius:** check in game that `ShapeEffect.radius(...)` is honored by `SHOCKWAVE`,
  `RING_WAVE` and `GROVE`; size the effect from the pattern's largest offset.
