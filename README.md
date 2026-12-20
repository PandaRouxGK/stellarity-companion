# Stellarity Companion

Optional EMI companion for the Stellarity Fabric port (Minecraft 26.4.1).
It never modifies Stellarity or EMI: it uses only their public APIs.

- Maps Stellarity items and block items into the EMI item index.
- Shows the Stellarity custom recipes (`altar_of_the_accursed`, `consecration`,
  `cauldron_crafting`, 148 recipes) in EMI categories.
- Vanilla recipes of Stellarity items are shown by EMI itself.

If Stellarity or EMI is missing, the companion logs it and does nothing.

## Build

Needs the Stellarity port jar at `../../jars-26.4/stellarity-0.12.0-port.1+mc26.4.1.jar`
(path set by `stellarity_jar` in `gradle.properties`).

```
export JAVA_HOME=$PWD/../../tools/jdk-25
export PATH=$JAVA_HOME/bin:$PATH
./gradlew jar
```

Jar: `build/libs/stellarity_companion-0.1.0+mc26.4.1.jar`.
