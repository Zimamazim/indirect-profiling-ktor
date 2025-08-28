package io.ktor.benchmarks

import kotlinx.benchmark.*

import io.ktor.http.URLBuilder

@State(Scope.Benchmark)
class URLBuilderBenchmark {
    private var pathSegmentsCases = mapOf(
            "" to listOf(),
            "/" to listOf(""),
            "a" to listOf("a"),
            "a/" to listOf("a", ""),
            "a/b/" to listOf("a", "b", ""),
            "a/b/c/" to listOf("a", "b", "c", ""),

            "/a/" to listOf("", "a", ""),
            "/a/b/" to listOf("", "a", "b", ""),
            "/a/b/c/" to listOf("", "a", "b", "c", ""),

            "/a" to listOf("", "a"),
            "/a/b" to listOf("", "a", "b"),
            "/a/b/c" to listOf("", "a", "b", "c")
        )

    @Benchmark
    fun pathSegmentsBenchmark(bh: Blackhole) {
        pathSegmentsCases.keys.forEach {
            URLBuilder(it).build().let { bh.consume(it) }
        }
    }
}
