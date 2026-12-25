package com.pinder.app;

import org.mockito.MockSettings;

import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

/**
 * Creates a real object, except for the given methods. Meant for classes that extend Android ones,
 * whose methods do nothing in unit tests. The constructor runs before the methods are replaced.
 */
public class PartialMock {
    public static <T> T create(Class<T> type, Map<String, Object> results, Object... constructorArguments) {
        MockSettings settings = withSettings();
        settings = constructorArguments.length == 0 ? settings.useConstructor() : settings.useConstructor(constructorArguments);
        return mock(type, settings.defaultAnswer(call -> {
            String method = call.getMethod().getName();
            return results.containsKey(method) ? results.get(method) : call.callRealMethod();
        }));
    }
}
