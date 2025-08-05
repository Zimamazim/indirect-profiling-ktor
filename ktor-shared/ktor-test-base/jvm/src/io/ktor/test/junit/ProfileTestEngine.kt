/*
 * Copyright 2014-2025 JetBrains s.r.o and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

package io.ktor.test.junit

import org.junit.platform.engine.*
import org.junit.platform.engine.reporting.FileEntry
import org.junit.platform.engine.reporting.ReportEntry
import java.util.*

enum class Outcome {
    FINISHED,
    SKIPPED,
}

class ProfileTestEngine : TestEngine {
    private val jupiterEngine: TestEngine by lazy {
        ServiceLoader.load(TestEngine::class.java)
            .find { it.id == "junit-jupiter" }
            ?: throw IllegalStateException("JUnit Jupiter engine not found")
    }

    override fun getId(): String = "profile-test-engine"

    override fun execute(request: ExecutionRequest) {

        val modifiedExecutionListener = object : EngineExecutionListener {
            var isStarted = false
            override fun executionStarted(testDescriptor: TestDescriptor) {
                if (isStarted) return
                isStarted = true
                request.engineExecutionListener.executionStarted(testDescriptor)
            }

            val outcomeMap = mutableMapOf<TestDescriptor, Outcome>()
            val finishMap = mutableMapOf<TestDescriptor, TestExecutionResult>()
            val skipMap = mutableMapOf<TestDescriptor, String?>()
            override fun executionFinished(testDescriptor: TestDescriptor, testExecutionResult: TestExecutionResult) {
                outcomeMap[testDescriptor] = Outcome.FINISHED
                finishMap[testDescriptor] = testExecutionResult
            }
            override fun executionSkipped(testDescriptor: TestDescriptor, reason: String?) {
                outcomeMap[testDescriptor] = Outcome.SKIPPED
                skipMap[testDescriptor] = reason
            }

            override fun dynamicTestRegistered(testDescriptor: TestDescriptor?) {
                throw UnsupportedOperationException("Probably not needed for this")
            }
            override fun fileEntryPublished(testDescriptor: TestDescriptor?, file: FileEntry?) {
                throw UnsupportedOperationException("Probably not needed for this")
            }
            override fun reportingEntryPublished(testDescriptor: TestDescriptor?, entry: ReportEntry?) {
                throw UnsupportedOperationException("Probably not needed for this")
            }
        }
        val modifiedRequest = ExecutionRequest.create(
            request.rootTestDescriptor,
            modifiedExecutionListener,
            request.configurationParameters,
            request.outputDirectoryProvider,
        )
        repeat(System.getenv("TEST_ITERATIONS").toInt()) {
            jupiterEngine.execute(modifiedRequest)
        }
        for ((descriptor, outcome) in modifiedExecutionListener.outcomeMap) {
            when (outcome) {
                Outcome.FINISHED -> request.engineExecutionListener.executionFinished(
                    descriptor,
                    modifiedExecutionListener.finishMap[descriptor]
                )
                Outcome.SKIPPED -> request.engineExecutionListener.executionSkipped(
                    descriptor,
                    modifiedExecutionListener.skipMap[descriptor]
                )
            }
        }
    }

    override fun discover(request: EngineDiscoveryRequest, uniqueId: UniqueId): TestDescriptor =
        jupiterEngine.discover(request, uniqueId)
}
