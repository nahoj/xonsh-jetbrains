[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/31595?label=Marketplace)](https://plugins.jetbrains.com/plugin/31595)
[![JetBrains Marketplace Downloads](https://img.shields.io/jetbrains/plugin/d/31595)](https://plugins.jetbrains.com/plugin/31595)
[![GitHub Downloads (all assets, all releases)](https://img.shields.io/github/downloads/nahoj/xonsh-jetbrains/total)](https://github.com/nahoj/xonsh-jetbrains/releases)
[![GitHub commits since latest release](https://img.shields.io/github/commits-since/nahoj/xonsh-jetbrains/latest)](https://github.com/nahoj/xonsh-jetbrains/commits)

This plugin adds support for three Python-extending languages to JetBrains IDEs (IntelliJ, PyCharm, etc.):

- [Xonsh](https://xon.sh/) extends Python into a full-featured shell (`*.xsh`, `.xonshrc`)
- [xoxo](https://github.com/nahoj/xoxo) reworks Xonsh's language for more fluid interactive use (`*.xo`, `#!...xoxo` scripts)
- [Coconut](https://coconut-lang.org/) extends Python with functional programming features (`*.coco`, `*.coc`, `*.coconut`)

Support for each language is powered by its respective language server through [LSP4IJ](https://plugins.jetbrains.com/plugin/23257-lsp4ij).

You can install it from your IDE or the [Marketplace](https://plugins.jetbrains.com/plugin/31595), or build it from source (see below).

**Status:** It works. I intend to fix bugs and possibly make improvements over time. Issues and PRs are welcome!

## Features

- Syntax highlighting
- Code completion
- Inspections / diagnostics
- Documentation on hover
- Go To Declaration, Show/Find Usages, Rename

The exact feature set depends on each language server (see [Language specifics](#language-specifics)).

## Install
### Prerequisites

IntelliJ-based IDE (PyCharm, etc.) v2024.2+ with [LSP4IJ plugin](https://plugins.jetbrains.com/plugin/23257-lsp4ij) (installed automatically).

⚠️ xoxo has to be installed separately for the plugin to support it.

The plugin is known to work on Linux and macOS. I expect it to work on Windows if the language servers do as well. xoxo does not support Windows outside the WSL as of this writing.

### Language servers

Each server starts automatically when you open a matching file. You can set its command in Settings → Languages & Frameworks → Language Servers.

- **Xonsh**: `xonsh-lsp` from [xonsh-language-server](https://github.com/FoamScience/xonsh-language-server), taken from `PATH`, otherwise run via `uvx` or `pipx`. ℹ️ As of 05/2026, `xonsh-lsp` doesn't work if installed/run with `mise` (starts but doesn't start its backend).
- **xoxo**: `xoxo-lsp`, which comes with xoxo, taken from `PATH`.
- **Coconut**: `coconut --lsp` (Coconut 3.3+), taken from `PATH`, otherwise run via `uvx` or `pipx` (`coconut[lsp]`). A `coconut` in `PATH` must be installed with the `lsp` extra.

### ⚠️ Known issues

If your IDE registered any of the file extensions (`.xsh`, `.xo`, `.coco`, etc.) as Python (which PyCharm may suggest), the plugin will not work on them. Remove these extensions in Settings → Editor → File Types → Python, then restart the IDE.

Likewise, if you defined any of the file types yourself (Settings → Editor → File Types), delete them.

## Language specifics
### Xonsh

- A bundled TextMate grammar provides highlighting, which the server refines.
- Python backend for `xonsh-lsp` (in Language Server settings): [jedi](https://github.com/davidhalter/jedi) (default, built-in), [pyright](https://github.com/microsoft/pyright) and [pylsp](https://github.com/python-lsp/python-lsp-server) work well; `basedpyright`, `ty` and `lsp-proxy` work less well (as of 05/2026).
- Hover also shows useful info such as environment variable values.

### xoxo

- Highlighting comes from `xoxo-lsp`'s semantic tokens.
- Optional features, enabled in Language Server settings → xoxo Language Server: command argument completion with [carapace](https://carapace.sh/), and Jedi-based Python features.
- See [xoxo-lsp](https://github.com/nahoj/xoxo/blob/main/docs/xoxo-lsp.md) for all its features and options.

### Coconut

- Coconut keywords and built-ins are highlighted without the server (it sends no semantic tokens).
- See [the Coconut docs](https://coconut.readthedocs.io/en/master/DOCS.html#language-server) for the server's features and options.

## Development
### Build from source

Requires JDK 21 (will download on build if you don't have it installed).

```sh
./gradlew buildPlugin
```

The package is created in `./build/distributions/`

### Sandbox IDE

`./gradlew runIde` launches a sandbox IDE with the plugin loaded.

By default, it downloads PyCharm from Maven. To skip the download and use your locally installed IDE, create `local.properties` at the project root:

```properties
#localIdePath=/Applications/PyCharm Professional.app/Contents
#localIdePath=/home/<user>/.local/share/JetBrains/Toolbox/apps/intellij-idea
localIdePath=/snap/pycharm-community/current
```

### Release

The version comes from `version` in `build.gradle.kts`, **not** from the Git tag or the GitHub release title.

1. Add entries under `## Unreleased` in `CHANGELOG.md` as you go. Never rename this heading by hand: the release workflow does it.
2. Set `version = "X.Y.Z"` in `build.gradle.kts`, commit, and push to `main`.
3. The Build workflow creates a draft GitHub release named `X.Y.Z`, with the `Unreleased` section as its notes. Edit the notes if needed, then publish it without changing its title or tag.
4. The Release workflow attaches the `X.Y.Z` plugin zip to the release and opens a pull request that renames `Unreleased` to `X.Y.Z - <date>` and adds a new empty `Unreleased`. Merge it.
5. Upload the zip to the [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/31595) by hand, since the `publishPlugin` step in `release.yml` is disabled.

This follows the [release flow](https://github.com/JetBrains/intellij-platform-plugin-template#release-flow) of the IntelliJ Platform Plugin Template, except that the template keeps the version in `gradle.properties`.

## Credits

xoxo and Coconut support is provided by the projects themselves.

Xonsh support is mostly provided by [xonsh-language-server](https://github.com/FoamScience/xonsh-language-server).

Xonsh syntax highlighting outside LSP scope uses the TextMate grammar from [vscode-xonsh](https://github.com/jnoortheen/vscode-xonsh), itself based on [MagicPython](https://github.com/MagicStack/MagicPython).

Logo [from the Xonsh project](https://github.com/xonsh/logo) (MIT License).
