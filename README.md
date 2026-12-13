# Markdown Checklist Dimmer

An IntelliJ Platform plugin that dims checked-off items in Markdown checklists, so the
open items stand out.

```markdown
- [x] This item is dimmed
- [ ] This item keeps its normal color
- [x] Parent item is dimmed
  - [ ] but an open nested item is not
```

## Settings

**Settings | Tools | Markdown Checklist**

- **Reduce opacity**: blends the editor text color into the background (default 40%).
- **Use color**: shows checked items in a fixed color.
- **Strike through**: optionally strikes checked items through.

## Installation

Download `markdown-checklist-<version>.zip` from the
[latest release](https://github.com/floriandejonckheere/intellij-markdown-checklist/releases/latest)
and install it with **Settings | Plugins | ⚙ | Install Plugin from Disk…**, then restart the IDE.

Requires an IntelliJ-based IDE (IntelliJ IDEA, Rider, RubyMine, …) 2026.3 or later with the bundled
Markdown plugin.

## Development

Building needs JDK 21 or later. The IDE's bundled runtime works:

```sh
export JAVA_HOME=~/Applications/Rider.app/Contents/jbr/Contents/Home
./gradlew buildPlugin    # writes build/distributions/markdown-checklist-<version>.zip
./gradlew runIde         # starts a sandbox IDE with the plugin loaded
```

By default the build downloads IntelliJ IDEA (`platformVersion` in `gradle.properties`). To build
against an IDE you already have installed, point `platformLocalPath` at it in
`~/.gradle/gradle.properties`:

```properties
platformLocalPath=/Users/you/Applications/Rider.app
```

## Releasing

Every push and pull request is built by the [Build workflow](.github/workflows/build.yml), which
uploads the plugin zip as a workflow artifact. To publish a release, push a version tag; the
workflow builds the plugin with that version and attaches the zip to a GitHub release:

```sh
git tag v1.0.1
git push origin v1.0.1
```
