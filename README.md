# Acacus Code for JetBrains

AI coding agent plugin for JetBrains IDEs (PyCharm first), powered by your Acacus plan. Plugin id `ly.acacus.code`, vendor Acacus.

This repository is the source of the plugin itself (Kotlin). It is a fork of the JetBrains plugin of [Kilo Code](https://github.com/Kilo-Org/kilocode) 7.8.3, which was the `packages/kilo-jetbrains` folder there. The first commit is that folder unchanged; the next commits are our changes. Acacus Code is not affiliated with Kilo Code.

## What is not in this repository

The build also uses two folders that sit next to the plugin in the Kilo Code repository layout:

- `../opencode`: the command-line agent program the plugin starts, and the API description its Kotlin client is generated from.
- `../ui/src/assets/icons/provider`: the model provider icons.

The published plugin bundles an agent program built from our fork of Kilo Code, with the Acacus gateway and sign-in. To build, place this repository at `packages/kilo-jetbrains` in that layout.

## Build

Needs JDK 21 and bun. The Acacus agent program must be built for each platform first, into a folder holding `cli-<os>-<arch>/bin/kilo`:

```bash
export JAVA_HOME=/path/to/jdk-21
nice ./gradlew --no-daemon --max-workers=2 buildPlugin -Pacacus.cli.dist=/path/to/@kilocode
# result: build/distributions/kilo.jetbrains-<version>.zip (renamed to acacus-code-<version>.zip when shipped; the module jar names depend on the Gradle root project name, keep it)
```

`kilo.jetbrains.version` in `gradle.properties` is the plugin version. Keep `package.json` `version` equal to it: the bundled program is unpacked into a folder named after that version, so a new plugin version always unpacks a fresh copy.

`./gradlew verifyPlugin` checks the plugin against IntelliJ IDEA and PyCharm 2026.1.

Supported IDEs: builds 261 (2026.1) and newer, no upper limit.

## License

MIT. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
