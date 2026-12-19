evhub 2026-12-18 – with Claude:

> - When the server runs through `uvx` or `pipx` (or any environment other than the project's), it couldn't see the project's packages, so completions and type checking of imports from them didn't work. As of `coconut-develop` 3.3.1.post0.dev7, it finds the project's `.venv`/`venv` (or the activated `VIRTUAL_ENV`) on its own, and a `python` initialization option points it at any other environment (see #921), in case you want to expose that as a setting.
> - The server also formats Coconut code (`textDocument/formatting` and `textDocument/rangeFormatting`), with Coconut's formatter.
