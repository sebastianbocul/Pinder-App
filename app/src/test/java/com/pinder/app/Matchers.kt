package com.pinder.app

import org.mockito.ArgumentMatchers

// Mockito's matchers return null, which functions written in Kotlin do not accept

@Suppress("UNCHECKED_CAST")
fun <T> anything(): T {
    ArgumentMatchers.any<T>()
    return null as T
}

fun <T> same(value: T): T = ArgumentMatchers.eq(value) ?: value

fun textLike(regex: String): String = ArgumentMatchers.matches(regex) ?: regex
