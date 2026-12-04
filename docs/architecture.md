# Architecture

MockGuard is a modular monorepo with two independently released products, an internal scanner module, and one consumer-test module.

## Modules

| Module | Responsibility | Release |
|---|---|---|
| `mockguard` | JUnit Jupiter runtime extension and public annotations/API | `mockguard-vX.Y.Z` |
| `mockguard-scanner-engine` | Internal bytecode analysis shared with the CLI | Not published |
| `mockguard-scanner` | Static bytecode CLI and distributions; embeds the engine | `scanner-vX.Y.Z` |
| `mockguard-consumer-tests` | Java/Kotlin usage and publication contract tests | Not published |

The root Gradle build and wrapper are authoritative. Root gates keep checks product-specific while `allCheck` and `build` verify the complete repository.

## Runtime Boundary

The runtime observes actual test execution. It tracks Mockito mocks, records verification, and validates them after each test. Byte Buddy instrumentation supports Mockito's static `verifyNoInteractions` and `verifyNoMoreInteractions` APIs without requiring MockGuard wrappers.

Public runtime API lives in `com.mockguard`. Implementation details live in `com.mockguard.internal`.

## Scanner Boundary

The engine analyzes compiled `.class` files and recognizes bytecode patterns. It does not execute tests or reproduce JUnit discovery. It is an internal build module, not a separately supported or published programmatic API; its ASM visitors remain internal.

The CLI parses options, applies baselines, formats results, and chooses process exit codes. Its existing Maven coordinate `io.github.jfrz38:mockguard-scanner`, main class `com.mockguard.scanner.MainKt`, fat JAR, and distributions remain available. The Maven thin JAR embeds engine classes and declares their runtime dependencies, so it does not need a separate engine artifact. Neither scanner module has a production dependency on the runtime. The engine recognizes the binary descriptors of `@MockGuardIgnore` and `@GuardedMock`.

## Compatibility Contract

Cross-product consumer tests compile fixtures using the real runtime annotations and scan their bytecode. This protects the descriptor-level contract without introducing a production dependency from scanner to runtime.

Fast consumer tests execute the scanner fat JAR. Publication smoke tests stage only the scanner Maven publication and launch the CLI using the thin artifact's resolved runtime classpath, without an engine Maven dependency. Both layers are retained because they detect different failures.

## Release Model

Runtime and scanner versions remain independent. The engine is built with the scanner but has no version or release of its own. Their product gates, tags, GitHub releases, Maven coordinates, and release assets are separate. Shared dependency versions and build tooling live at the repository root.
