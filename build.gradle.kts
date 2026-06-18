/*
 * Copyright 2026 Philterd, LLC.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

// snakeyaml is used at *build time only* (by the generateCatalog task) to read
// the canonical PhiSQL catalog YAML files. It is never shipped in the plugin.
buildscript {
    repositories { mavenCentral() }
    dependencies { classpath("org.yaml:snakeyaml:2.2") }
}

plugins {
    java
    antlr
    id("org.jetbrains.intellij.platform") version "2.2.1"
}

group = providers.gradleProperty("pluginGroup").get()
version = providers.gradleProperty("pluginVersion").get()

val antlrVersion = providers.gradleProperty("antlrVersion").get()

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    // ANTLR tool (build time) and runtime.
    antlr("org.antlr:antlr4:$antlrVersion")
    implementation("org.antlr:antlr4-runtime:$antlrVersion")

    // Bridges a generated ANTLR4 lexer/parser into IntelliJ's Lexer/PsiParser.
    // Exclude its transitive antlr runtime so our pinned version wins.
    implementation("org.antlr:antlr4-intellij-adaptor:0.1") {
        exclude(group = "org.antlr", module = "antlr4-runtime")
    }

    intellijPlatform {
        create(
            providers.gradleProperty("platformType").get(),
            providers.gradleProperty("platformVersion").get(),
        )
        testFramework(TestFrameworkType.Platform)
    }

    testImplementation("junit:junit:4.13.2")
}

// The built-in `antlr` plugin drags the whole ANTLR *tool* (ST4, icu4j, the
// antlr3 runtime, treelayout) onto the runtime classpath, which would bloat the
// plugin and risk clashes with platform classes. Only antlr4-runtime is needed
// at runtime; drop the tool and its transitives from what the plugin ships.
configurations.runtimeClasspath {
    exclude(group = "org.antlr", module = "antlr4")
    exclude(group = "org.antlr", module = "ST4")
    exclude(group = "org.antlr", module = "antlr-runtime")
    exclude(group = "org.abego.treelayout", module = "org.abego.treelayout.core")
    exclude(group = "com.ibm.icu", module = "icu4j")
    exclude(group = "org.glassfish", module = "javax.json")
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = providers.gradleProperty("pluginSinceBuild")
            untilBuild = providers.gradleProperty("pluginUntilBuild")
        }
    }
    // No settings UI to index; skip the searchable-options step (it launches a
    // headless IDE and adds nothing for this plugin).
    buildSearchableOptions = false

    // Marketplace publishing. Credentials come from the environment so they are
    // never committed; CI sets them on a release tag. signPlugin and publishPlugin
    // are simply skipped when the corresponding variables are absent.
    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }
    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
    }

    // Verify binary compatibility against the IDEs the plugin targets. It depends
    // only on com.intellij.modules.platform, so it runs in any IntelliJ-Platform
    // IDE; these are the ones we explicitly check.
    pluginVerification {
        ides {
            ide(IntelliJPlatformType.IntellijIdeaCommunity, providers.gradleProperty("platformVersion").get())
            ide(IntelliJPlatformType.PyCharmCommunity, providers.gradleProperty("platformVersion").get())
            ide(IntelliJPlatformType.PyCharmProfessional, providers.gradleProperty("platformVersion").get())
        }
    }
}

java {
    toolchain {
        // The IntelliJ Platform 2024.2 line targets JDK 21.
        languageVersion = JavaLanguageVersion.of(21)
    }
}

// ----------------------------------------------------------------------------
// ANTLR parser generation from the vendored grammar.
//
// The grammar lives at src/main/antlr/ai/philterd/phisql/grammar/PhiSQL.g4 and
// is a copy of the canonical grammar in the phisql repo, with skipped tokens
// routed to the HIDDEN channel (required by the IntelliJ lexer adaptor). Refresh
// it with scripts/sync-spec.sh.
// ----------------------------------------------------------------------------
tasks.generateGrammarSource {
    maxHeapSize = "512m"
    arguments = arguments + listOf("-visitor", "-long-messages", "-package", "ai.philterd.phisql.grammar")
    // ANTLR creates the ai/philterd/phisql/grammar package directory itself from
    // the -package argument, so point only at the source root.
    outputDirectory = layout.buildDirectory.dir("generated-src/antlr/main").get().asFile
}

// ----------------------------------------------------------------------------
// Catalog code generation.
//
// Reads the canonical catalog YAML files under spec/v1.0/catalog/ and emits a
// PhiSQLCatalog.java with the keyword, entity-type, strategy, predicate, and
// validator vocabularies plus their descriptions. This keeps completion, hover,
// and validation data sourced from the spec artifacts: there is no hand-kept
// list of keywords or entity types anywhere in the plugin.
// ----------------------------------------------------------------------------
val catalogDir = layout.projectDirectory.dir("spec/v1.0/catalog")
val generatedCatalogDir = layout.buildDirectory.dir("generated-src/catalog")

val generateCatalog = tasks.register("generateCatalog") {
    inputs.dir(catalogDir)
    outputs.dir(generatedCatalogDir)
    doLast {
        val pkgDir = generatedCatalogDir.get().dir("ai/philterd/phisql/intellij/catalog").asFile
        pkgDir.mkdirs()
        val yaml = org.yaml.snakeyaml.Yaml()

        fun load(name: String): Map<String, Any?> {
            val f = catalogDir.file(name).asFile
            f.inputStream().use {
                @Suppress("UNCHECKED_CAST")
                return yaml.load(it) as Map<String, Any?>
            }
        }
        fun esc(s: String?): String =
            (s ?: "").replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", " ").replace("\r", " ").trim()

        // YAML resolves the bare TRUE/FALSE entries as booleans, so coerce every
        // element through toString()/uppercase() before use.
        val keywords = (load("keywords.yaml")["keywords"] as List<*>)
            .map { it.toString().uppercase() }
            .sorted()
        @Suppress("UNCHECKED_CAST")
        val entities = load("entity-types.yaml")["entities"] as List<Map<String, Any?>>
        @Suppress("UNCHECKED_CAST")
        val strategies = load("strategies.yaml")["strategies"] as List<Map<String, Any?>>
        @Suppress("UNCHECKED_CAST")
        val predicates = load("predicates.yaml")["predicates"] as List<Map<String, Any?>>
        @Suppress("UNCHECKED_CAST")
        val validators = load("validators.yaml")["validators"] as List<Map<String, Any?>>

        val sb = StringBuilder()
        sb.appendLine("package ai.philterd.phisql.intellij.catalog;")
        sb.appendLine()
        sb.appendLine("import java.util.LinkedHashMap;")
        sb.appendLine("import java.util.Map;")
        sb.appendLine()
        sb.appendLine("/**")
        sb.appendLine(" * Generated from the canonical PhiSQL catalog YAML files under spec/v1.0/catalog/.")
        sb.appendLine(" * DO NOT EDIT BY HAND. Regenerate via the Gradle generateCatalog task.")
        sb.appendLine(" */")
        sb.appendLine("public final class PhiSQLCatalog {")
        sb.appendLine("    private PhiSQLCatalog() {}")
        sb.appendLine()

        // Keywords
        sb.appendLine("    /** Reserved keyword -> short doc. */")
        sb.appendLine("    public static final Map<String, String> KEYWORDS = new LinkedHashMap<>();")
        // Entity types
        sb.appendLine("    /** Entity type name -> description. */")
        sb.appendLine("    public static final Map<String, String> ENTITY_TYPES = new LinkedHashMap<>();")
        // Strategies
        sb.appendLine("    /** Strategy name -> description. */")
        sb.appendLine("    public static final Map<String, String> STRATEGIES = new LinkedHashMap<>();")
        sb.appendLine("    /** Strategy name -> formatted named-argument summary. */")
        sb.appendLine("    public static final Map<String, String> STRATEGY_ARGS = new LinkedHashMap<>();")
        // Predicates
        sb.appendLine("    public static final Map<String, String> PREDICATES = new LinkedHashMap<>();")
        // Validators
        sb.appendLine("    public static final Map<String, String> VALIDATORS = new LinkedHashMap<>();")
        sb.appendLine()
        sb.appendLine("    static {")
        for (k in keywords) {
            sb.appendLine("        KEYWORDS.put(\"${esc(k)}\", \"PhiSQL keyword.\");")
        }
        for (e in entities) {
            val name = e["name"] as String
            sb.appendLine("        ENTITY_TYPES.put(\"${esc(name)}\", \"${esc(e["description"] as String?)}\");")
        }
        for (s in strategies) {
            val name = s["name"] as String
            sb.appendLine("        STRATEGIES.put(\"${esc(name)}\", \"${esc(s["description"] as String?)}\");")
            @Suppress("UNCHECKED_CAST")
            val args = s["args"] as List<Map<String, Any?>>?
            val argSummary = args?.joinToString(", ") {
                val an = it["name"] as String
                val at = it["type"] as String?
                val req = if (it["required"] == true) "*" else ""
                "$an$req${if (at != null) " ($at)" else ""}"
            } ?: ""
            sb.appendLine("        STRATEGY_ARGS.put(\"${esc(name)}\", \"${esc(argSummary)}\");")
        }
        for (p in predicates) {
            val name = p["name"] as String
            sb.appendLine("        PREDICATES.put(\"${esc(name)}\", \"${esc(p["description"] as String?)}\");")
        }
        for (v in validators) {
            val name = v["name"] as String
            sb.appendLine("        VALIDATORS.put(\"${esc(name)}\", \"${esc(v["description"] as String?)}\");")
        }
        sb.appendLine("    }")
        sb.appendLine("}")

        pkgDir.resolve("PhiSQLCatalog.java").writeText(sb.toString())
    }
}

sourceSets.main {
    java.srcDir(generatedCatalogDir)
}

tasks.named("compileJava") {
    dependsOn(generateCatalog)
}
