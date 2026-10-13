# Acacus Code for JetBrains

AI coding agent plugin for JetBrains IDEs (PyCharm first), powered by your Acacus plan. Plugin id `ly.acacus.code`, vendor Acacus.

This is the JetBrains build of Acacus Code, forked from the Kilo Code JetBrains plugin (MIT). It bundles the same Acacus agent program as the VS Code extension (built from `packages/opencode`, with the Acacus gateway and sign-in from `packages/kilo-gateway`), so the sign-in, model list and plan billing logic exist once and are shared.

## Build

Needs JDK 21 and bun. The Acacus agent program must be built for each platform first (see the VS Code build notes), into a folder holding `cli-<os>-<arch>/bin/kilo`:

```bash
export JAVA_HOME=/path/to/jdk-21
nice ./gradlew --no-daemon --max-workers=2 buildPlugin -Pacacus.cli.dist=/path/to/@kilocode
# result: build/distributions/kilo.jetbrains-<version>.zip (renamed to acacus-code-<version>.zip when shipped; the module jar names depend on the Gradle root project name, keep it)
```

`kilo.jetbrains.version` in `gradle.properties` is the plugin version. Keep `package.json` `version` equal to it: the bundled program is unpacked into a folder named after that version, so a new plugin version always unpacks a fresh copy.

`./gradlew verifyPlugin` checks the plugin against IntelliJ IDEA and PyCharm 2026.1.

Supported IDEs: builds 261 (2026.1) and newer, no upper limit.
