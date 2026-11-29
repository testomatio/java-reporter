package io.testomat.karate2.hooks;

import io.karatelabs.core.RunListener;
import io.karatelabs.core.RunListenerFactory;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Factory for creating {@link RunListener} instances used for Testomat.io
 * integration with Karate 2.
 *
 * <p>This factory produces a {@link DelegatingHook} that wraps an internal
 * {@link KarateHook} and optionally delegates execution to user-provided
 * {@link RunListener} implementations.</p>
 *
 * <p><strong>Thread-safety:</strong> Each invocation of the returned
 * {@link RunListenerFactory} creates a new {@link RunListener} instance.
 * This design is safe for parallel execution.</p>
 */
public class KarateHookFactory {

    /**
     * Creates a {@link RunListenerFactory} to be registered in the Karate runtime.
     *
     * <p>User listeners must be provided as factories (for example {@code MyListener::new}),
     * not as listener instances. Each factory is invoked once per thread.</p>
     *
     * @param userFactories zero or more {@link RunListenerFactory} instances
     *                      used to create user-defined listeners
     * @return a {@link RunListenerFactory} that produces a new {@link RunListener}
     *         for each invocation
     */
    public static RunListenerFactory create(RunListenerFactory... userFactories) {
        return () -> new DelegatingHook(
                new KarateHook(),
            Stream.of(userFactories)
                .map(RunListenerFactory::create)
                .collect(Collectors.toList())
        );
    }
}
