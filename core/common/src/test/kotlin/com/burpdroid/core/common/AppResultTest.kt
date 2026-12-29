package com.burpdroid.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppResultTest {

    @Test
    fun successOnSuccessInvoked() {
        var called = false
        val result = AppResult.Success("hello")
        result.onSuccess { called = true }
        assertTrue(called)
    }

    @Test
    fun failureOnFailureInvoked() {
        var called = false
        val result: AppResult<String> = AppResult.Failure(AppError.Unknown("err"))
        result.onFailure { called = true }
        assertTrue(called)
    }

    @Test
    fun getOrNullReturnsValueOnSuccess() {
        val result = AppResult.Success(42)
        assertEquals(42, result.getOrNull())
    }

    @Test
    fun getOrNullReturnsNullOnFailure() {
        val result: AppResult<Int> = AppResult.Failure(AppError.Unknown("err"))
        assertNull(result.getOrNull())
    }
}
