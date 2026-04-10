# Forge Mod Development Rules (1.20.1)

This project is a Minecraft Forge mod for version 1.20.1. The current mod is **TutorialMod** by **Kaupenjoe**.
All conventions below apply to this project and any new mod derived from it.

---

## Renaming the Mod

When creating a new mod (e.g. "SuperItems"), find-and-replace these values **everywhere** they appear:

| What | Old value | New value |
|---|---|---|
| Mod ID (lowercase, no spaces) | `tutorialmod` | e.g. `superitems` |
| Mod name (display) | `Tutorial Mod` | e.g. `Super Items` |
| Main class name | `TutorialMod` | e.g. `SuperItems` |
| Java package (group) | `net.kaupenjoe.tutorialmod` | e.g. `com.blumeplugins.superitems` |
| Author | `Kaupenjoe` | e.g. `Blumeplugins` |
| Description | `This is a Tutorialmod made by Kaupenjoe :)` | your description |

### Files to update when renaming

1. **`gradle.properties`** — update all of these:
   ```properties
   mod_id=superitems
   mod_name=Super Items
   mod_group_id=com.blumeplugins.superitems
   mod_authors=Blumeplugins
   mod_description=Super Items mod by Blumeplugins
   ```

2. **`src/main/java/...` package directory** — rename the entire directory tree:
   - `src/main/java/net/kaupenjoe/tutorialmod/` → `src/main/java/com/blumeplugins/superitems/`
   - Update the `package` declaration at the top of every Java file.
   - Update all `import net.kaupenjoe.tutorialmod.*` statements to the new package.

3. **Main mod class** (e.g. `SuperItems.java`):
   ```java
   @Mod(SuperItems.MOD_ID)
   public class SuperItems {
       public static final String MOD_ID = "superitems";
       ...
   }
   ```

4. **`src/main/resources/META-INF/mods.toml`** — uses `${mod_id}`, `${mod_name}`, `${mod_authors}` from `gradle.properties` automatically via Gradle interpolation. No manual changes needed beyond `gradle.properties`.

5. **`src/main/resources/assets/tutorialmod/`** — rename folder to `assets/superitems/`.

6. **`src/main/resources/data/tutorialmod/`** — rename folder to `data/superitems/`.

7. **`src/generated/resources/assets/tutorialmod/`** — rename folder to match new mod ID.

8. **`src/generated/resources/data/tutorialmod/`** — rename folder to match new mod ID.

9. **All JSON files** — search for `"tutorialmod"` inside JSON files (blockstates, models, loot tables, recipes, tags) and replace with the new mod ID.

10. **`src/main/resources/assets/superitems/lang/en_us.json`** — update the creative tab key:
    ```json
    "creativetab.superitems_tab": "Super Items Tab"
    ```

---

## Adding Dependencies

### Step 1 — `gradle.properties`
Add version properties at the bottom:
```properties
## Dependency Properties
jei_version=15.2.0.27
terrablender_version=3.0.0.169
terrablender_version_range=[3.0.0.169,)
# Add more as needed, e.g.:
# curios_version=5.3.5
```

### Step 2 — `build.gradle` repositories block
Add the mod's Maven if it is not on the Forge Maven or Maven Central:
```groovy
repositories {
    maven {
        name = "Jared's maven"          // JEI
        url = "https://maven.blamejared.com/"
    }
    maven {
        name = "BlameJared maven"       // CraftTweaker, Botania, etc.
        url = "https://maven.blamejared.com"
    }
    maven {
        name = "Modrinth"
        url = "https://api.modrinth.com/maven"
    }
    // Add more Maven repos as required by the dependency's documentation
}
```

### Step 3 — `build.gradle` dependencies block
```groovy
dependencies {
    minecraft "net.minecraftforge:forge:${minecraft_version}-${forge_version}"

    // JEI — compile against API only, use full jar at runtime
    compileOnly(fg.deobf("mezz.jei:jei-${minecraft_version}-common-api:${jei_version}"))
    compileOnly(fg.deobf("mezz.jei:jei-${minecraft_version}-forge-api:${jei_version}"))
    runtimeOnly(fg.deobf("mezz.jei:jei-${minecraft_version}-forge:${jei_version}"))

    // TerraBlender — full implementation (needed at runtime too)
    implementation fg.deobf("com.github.glitchfiend:TerraBlender-forge:${minecraft_version}-${terrablender_version}")

    // Template for any other mod:
    // implementation fg.deobf("groupId:artifactId:version")
}
```

