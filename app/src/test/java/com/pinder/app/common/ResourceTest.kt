package com.pinder.app.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ResourceTest {
    @Test
    fun factories_setTheStatusAndKeepTheData() {
        check(Resource.success("data"), Resource.Status.SUCCESS, null)
        check(Resource.loading("data"), Resource.Status.LOADING, null)
        check(Resource.emptydata("data"), Resource.Status.EMPTY, null)
        check(Resource.error("No internet", "data"), Resource.Status.ERROR, "No internet")
    }

    @Test
    fun dataMayBeMissing() {
        assertNull(Resource.loading(null).data)
        assertNull(Resource.error("No internet", null).data)
    }

    private fun check(resource: Resource<String>, status: Resource.Status, message: String?) {
        assertEquals(status, resource.status)
        assertEquals("data", resource.data)
        assertEquals(message, resource.message)
    }
}
