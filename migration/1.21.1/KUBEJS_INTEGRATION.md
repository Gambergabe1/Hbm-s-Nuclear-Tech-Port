# KubeJS Integration Status

KubeJS is optional. HBM has no compile-time dependency on it and runs without it.

## What works

Checked on a dedicated server with KubeJS 2101.7.2-build.382:

- KubeJS loads alongside HBM.
- Scripts can add recipes to all twelve HBM recipe types, and the recipes are present
  in the recipe manager afterwards:

  ```js
  ServerEvents.recipes(event => {
    event.recipes.hbm.shredding('3x minecraft:gravel', 'minecraft:cobblestone')
    event.recipes.hbm.pressing('minecraft:iron_bars', '#c:ingots/iron')
    event.recipes.hbm.pressing('minecraft:chain', '#c:ingots/iron').stamp('#hbm:stamps/wire')
    event.recipes.hbm.assembling('minecraft:piston', ['4x minecraft:cobblestone', '#c:ingots/steel']).duration(200)
    event.recipes.hbm.alloying('minecraft:netherite_scrap', ['minecraft:gold_ingot', '#c:ingots/steel'])
    // item results, fluid results, item ingredients, fluid ingredients
    event.recipes.hbm.chemistry(['2x minecraft:diamond'], [], ['3x minecraft:dirt'], [Fluid.of('minecraft:water', 1000)]).duration(40)
    event.recipes.hbm.centrifuging(['minecraft:diamond', '2x minecraft:dirt'], 'minecraft:cobblestone')
    event.recipes.hbm.gas_centrifuging(['minecraft:diamond', 'minecraft:dirt'], Fluid.of('hbm:uf6', 100)).weights([1, 3])
    event.recipes.hbm.soldering('minecraft:comparator').components(['2x minecraft:redstone']).board(['minecraft:stone'])
      .fluid(Fluid.of('minecraft:water', 300)).duration(50).power(60)
    // refinery, cracking tower, fraction tower, boilers
    event.recipes.hbm.refining([Fluid.of('minecraft:lava', 60), Fluid.of('hbm:oil', 40)], Fluid.of('minecraft:water', 100)).byproduct('minecraft:diamond')
    event.recipes.hbm.cracking([Fluid.of('hbm:diesel', 50)], Fluid.of('minecraft:lava', 100))
    event.recipes.hbm.fractioning([Fluid.of('hbm:oil', 50)], Fluid.of('minecraft:water', 100))
    event.recipes.hbm.boiling(Fluid.of('hbm:steam', 100), Fluid.of('hbm:lubricant', 1), 200)
  })
  ```

- Standard `event.remove({ type: 'hbm:shredding', output: '...' })` filters run
  on HBM recipes.

The schemas are plain JSON in `src/main/resources/data/hbm/kubejs/recipe_schema/`.
KubeJS 2101 reads them from the data pack, so no Java plugin is needed. A new
HBM recipe type needs one more JSON file there.

- `pressing`: `.stamp(...)` is optional. Without it, any item in
  `#hbm:press_stamps` works.
- `assembling`: up to 12 ingredients with counts. `.duration(ticks)` defaults to
  100. Added recipes get their own template in the template folder.
- `alloying`: exactly two ingredients, used in the blast furnace.
- `chemistry`: up to 4 items and 2 fluids each way; pass `[]` for none. At least
  one result is needed. `.duration(ticks)` defaults to 100. Added recipes get a
  template like the ones for the assembler.
- `centrifuging`: one ingredient, 1 to 4 results, all of them every time.
- `gas_centrifuging`: one fluid, 1 to 4 results, of which one is picked each time.
  `.weights([...])` sets the odds (even by default); `.enriching(true)` makes the
  recipe need the enriching upgrade.
- `soldering`: `.components` (up to 3), `.board` (up to 2), `.solder` (1) and
  `.fluid` are all optional, but at least one item is needed. `.duration(ticks)`
  defaults to 200 and `.power(energy per tick)` to 100.

- `refining`: one fluid into 1 to 4 fluids, with an optional `.byproduct(item)`
  that appears once every 50 runs.
- `cracking`: one fluid into 1 or 2 fluids. The steam the tower uses is fixed.
- `fractioning`: one fluid into 1 or 2 fluids.
- `boiling`: result, fluid, temperature in °C. `.power(energy per tick)` is what
  the electric boiler uses and defaults to 400.

The fluid is the key of these four types: a second recipe for the same fluid
does not run, so remove the HBM one first.

What the flare stack burns is the data map `hbm:flare_fuels` (fluid to energy).
Which fluids fit a canister, gas tank or cell is set by the fluid tags
`#hbm:containers/canister`, `#hbm:containers/gas_canister` and
`#hbm:containers/cell`.

Blast furnace fuels are the NeoForge data map `hbm:blast_furnace_fuels` (item to
burn time in ticks), so a data pack can change them.

The electric furnace uses vanilla smelting recipes, which KubeJS already covers.

## Testing it

```
./gradlew runServer -Pwith_kubejs
./gradlew runClient -Pwith_kubejs -Pquickplay_world=<save name>
```

Scripts go in `runs/server/kubejs/server_scripts/` or the client equivalent.

## Not done

- Machines that are not ported yet have no recipe type, so there is nothing to script.
- No HBM-specific KubeJS events (radiation, reactor meltdown).