### Step 4 — `mods.toml` dependency declaration
For each mandatory dependency, add a block inside `src/main/resources/META-INF/mods.toml`:
```toml
[[dependencies.${mod_id}]]
    modId="terrablender"
    mandatory=true
    versionRange="${terrablender_version_range}"
    ordering="NONE"
    side="BOTH"
```
Optional dependencies use `mandatory=false` and require `ordering="BEFORE"` or `ordering="AFTER"`.

---

## Items

### Package structure
```
item/
├── ModItems.java          ← registry for all items
├── ModCreativeModTabs.java
├── ModArmorMaterials.java
├── ModFoods.java
├── ModToolTiers.java
└── custom/
    ├── MyCustomItem.java  ← one class per custom ability
    └── ...
```

### Registering a plain item in `ModItems.java`
```java
public static final RegistryObject<Item> MY_ITEM = ITEMS.register("my_item",
        () -> new Item(new Item.Properties()));
```

### Registering an item with a custom ability
1. Create `item/custom/MyCustomItem.java`:
```java
package net.kaupenjoe.tutorialmod.item.custom;

import net.minecraft.world.item.Item;

public class MyCustomItem extends Item {
    public MyCustomItem(Properties properties) {
        super(properties);
    }

    // Override methods here, e.g. use(), hurtEnemy(), etc.
}
```

2. Register it in `ModItems.java`:
```java
public static final RegistryObject<Item> MY_CUSTOM_ITEM = ITEMS.register("my_custom_item",
        () -> new MyCustomItem(new Item.Properties()));
```

### Lang entry (`en_us.json`)
```json
"item.tutorialmod.my_item": "My Item",
"item.tutorialmod.my_custom_item": "My Custom Item"
```

### Item model (`assets/tutorialmod/models/item/my_item.json`)
```json
{
  "parent": "item/generated",
  "textures": {
    "layer0": "tutorialmod:item/my_item"
  }
}
```
Place the texture at `assets/tutorialmod/textures/item/my_item.png`.

### Adding to the creative tab (`ModCreativeModTabs.java`)
```java
event.accept(ModItems.MY_ITEM);
```

---

## Blocks

### Package structure
```
block/
├── ModBlocks.java         ← registry for all blocks
└── custom/
    ├── MyCustomBlock.java
    └── ...
```

### Registering a plain block in `ModBlocks.java`
```java
public static final RegistryObject<Block> MY_BLOCK = registerBlock("my_block",
        () -> new Block(BlockBehaviour.Properties.of()
                .strength(3f)
                .requiresCorrectToolForDrops()));
```
All blocks should go through the `registerBlock` helper that also registers a BlockItem:
```java
private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
    RegistryObject<T> toReturn = BLOCKS.register(name, block);
    registerBlockItem(name, toReturn);
    return toReturn;
}

private static <T extends Block> void registerBlockItem(String name, RegistryObject<T> block) {
    ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
}
```

### Registering a block with custom behaviour
1. Create `block/custom/MyCustomBlock.java`:
```java
package net.kaupenjoe.tutorialmod.block.custom;

import net.minecraft.world.level.block.Block;

public class MyCustomBlock extends Block {
    public MyCustomBlock(Properties properties) {
        super(properties);
    }
    // Override methods here
}
```
2. Register in `ModBlocks.java`:
```java
public static final RegistryObject<Block> MY_CUSTOM_BLOCK = registerBlock("my_custom_block",
        () -> new MyCustomBlock(BlockBehaviour.Properties.of().strength(2f)));
```

### Lang entry (`en_us.json`)
```json
"block.tutorialmod.my_block": "My Block",
"block.tutorialmod.my_custom_block": "My Custom Block"
```

### Blockstate JSON (`assets/tutorialmod/blockstates/my_block.json`)
```json
{
  "variants": {
    "": { "model": "tutorialmod:block/my_block" }
  }
}
```

### Block model (`assets/tutorialmod/models/block/my_block.json`)
```json
{
  "parent": "block/cube_all",
  "textures": {
    "all": "tutorialmod:block/my_block"
  }
}
```

### Block item model (`assets/tutorialmod/models/item/my_block.json`)
```json
{
  "parent": "tutorialmod:block/my_block"
}
```

Place the texture at `assets/tutorialmod/textures/block/my_block.png`.

---

## Sounds

### Package structure
```
sound/
└── ModSounds.java
```

### Registering a sound in `ModSounds.java`
```java
public static final RegistryObject<SoundEvent> MY_SOUND = registerSoundEvent("my_sound");

private static RegistryObject<SoundEvent> registerSoundEvent(String name) {
    return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
            new ResourceLocation(TutorialMod.MOD_ID, name)));
}

public static void register(IEventBus eventBus) {
    SOUND_EVENTS.register(eventBus);
}
```

