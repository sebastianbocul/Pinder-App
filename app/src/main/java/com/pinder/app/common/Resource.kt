package com.pinder.app.common

class Resource<T>(@JvmField val status: Status, @JvmField var data: T?, @JvmField val message: String?) {
    enum class Status { SUCCESS, ERROR, LOADING, EMPTY }

    companion object {
        @JvmStatic
        fun <T> success(data: T?) = Resource(Status.SUCCESS, data, null)

        @JvmStatic
        fun <T> error(message: String, data: T?) = Resource(Status.ERROR, data, message)

        @JvmStatic
        fun <T> loading(data: T?) = Resource(Status.LOADING, data, null)

        @JvmStatic
        fun <T> emptydata(data: T?) = Resource(Status.EMPTY, data, null)
    }
}
