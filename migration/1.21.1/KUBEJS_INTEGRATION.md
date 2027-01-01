# KubeJS Integration Status

KubeJS is optional. HBM has no compile-time dependency on it and runs without it.

## What works

Checked on a dedicated server with KubeJS 2101.7.2-build.382:

- KubeJS loads alongside HBM.
- Scripts can add recipes to both HBM recipe types, and the recipes are present
  in the recipe manager afterwards:

  ```js
  ServerEvents.recipes(event => {
    event.recipes.hbm.shredding('3x minecraft:gravel', 'minecraft:cobblestone')
    event.recipes.hbm.pressing('minecraft:iron_bars', '#c:ingots/iron')
  })
  ```

- Standard `event.remove({ type: 'hbm:shredding', output: '...' })` filters run
  on HBM recipes.

The schemas are plain JSON in `src/main/resources/data/hbm/kubejs/recipe_schema/`.
KubeJS 2101 reads them from the data pack, so no Java plugin is needed. A new
HBM recipe type needs one more JSON file there.

Pressing recipes do not include the stamp: any item in `#hbm:press_stamps`
works, and it is checked by the machine, not by the recipe.

The electric furnace uses vanilla smelting recipes, which KubeJS already covers.

## Testing it

```
./gradlew runServer -Pwith_kubejs
./gradlew runClient -Pwith_kubejs -Pquickplay_world=<save name>
```

Scripts go in `runs/server/kubejs/server_scripts/` or the client equivalent.

## Not done

- Only these two machines have data-driven recipes, so only they are scriptable.
- No HBM-specific KubeJS events (radiation, reactor meltdown).