### `sounds.json` entry (`assets/tutorialmod/sounds.json`)
```json
"my_sound": {
  "subtitle": "sounds.tutorialmod.my_sound",
  "sounds": [
    { "name": "tutorialmod:my_sound", "volume": 1.0, "pitch": 1.0 }
  ]
}
```
Place the audio file at `assets/tutorialmod/sounds/my_sound.ogg`.

### Lang entry (`en_us.json`)
```json
"sounds.tutorialmod.my_sound": "My Sound Display Name"
```

---

## Entities

### Package structure
```
entity/
├── ModEntities.java
├── custom/
│   ├── MyEntity.java
│   └── ...
├── client/
│   ├── MyEntityRenderer.java
│   ├── MyEntityModel.java
│   └── ModModelLayers.java
└── ai/
    └── MyEntityGoal.java
```

### Registering an entity in `ModEntities.java`
```java
public static final RegistryObject<EntityType<MyEntity>> MY_ENTITY =
    ENTITY_TYPES.register("my_entity", () -> EntityType.Builder
            .<MyEntity>of(MyEntity::new, MobCategory.CREATURE)
            .sized(1.0f, 1.5f)
            .build("my_entity"));
```

### Entity class (`entity/custom/MyEntity.java`)
```java
package net.kaupenjoe.tutorialmod.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public class MyEntity extends PathfinderMob {
    public MyEntity(EntityType<? extends MyEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        // Add AI goals here
    }
}
```

### Register renderer in main class (`TutorialMod.java` ClientModEvents)
```java
EntityRenderers.register(ModEntities.MY_ENTITY.get(), MyEntityRenderer::new);
```

### Lang entry (`en_us.json`)
```json
"entity.tutorialmod.my_entity": "My Entity"
```

### Spawn egg item (in `ModItems.java`)
```java
public static final RegistryObject<Item> MY_ENTITY_SPAWN_EGG = ITEMS.register("my_entity_spawn_egg",
        () -> new ForgeSpawnEggItem(ModEntities.MY_ENTITY, 0xRRGGBB, 0xRRGGBB, new Item.Properties()));
```
```json
"item.tutorialmod.my_entity_spawn_egg": "My Entity Spawn Egg"
```

---

## Block Entities

### Package structure
```
block/entity/
├── ModBlockEntities.java
├── MyBlockEntity.java
└── renderer/
    └── MyBlockEntityRenderer.java
```

### Registering in `ModBlockEntities.java`
```java
public static final RegistryObject<BlockEntityType<MyBlockEntity>> MY_BLOCK_ENTITY =
    BLOCK_ENTITIES.register("my_block_entity", () ->
            BlockEntityType.Builder.of(MyBlockEntity::new, ModBlocks.MY_BLOCK.get()).build(null));
```

---

## Creative Tab

All new items and blocks should be added to `ModCreativeModTabs.java` inside the `addItems` or `displayItems` consumer:
```java
output.accept(ModItems.MY_ITEM.get());
output.accept(ModBlocks.MY_BLOCK.get().asItem());
```

---

## Data Generation

Run data generation with: `./gradlew runData`

Datagen classes live in `datagen/` and must be registered in `DataGenerators.java`.
Output goes to `src/generated/resources/` — commit generated files to source control.

Key datagen providers:
| Provider | Purpose |
|---|---|
| `ModRecipeProvider` | Shaped, shapeless, smelting, blasting recipes |
| `ModLootTableProvider` | Block and entity loot drops |
| `ModBlockStateProvider` | Blockstate JSON files |
| `ModItemModelProvider` | Item model JSON files |
| `ModBlockTagGenerator` | Block tags |
| `ModItemTagGenerator` | Item tags |

---

## Checklist for Adding Any New Content

- [ ] Java class created in the correct package (`custom/` for anything with custom logic)
- [ ] Registered in the appropriate `Mod*.java` registry class
- [ ] `register(eventBus)` call added in `TutorialMod` constructor (if new registry class)
- [ ] Lang entry added to `en_us.json`
- [ ] Texture PNG placed in the correct `textures/` subfolder
- [ ] Model JSON created (or datagen updated to generate it)
- [ ] Blockstate JSON created for blocks
- [ ] Loot table created/generated for blocks that should drop items
- [ ] Recipe added if the item/block is craftable
- [ ] Added to creative tab in `ModCreativeModTabs.java`
