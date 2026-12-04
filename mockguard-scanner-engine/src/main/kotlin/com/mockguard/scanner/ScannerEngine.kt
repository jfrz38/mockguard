package com.mockguard.scanner

import com.mockguard.scanner.config.TestSelector
import com.mockguard.scanner.model.ScanResult
import com.mockguard.scanner.scanner.ClassFileScanner
import java.nio.file.Path

/**
 * Analyzes compiled JVM classes without running tests or producing CLI output.
 *
 * A result may contain skipped classes when unreadable bytecode is encountered.
 * Selected classes instead fail with an IllegalArgumentException if they cannot be scanned.
 */
class ScannerEngine {
    @JvmOverloads
    fun scan(
        classDirs: List<Path>,
        includes: List<String> = emptyList(),
        excludes: List<String> = emptyList(),
        tests: List<TestSelector> = emptyList(),
    ): ScanResult {
        require(classDirs.isNotEmpty()) { "At least one class directory is required" }
        return ClassFileScanner(classDirs, includes, excludes, tests).scan()
    }
}
