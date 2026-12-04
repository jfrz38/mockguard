# MockGuard

[![Maven Central](https://img.shields.io/maven-central/v/io.github.jfrz38/mockguard)](https://central.sonatype.com/artifact/io.github.jfrz38/mockguard)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.jfrz38/mockguard-scanner)](https://central.sonatype.com/artifact/io.github.jfrz38/mockguard-scanner)
[![Build](https://img.shields.io/github/actions/workflow/status/jfrz38/mockguard/pr-build.yml?branch=main)](https://github.com/jfrz38/mockguard/actions/workflows/pr-build.yml)
[![License](https://img.shields.io/github/license/jfrz38/mockguard)](LICENSE)

Strict Mockito verification for JVM tests.

MockGuard provides two independently versioned products:

- `mockguard`: a JUnit Jupiter extension that checks real mock interactions after each test.
- `mockguard-scanner`: an optional CLI that inspects compiled test bytecode in CI.

Use the runtime extension for behavioral guarantees. Add the scanner when a fast static gate is useful.

## Why MockGuard?

A mock is part of a test's behavior contract. Every tracked mock should either be verified with `verify(...)`, `verifyNoInteractions(...)`, or `verifyNoMoreInteractions(...)`, or be explicitly ignored. MockGuard reports the ambiguous case where a dependency is present but its role is never asserted.

This catches incomplete tests and can expose dependencies that do not belong in the exercised code path.

## Runtime Setup

MockGuard supports Java and Kotlin tests and is published as `io.github.jfrz38:mockguard`. Replace the version placeholders below with the versions shown by the Maven Central badge and the [tested compatibility matrix](docs/compatibility.md).

### Gradle Kotlin DSL

```kotlin
dependencies {
    testImplementation("io.github.jfrz38:mockguard:<mockguard-version>")
    testImplementation("org.mockito:mockito-core:<mockito-version>")
    testImplementation("org.mockito:mockito-junit-jupiter:<mockito-version>")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:<junit-version>")
}
```

### Maven

```xml
<dependencies>
    <dependency>
        <groupId>io.github.jfrz38</groupId>
        <artifactId>mockguard</artifactId>
        <version>&lt;mockguard-version&gt;</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-core</artifactId>
        <version>&lt;mockito-version&gt;</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-junit-jupiter</artifactId>
        <version>&lt;mockito-version&gt;</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter-engine</artifactId>
        <version>&lt;junit-version&gt;</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### Kotlin

```kotlin
import com.mockguard.MockGuard
import com.mockguard.StrictMode
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions

@MockGuard(mode = StrictMode.FAIL)
class OrderServiceTest {
    @Mock lateinit var paymentGateway: PaymentGateway
    @Mock lateinit var logger: Logger

    @Test
    fun processesOrders() {
        paymentGateway.charge(100)

        verify(paymentGateway).charge(100)
        verifyNoInteractions(logger)
    }
}
```

### Java

```java
import com.mockguard.MockGuard;
import com.mockguard.StrictMode;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@MockGuard(mode = StrictMode.FAIL)
class OrderServiceTest {
    @Mock PaymentGateway paymentGateway;
    @Mock Logger logger;

    @Test
    void processesOrders() {
        paymentGateway.charge(100);

        verify(paymentGateway).charge(100);
        verifyNoInteractions(logger);
    }
}
```

`@MockGuard` registers the extension and initializes `@Mock` and `@Spy` fields when Mockito has not already initialized them.

## Verification Rules

MockGuard accepts standard Mockito verification styles, including:

- `verify(mock)` with verification modes such as `times`, `never`, and `atLeastOnce`
- `verifyNoInteractions(mock)`
- `verifyNoMoreInteractions(mock)`

`StrictMode.FAIL` fails the test. `StrictMode.WARN` logs violations without failing it.

Mockito-based wrappers such as `mockito-kotlin` work when they delegate to Mockito verification APIs. Other mocking frameworks are outside the supported scope.

### Ignore A Mock

Annotate a field to exclude it from validation.

Kotlin:

```kotlin
@MockGuardIgnore
@Mock
lateinit var logger: Logger
```

Java:

```java
@MockGuardIgnore
@Mock
Logger logger;
```

Mocks can also be ignored programmatically from a test:

```kotlin
MockGuards.ignore(logger)
```

```java
MockGuards.INSTANCE.ignore(logger);
```

### Guard Selected Mocks

For gradual adoption, mark critical fields with `@GuardedMock`. If any field in a class is guarded, MockGuard validates only guarded mocks.

```kotlin
@MockGuard(mode = StrictMode.FAIL)
class CheckoutServiceTest {
    @GuardedMock
    @Mock
    lateinit var paymentGateway: PaymentGateway

    @Mock
    lateinit var auditLogger: AuditLogger
}
```

The same focused adoption is available from Java:

```java
@MockGuard(mode = StrictMode.FAIL)
class CheckoutServiceTest {
    @GuardedMock
    @Mock
    PaymentGateway paymentGateway;

    @Mock
    AuditLogger auditLogger;
}
```

## Scanner

Scanner releases provide ZIP and TAR distributions, a standalone `-cli.jar`, and checksums. Run it against compiled test classes:

```bash
mockguard-scanner \
  --class-dir=build/classes/java/test \
  --class-dir=build/classes/kotlin/test \
  --format=console \
  --mode=FAIL
```

The scanner is published as the CLI artifact `io.github.jfrz38:mockguard-scanner`. Its bytecode engine is a private build module bundled into the CLI, not a separately published or supported programmatic API. See [the scanner guide](docs/scanner.md) for installation, options, baselines, formats, and limitations.

## Compatibility

The project targets Java 17 and tests a specific JUnit, Mockito, Kotlin, and scanner toolchain combination. See [compatibility](docs/compatibility.md) for the current tested versions. Versions not listed there are not implied to be unsupported, but are not claimed as verified.

## Architecture

The runtime and scanner remain separate products and releases in one repository; the scanner consists of a private engine and a CLI module. See [architecture](docs/architecture.md) for their responsibilities and compatibility boundary.

## Development

Use the root Gradle wrapper; it is the authoritative build for all modules.

```bash
make test             # all product and consumer checks
make test-consumer    # project and Maven publication consumer suites
make build            # full build
make scan             # run the scanner against runtime test classes
```

Product-specific gates are available as `./gradlew mockguardCheck` and `./gradlew scannerCheck`. Maintainers should follow [RELEASING.md](RELEASING.md) for independent versioning, GitHub releases, and Maven Central publication.
