# MockGuard scanner

[![Maven Central](https://img.shields.io/maven-central/v/io.github.jfrz38/mockguard-scanner)](https://central.sonatype.com/artifact/io.github.jfrz38/mockguard-scanner)
[![Build](https://img.shields.io/github/actions/workflow/status/jfrz38/mockguard/pr-build.yml?branch=main)](https://github.com/jfrz38/mockguard/actions/workflows/pr-build.yml)
[![License](https://img.shields.io/github/license/jfrz38/mockguard)](../LICENSE)

Find Mockito mocks that appear unverified in compiled JVM tests. The scanner works without running tests or adding the [MockGuard runtime](../mockguard/README.md) to your project.

## Installation

Use Java 17 or newer. Download the CLI JAR or a ZIP/TAR distribution from a [scanner release](https://github.com/jfrz38/mockguard/releases?q=scanner-v). The release also includes checksums.

- **CLI JAR:** run `java -jar mockguard-scanner-X.Y.Z-cli.jar`.
- **ZIP/TAR:** use `bin/mockguard-scanner` (or `bin/mockguard-scanner.bat` on Windows).
- **Gradle/Maven integration:** use the thin Maven artifact `io.github.jfrz38:mockguard-scanner` on its resolved classpath; it is not a standalone `java -jar` download. See the [build-tool examples](../docs/scanner.md#gradle-integration).

The private scanner engine is included in the CLI artifacts. You do not need to install or publish it separately.

## First scan

Compile your tests, then scan their `.class` directory. For example, with the downloaded CLI JAR:

```bash
java -jar mockguard-scanner-X.Y.Z-cli.jar \
  --class-dir=build/classes/java/test \
  --format=console
```

Replace `X.Y.Z` with the release version and the class directory with your build output. Repeat `--class-dir` for projects with separate Java and Kotlin test outputs.

With the ZIP/TAR distribution installed, scan both test outputs using its script:

```bash
mockguard-scanner \
  --class-dir=build/classes/java/test \
  --class-dir=build/classes/kotlin/test \
  --format=console \
  --mode=FAIL
```

The CLI prints a summary and any findings. With the default `FAIL` mode, it exits with code `1` when it finds unverified mocks; a scan with no findings exits with code `0`. Run `java -jar mockguard-scanner-X.Y.Z-cli.jar --help` to see the available options.

## Reports and gradual adoption

Choose `--format=console`, `json`, or `sonarqube`. Baselines let CI fail only for new findings. See the [scanner guide](../docs/scanner.md) for filters, method selection, reports, baselines, exit modes, and Gradle/Maven integration.

The scanner infers behavior from bytecode, so its findings are heuristic. It cannot observe what happened in a test run or replace the [runtime verification](../mockguard/README.md). See the [scanner limitations](../docs/scanner.md#limitations) before using its results as a gate.

## License

Distributed under the [Apache License 2.0](../LICENSE).
