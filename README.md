# PhiSQL plugin for IntelliJ-based IDEs

Editor support for [PhiSQL](https://github.com/philterd/phisql), the declarative
query language for PII privacy operations in the
[Philterd](https://philterd.ai) toolkit. Works in IntelliJ IDEA and other
JetBrains IDEs (PyCharm, GoLand, Rider, and so on).

This is the JetBrains counterpart to the VS Code extension. It runs entirely
inside the IDE JVM: there is no language server. The parser is generated from the
canonical PhiSQL grammar, and completion, hover, and validation data are
generated from the canonical PhiSQL catalog, so the plugin stays in step with the
language specification.

## Features

- **Syntax highlighting** for every PhiSQL v1.0 grammar production, lexer-driven
  via the [antlr4-intellij-adaptor](https://github.com/antlr/antlr4-intellij-adaptor).
- **Autocomplete** for keywords, entity types, strategies, predicates, and
  validators, context-boosted by the preceding keyword.
- **Hover documentation** for keywords, entity types, strategies, predicates, and
  validators, with each strategy's named-argument summary.
- **Inline validation**:
  - parse errors are surfaced as red squiggles directly from the generated parser;
  - unknown entity types are flagged against the catalog;
  - a `POLICY <name>` that does not match the file name (under the
    hyphen/underscore normalization rule) is flagged.
- **Brace matching** and **comment** actions (`--` line, `/* */` block).

## How it stays in sync with the spec

The plugin does not hand-maintain any keyword or entity list. Two generation
steps wire it to the PhiSQL spec artifacts vendored under [`spec/v1.0/`](spec/v1.0):

1. **Parser**: `src/main/antlr/ai/philterd/phisql/grammar/PhiSQL.g4` is a copy of
   the canonical grammar. The Gradle `antlr` plugin generates the lexer and
   parser from it. The only change from the canonical grammar is that skipped
   tokens are routed to the hidden channel, which the IntelliJ lexer adaptor
   requires; parse behavior is unchanged.
2. **Catalog**: the `generateCatalog` Gradle task reads the catalog YAML files
   under `spec/v1.0/catalog/` and emits `PhiSQLCatalog.java` (keywords, entity
   types, strategies and their arguments, predicates, validators, with
   descriptions). Completion, hover, and validation read only from there.

Refresh the vendored artifacts when the PhiSQL spec changes:

```sh
# from a local phisql checkout (also refreshes example fixtures):
scripts/sync-spec.sh ../phisql

# or download grammar + catalog from the phisql main branch:
scripts/sync-spec.sh
```

## Building

Requires JDK 21 (the IntelliJ Platform 2024.2 line targets JDK 21).

```sh
./gradlew build                 # compile, generate parser + catalog, run tests
./gradlew runIde                # launch a sandbox IDE with the plugin installed
./gradlew buildPlugin           # produce build/distributions/phisql-intellij-*.zip
./gradlew verifyPlugin          # run the JetBrains plugin verifier
```

Install the built `.zip` via **Settings | Plugins | Install Plugin from Disk**.

## Tests

- `PhiSQLExampleParsingTest` parses every `spec/v1.0/examples/*.phisql` fixture
  with the generated grammar and asserts there are no syntax errors. It needs no
  IDE runtime.
- `PhiSQLCompletionTest` and `PhiSQLAnnotatorTest` run on the IntelliJ test
  framework and cover catalog-driven completion and inline validation.

## Publishing

The plugin is published to the JetBrains Marketplace. Set `PUBLISH_TOKEN` and run
`./gradlew publishPlugin` (CI wires this on a release tag). A Marketplace
publisher under the `philterd` account is required.

## Project layout

```
spec/v1.0/                       vendored grammar, catalog, and example fixtures
src/main/antlr/.../PhiSQL.g4     build grammar (hidden-channel variant)
src/main/java/.../intellij/      language wiring, highlighter, completion, doc, annotator
src/test/java/.../intellij/      parser and platform tests
scripts/sync-spec.sh            refresh vendored spec artifacts
```

## License

Copyright 2026 Philterd, LLC.

Apache License 2.0. See [LICENSE](LICENSE).
