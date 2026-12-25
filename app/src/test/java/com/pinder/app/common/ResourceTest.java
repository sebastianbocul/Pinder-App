package com.pinder.app.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResourceTest {
    @Test
    void factories_setTheStatusAndKeepTheData() {
        check(Resource.success("data"), Resource.Status.SUCCESS, null);
        check(Resource.loading("data"), Resource.Status.LOADING, null);
        check(Resource.emptydata("data"), Resource.Status.EMPTY, null);
        check(Resource.error("No internet", "data"), Resource.Status.ERROR, "No internet");
    }

    @Test
    void dataMayBeMissing() {
        assertNull(Resource.loading(null).data);
        assertNull(Resource.error("No internet", null).data);
    }

    private static void check(Resource<String> resource, Resource.Status status, String message) {
        assertEquals(status, resource.status);
        assertEquals("data", resource.data);
        assertEquals(message, resource.message);
    }
}
