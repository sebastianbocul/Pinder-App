package com.pinder.app

import org.mockito.Mockito.mock
import org.mockito.Mockito.withSettings

/**
 * Creates a real object, except for the given methods. Meant for classes that extend Android ones,
 * whose methods do nothing in unit tests. The constructor runs before the methods are replaced.
 */
object PartialMock {
    fun <T> create(type: Class<T>, results: Map<String, Any?>, vararg constructorArguments: Any?): T =
            mock(type, withSettings().useConstructor(*constructorArguments).defaultAnswer { call ->
                val method = call.method.name
                if (method in results) results[method] else call.callRealMethod()
            })
}
