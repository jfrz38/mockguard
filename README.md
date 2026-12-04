# MockGuard

[![MockGuard on Maven Central](https://img.shields.io/maven-central/v/io.github.jfrz38/mockguard)](https://central.sonatype.com/artifact/io.github.jfrz38/mockguard)
[![Scanner on Maven Central](https://img.shields.io/maven-central/v/io.github.jfrz38/mockguard-scanner)](https://central.sonatype.com/artifact/io.github.jfrz38/mockguard-scanner)
[![Build](https://img.shields.io/github/actions/workflow/status/jfrz38/mockguard/pr-build.yml?branch=main)](https://github.com/jfrz38/mockguard/actions/workflows/pr-build.yml)
[![License](https://img.shields.io/github/license/jfrz38/mockguard)](LICENSE)

Strict Mockito verification for JVM tests. MockGuard helps you find mocks whose behavior a test never checks.

## Choose how to use it

- **[MockGuard runtime](mockguard/README.md)** checks Mockito interactions as JUnit tests run. Add `io.github.jfrz38:mockguard` as a test dependency when you want a test to fail if a mock is left unverified.
- **[MockGuard scanner](mockguard-scanner/README.md)** checks compiled JVM test classes without running the tests. Download the CLI or integrate `io.github.jfrz38:mockguard-scanner` into a build when you want a static check.

The runtime checks what actually happened during a test. The scanner finds likely problems from compiled code and is not a substitute for the runtime checks. Both products have independent versions.

## Compatibility

Both products require Java 17 or newer. They support Mockito and common Mockito-based wrappers, including `mockito-kotlin`; other mocking frameworks are outside their scope. See the [tested toolchain and supported scope](docs/compatibility.md).

## Development

Build and test both products from the repository root with the Gradle wrapper:

```bash
./gradlew build
```

The Makefile also provides shortcuts:

```bash
make test             # all product and consumer checks
make test-consumer    # project and Maven publication consumer suites
make build            # full build
make scan             # run the scanner against runtime test classes
```

See the [architecture](docs/architecture.md) for module boundaries and [release guide](RELEASING.md) for product-specific releases. The internal scanner engine is bundled into the CLI and is not published separately.

## License

Distributed under the [Apache License 2.0](LICENSE).
