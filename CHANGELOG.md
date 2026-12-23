# Changelog

## Unreleased

### Added

- Line-comment toggle for xoxo and Coconut

## 2.0.1 - 2026-12-19

### Changed

- Minor README and plugin description improvements

## 2.0.0 - 2026-12-17

### Added

- xoxo support: `*.xo` file type and `xoxo-lsp` language server.
- Coconut support: `*.coco` file type and `coconut --lsp` language server.

### Changed

- Rename plugin to "Xonsh, xoxo, Coconut" (ID unchanged)
- Bump build chain versions

## 1.3.0 - 2026-05-13

### Changed

- Keep xonsh-lsp alive for 5 minutes after last file close.

### Fixed

- TextMate: Don't highlight xonsh backtick globbing as `invalid.deprecated.backtick.python`

## 1.2.1 - 2026-05-10

### Changed

- Updated documentation.

## 1.2.0 - 2026-05-10

### Added

- xonsh-lsp command and Python backend can now be configured in Language Server settings.

### Changed

- The plugin doesn't require a manual installation of xonsh-lsp anymore; it is run using `uvx` or `pipx` if not found in `PATH`.

## 1.1.1 - 2026-05-04

### Added

- Project icon
