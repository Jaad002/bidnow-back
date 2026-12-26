package com.daj.backend.infratests.controllertest;

import com.daj.backend.infra.security.TooManyAttemptsException;
import org.springframework.security.authentication.LockedException;
import com.daj.backend.domain.exceptions.*;
import com.daj.backend.infra.advice.ArticleExceptionHandler;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ExceptionHandlerTest {

    @ParameterizedTest
    @MethodSource("errors")
    void eachErrorHasItsHttpStatus(Exception error, int expected) throws Exception {
        MockMvcBuilders.standaloneSetup(new FailingController(error))
                .setControllerAdvice(new ArticleExceptionHandler()).build()
                .perform(get("/fail"))
                .andExpect(status().is(expected))
                .andExpect(jsonPath("$.status").value(expected))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    static Stream<Arguments> errors() {
        return Stream.of(
                arguments(new BusinessRuleException("regla"), 400),
                arguments(new BusinessRuleValidationException("regla"), 400),
                arguments(new BadCredentialsException("mal"), 401),
                arguments(new GeneralSecurityException("google"), 401),
                arguments(new UsernameNotFoundException("nadie"), 403),
                arguments(new AccessDeniedException("ajeno"), 403),
                arguments(new LockedException("bloqueada"), 403),
                arguments(new TooManyAttemptsException(), 429),
                arguments(new ArticleNotFoundException(), 404),
                arguments(new BidNotFoundException(), 404),
                arguments(new UserNotFoundException(1L), 404),
                arguments(new HttpRequestMethodNotSupportedException("PUT"), 405),
                arguments(new EmailAlreadyExistsException("a@b.c"), 409),
                arguments(new UsernameAlreadyExistsException("ana"), 409),
                arguments(new DataIntegrityViolationException("duplicado"), 409),
                arguments(new MaxUploadSizeExceededException(1), 413),
                arguments(new IOException("disco"), 500),
                arguments(new IllegalStateException("inesperado"), 500));
    }

    @RestController
    static class FailingController {
        private final Exception error;

        FailingController(Exception error) {
            this.error = error;
        }

        @GetMapping("/fail")
        void fail() throws Exception {
            throw error;
        }
    }
}
