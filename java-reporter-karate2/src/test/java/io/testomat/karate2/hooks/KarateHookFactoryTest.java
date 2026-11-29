package io.testomat.karate2.hooks;

import static org.assertj.core.api.Assertions.assertThat;

import io.karatelabs.core.RunListener;
import io.karatelabs.core.RunListenerFactory;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class KarateHookFactoryTest {

    @Test
    void createShouldReturnRunListenerFactory() {
        RunListenerFactory factory = KarateHookFactory.create();

        assertThat(factory).isNotNull();
    }

    @Test
    void factoryCreateShouldReturnDelegatingHook() {
        RunListenerFactory factory = KarateHookFactory.create();

        RunListener listener = factory.create();

        assertThat(listener)
            .isNotNull()
            .isInstanceOf(DelegatingHook.class);
    }

    @Test
    void factoryCreateShouldCreateNewListenerEachTime() {
        RunListenerFactory factory = KarateHookFactory.create();

        RunListener listener1 = factory.create();
        RunListener listener2 = factory.create();

        assertThat(listener1).isNotSameAs(listener2);
    }

    @Test
    void factoryCreateShouldAlwaysCreateNewKarateHook() {
        RunListenerFactory factory = KarateHookFactory.create();

        DelegatingHook hook1 = (DelegatingHook) factory.create();
        DelegatingHook hook2 = (DelegatingHook) factory.create();

        assertThat(hook1).isNotSameAs(hook2);
        assertThat(hook1.getKarateHook())
            .isNotSameAs(hook2.getKarateHook());
    }

    @Test
    void createWithUserFactoriesShouldCreateCustomListeners() {
        RunListenerFactory userFactory1 = UserListener::new;
        RunListenerFactory userFactory2 = UserListener::new;

        RunListenerFactory factory =
            KarateHookFactory.create(userFactory1, userFactory2);

        DelegatingHook hook = (DelegatingHook) factory.create();

        assertThat(hook.getCustomListeners())
            .hasSize(2)
            .allMatch(listener -> listener instanceof UserListener);
    }

    @Test
    void userFactoriesShouldBeInvokedOnEachCreateCall() {
        AtomicInteger counter = new AtomicInteger();

        RunListenerFactory userFactory = () -> {
            counter.incrementAndGet();
            return new UserListener();
        };

        RunListenerFactory factory =
            KarateHookFactory.create(userFactory);

        factory.create();
        factory.create();

        assertThat(counter.get()).isEqualTo(2);
    }

    @Test
    void createWithNoUserFactoriesShouldCreateDelegatingHookWithEmptyCustomListeners() {
        RunListenerFactory factory = KarateHookFactory.create();

        DelegatingHook hook = (DelegatingHook) factory.create();

        assertThat(hook.getCustomListeners()).isEmpty();
    }

    static class UserListener implements RunListener {
        @Override
        public boolean onEvent(io.karatelabs.core.RunEvent event) {
            return true;
        }
    }
}
