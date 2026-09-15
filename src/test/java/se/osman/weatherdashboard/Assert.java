package se.osman.weatherdashboard;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

/** A tiny assertion library, since the project has no test framework. */
public final class Assert {

    /** Like {@link Runnable}, but allowed to throw. */
    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Exception;
    }

    private Assert() {
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    public static void assertEquals(double expected, double actual, double delta) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + "> (delta " + delta + ")");
        }
    }

    public static <T extends Throwable> T assertThrows(Class<T> type, ThrowingRunnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return type.cast(t);
            }
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + t, t);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " to be thrown");
    }

    /**
     * Runs every static, parameterless method whose name starts with {@code test}.
     *
     * @return the number of failed tests
     */
    public static int runAll(Class<?> testClass) {
        Method[] methods = testClass.getDeclaredMethods();
        Arrays.sort(methods, Comparator.comparing(Method::getName));
        int failures = 0;
        for (Method method : methods) {
            if (!method.getName().startsWith("test") || method.getParameterCount() != 0
                    || !Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            method.setAccessible(true);
            try {
                method.invoke(null);
                System.out.println("  PASS " + method.getName());
            } catch (InvocationTargetException e) {
                failures++;
                System.out.println("  FAIL " + method.getName() + ": " + e.getCause());
            } catch (IllegalAccessException e) {
                failures++;
                System.out.println("  FAIL " + method.getName() + ": could not invoke (" + e + ")");
            }
        }
        return failures;
    }
}
