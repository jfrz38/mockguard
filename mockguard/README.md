# MockGuard runtime

[![Maven Central](https://img.shields.io/maven-central/v/io.github.jfrz38/mockguard)](https://central.sonatype.com/artifact/io.github.jfrz38/mockguard)
[![Build](https://img.shields.io/github/actions/workflow/status/jfrz38/mockguard/pr-build.yml?branch=main)](https://github.com/jfrz38/mockguard/actions/workflows/pr-build.yml)
[![License](https://img.shields.io/github/license/jfrz38/mockguard)](../LICENSE)

Catch Mockito mocks that a test never verifies. Add `@MockGuard` to a JUnit Jupiter test class, and MockGuard checks its tracked mocks after each test.

## Installation

Use Java 17 or newer and choose the `mockguard` version from the [Maven Central badge](https://central.sonatype.com/artifact/io.github.jfrz38/mockguard). This is a **test dependency**; you do not need the scanner to run it.

### Gradle (Kotlin DSL)

```kotlin
dependencies {
    testImplementation("io.github.jfrz38:mockguard:<mockguard-version>")
    testImplementation("org.mockito:mockito-core:<mockito-version>")
    testImplementation("org.mockito:mockito-junit-jupiter:<mockito-version>")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:<junit-version>")
}
```

Replace the version placeholders with versions compatible with your project. See the [versions tested in this repository](../docs/compatibility.md).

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

## First test

`@MockGuard` registers the JUnit extension and initializes `@Mock` and `@Spy` fields if Mockito has not already initialized them.

### Kotlin

```kotlin
import com.mockguard.MockGuard
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.mockito.Mockito.verify

@MockGuard
class OrderTest {
    @Mock lateinit var items: MutableList<String>

    @Test
    fun recordsOrder() {
        items.add("order")
        verify(items).add("order")
    }
}
```

### Java

```java
import com.mockguard.MockGuard;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import static org.mockito.Mockito.verify;

@MockGuard
class OrderTest {
    @Mock List<String> items;

    @Test
    void recordsOrder() {
        items.add("order");
        verify(items).add("order");
    }
}
```

Run the test with your usual `test` command. It passes with `verify(items)` and fails if you remove the verification. MockGuard defaults to `StrictMode.FAIL`; use `@MockGuard(mode = StrictMode.WARN)` to report violations without failing the test.

### Verify an unused mock

When a dependency should not be used by a test, verify that it had no interactions. These examples use application-defined `PaymentGateway` and `Logger` types.

Kotlin:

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

Java:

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

## What counts as verification?

MockGuard recognizes Mockito verification, including `verify(mock)`, `verifyNoInteractions(mock)`, and `verifyNoMoreInteractions(mock)`. Mockito-based wrappers work when they delegate to Mockito verification APIs.

### Ignore a mock

To leave a field out of validation, annotate it with `@MockGuardIgnore`:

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

### Guard selected mocks

For gradual adoption, mark critical fields with `@GuardedMock`. If any field in a class is guarded, MockGuard validates only guarded mocks.

Kotlin:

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

Java:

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

MockGuard verifies behavior during test execution. For a separate static check of compiled tests, see the [scanner CLI](../mockguard-scanner/README.md). Other mocking frameworks are outside the [supported scope](../docs/compatibility.md).

## License

Distributed under the [Apache License 2.0](../LICENSE).
