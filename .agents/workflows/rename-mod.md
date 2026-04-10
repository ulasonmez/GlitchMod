---
description: Renames the BaseForgeMod template to a new mod project. Takes a PascalCase project name and rewrites gradle.properties, package paths, Java sources, resource folders, and JSON files.
---

parameters:
name: project_name
type: string
required: true
description: PascalCase name of the new mod (e.g. "GiantItems"). Will be used to derive mod_id (lowercase), mod_name (spaced), and package (co.blumeplugins.<id>).
---
Rename BaseForgeMod Template
You are going to rename the `BaseForgeMod` template project to a new mod called {{project_name}}.
Derived values
From the input `{{project_name}}`, derive:
`NEW_CLASS` = `{{project_name}}` (e.g. `GiantItems`)
`NEW_ID`    = lowercase of `NEW_CLASS` (e.g. `giantitems`)
`NEW_NAME`  = `NEW_CLASS` with a space inserted before each uppercase letter, trimmed (e.g. `Giant Items`)
`NEW_PKG`   = `co.blumeplugins.<NEW_ID>`
The old values are fixed:
`OLD_CLASS` = `BaseForgeMod`
`OLD_ID`    = `baseforgemod`
`OLD_NAME`  = `Base Forge Mod`
`OLD_PKG`   = `co.blumeplugins.baseforgemod`
Preconditions
Working directory must be the project root — verify `gradle.properties` exists. If not, stop and report the error.
The directory `src/main/java/co/blumeplugins/baseforgemod` must exist. If not, stop and report.
Steps
Run the following steps in order. After each step, briefly report what changed.
1. Patch `gradle.properties`
Replace these lines:
`mod_id=baseforgemod` → `mod_id=<NEW_ID>`
`mod_name=Base Forge Mod` → `mod_name=<NEW_NAME>`
`mod_group_id=co.blumeplugins.baseforgemod` → `mod_group_id=<NEW_PKG>`
`mod_description=...` → `mod_description=<NEW_NAME> mod by blumeplugins.`
2. Move the Java source tree
```
mv src/main/java/co/blumeplugins/baseforgemod \
   src/main/java/co/blumeplugins/<NEW_ID>
```
3. Rename the main class file
```
mv src/main/java/co/blumeplugins/<NEW_ID>/BaseForgeMod.java \
   src/main/java/co/blumeplugins/<NEW_ID>/<NEW_CLASS>.java
```
(Skip if it doesn't exist.)
4. Patch every `.java` file under the new source dir
For each `*.java` file under `src/main/java/co/blumeplugins/<NEW_ID>`:
Replace `co.blumeplugins.baseforgemod` → `<NEW_PKG>`
Replace whole-word `BaseForgeMod` → `<NEW_CLASS>`
Replace string literal `"baseforgemod"` → `"<NEW_ID>"`
5. Rename resource folders
For each of these parent dirs:
`src/main/resources/assets`
`src/main/resources/data`
`src/generated/resources/assets`
`src/generated/resources/data`
If `<parent>/baseforgemod` exists, rename it to `<parent>/<NEW_ID>`.
6. Patch JSON resource files
Under `src/main/resources` and `src/generated/resources`, for every `*.json` file, replace `baseforgemod` → `<NEW_ID>`.
Final report
Print:
```
Done! Project is now '<NEW_NAME>' (id: <NEW_ID>)

Next steps:
  1. Reimport / sync the Gradle project in your IDE.
  2. Add textures at:
     src/main/resources/assets/<NEW_ID>/textures/item/<item>.png
     src/main/resources/assets/<NEW_ID>/textures/block/<block>.png
  3. Run datagen when ready:  ./gradlew runData
```
Notes
Use `sed -i` for in-place edits on Linux. On macOS use `sed -i ''`.
Use `\b` word boundaries when replacing `BaseForgeMod` to avoid partial matches.
Stop immediately and report if any step fails — do not continue with a half-renamed project.