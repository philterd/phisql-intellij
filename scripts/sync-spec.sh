#!/usr/bin/env bash
#
# Copyright 2026 Philterd, LLC.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# Refreshes the vendored PhiSQL spec artifacts (grammar, catalog, examples) from
# the canonical philterd/phisql repository. Run this when the PhiSQL spec changes.
#
# Usage:
#   scripts/sync-spec.sh [PATH_TO_PHISQL_CHECKOUT]
#
# With no argument, the artifacts are downloaded from the phisql main branch on
# GitHub. With an argument, they are copied from a local phisql checkout.
#
# The vendored copies keep this plugin self-contained and buildable in isolation
# while staying sourced from the spec, never hand-edited.
#
# The only transformation applied is to the *build* grammar under src/main/antlr:
# skipped tokens (-> skip) are routed to the HIDDEN channel (-> channel(HIDDEN)),
# which the IntelliJ lexer adaptor requires (a skipped token would leave a gap
# the IDE lexer cannot tolerate). This does not change parse behavior.

set -euo pipefail

VERSION="v1.0"
REPO_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SPEC_DST="$REPO_ROOT/spec/$VERSION"
BUILD_GRAMMAR="$REPO_ROOT/src/main/antlr/ai/philterd/phisql/grammar/PhiSQL.g4"

CATALOGS=(entity-types.yaml findings.yaml keywords.yaml policy.yaml predicates.yaml sources.yaml strategies.yaml validators.yaml)
EXAMPLES_GLOB="*.phisql"

mkdir -p "$SPEC_DST/grammar" "$SPEC_DST/catalog" "$SPEC_DST/examples"

if [[ $# -ge 1 ]]; then
  SRC="$1/spec/$VERSION"
  echo "Copying spec from local checkout: $SRC"
  cp "$SRC/grammar/PhiSQL.g4" "$SPEC_DST/grammar/PhiSQL.g4"
  for c in "${CATALOGS[@]}"; do cp "$SRC/catalog/$c" "$SPEC_DST/catalog/$c"; done
  cp "$SRC"/examples/$EXAMPLES_GLOB "$SPEC_DST/examples/"
else
  BASE="https://raw.githubusercontent.com/philterd/phisql/main/spec/$VERSION"
  echo "Downloading spec from $BASE"
  curl -fsSL -o "$SPEC_DST/grammar/PhiSQL.g4" "$BASE/grammar/PhiSQL.g4"
  for c in "${CATALOGS[@]}"; do curl -fsSL -o "$SPEC_DST/catalog/$c" "$BASE/catalog/$c"; done
  echo "NOTE: example .phisql files are not enumerable over raw HTTP."
  echo "      Pass a local phisql checkout path to refresh spec/$VERSION/examples."
fi

# Derive the build grammar from the canonical grammar with two IDE-only changes:
#   1. skipped tokens are routed to the hidden channel (the adaptor lexer needs
#      a token for trivia);
#   2. a catch-all ERROR_CHAR rule is appended so the lexer never drops a
#      character (a gap makes the editor lexer fail with "discontinuous sequence
#      of tokens").
# Neither change affects how valid input parses.
sed 's/-> skip/-> channel(HIDDEN)/' "$SPEC_DST/grammar/PhiSQL.g4" > "$BUILD_GRAMMAR"
cat >> "$BUILD_GRAMMAR" <<'GRAMMAR'

// IDE-only catch-all (see scripts/sync-spec.sh). Emits a single-character token
// for any otherwise-unmatched character so the IntelliJ lexer stays contiguous.
ERROR_CHAR
    : .
    ;
GRAMMAR

echo "Done. Vendored grammar, catalog, and examples refreshed."
echo "Build grammar regenerated at: ${BUILD_GRAMMAR#$REPO_ROOT/}"
