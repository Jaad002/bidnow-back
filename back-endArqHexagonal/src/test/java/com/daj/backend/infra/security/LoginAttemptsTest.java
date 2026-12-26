package com.daj.backend.infra.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Está en el mismo paquete que la clase para poder darle un reloj de mentira. */
class LoginAttemptsTest {

    private static final String ANA = "ana@test.com";
    private static final String HOME = "10.0.0.1";

    private final MovableClock clock = new MovableClock();
    private final LoginAttempts attempts = new LoginAttempts(clock);

    @Test
    void afterTenFailuresYouHaveToWait() {
        fail(LoginAttempts.MAX_FAILURES - 1);
        assertThatCode(() -> attempts.check(ANA, HOME)).doesNotThrowAnyException();
        fail(1);
        assertThatThrownBy(() -> attempts.check(ANA, HOME)).isInstanceOf(TooManyAttemptsException.class);
        assertThatThrownBy(() -> attempts.check(" ANA@test.com", HOME)).isInstanceOf(TooManyAttemptsException.class);

        clock.now = clock.now.plus(LoginAttempts.WAIT).plusSeconds(1);
        assertThatCode(() -> attempts.check(ANA, HOME)).doesNotThrowAnyException();
        fail(1); // la cuenta empieza de cero
        assertThatCode(() -> attempts.check(ANA, HOME)).doesNotThrowAnyException();
    }

    @Test
    void eachAccountAndAddressHasItsOwnCount() {
        fail(LoginAttempts.MAX_FAILURES);
        assertThatCode(() -> attempts.check(ANA, "10.0.0.2")).doesNotThrowAnyException();
        assertThatCode(() -> attempts.check("luis@test.com", HOME)).doesNotThrowAnyException();
    }

    @Test
    void aCorrectPasswordForgetsTheFailures() {
        fail(LoginAttempts.MAX_FAILURES - 1);
        attempts.succeeded(ANA, HOME);
        fail(1);
        assertThatCode(() -> attempts.check(ANA, HOME)).doesNotThrowAnyException();
    }

    private void fail(int times) {
        for (int i = 0; i < times; i++) {
            attempts.failed(ANA, HOME);
        }
    }

    private static class MovableClock extends Clock {
        private Instant now = Instant.EPOCH.plus(Duration.ofDays(20_000));

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
