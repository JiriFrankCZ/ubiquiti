package com.networkdevice.cli.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.shell.command.CommandHandlingResult;

import static com.networkdevice.cli.TestConstants.MacAddresses.GATEWAY_MAC;
import static com.networkdevice.cli.TestConstants.MacAddresses.NONEXISTENT_MAC;
import static com.networkdevice.cli.TestConstants.Messages.ERROR_PREFIX;
import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionResolverTest {

    private GlobalExceptionResolver resolver;

    @BeforeEach
    void setUp() {
        resolver = new GlobalExceptionResolver();
    }

    @Nested
    class DeviceExceptions {

        @Test
        void shouldHandleDuplicateDeviceException() {
            var exception = new DuplicateDeviceException(GATEWAY_MAC);
            
            CommandHandlingResult result = resolver.resolve(exception);
            
            assertThat(result.message()).startsWith(ERROR_PREFIX);
            assertThat(result.message()).contains(GATEWAY_MAC);
        }

        @Test
        void shouldHandleDeviceNotFoundException() {
            var exception = new DeviceNotFoundException(NONEXISTENT_MAC);
            
            CommandHandlingResult result = resolver.resolve(exception);
            
            assertThat(result.message()).startsWith(ERROR_PREFIX);
            assertThat(result.message()).contains(NONEXISTENT_MAC);
        }
    }

    @Nested
    class GenericExceptions {

        @Test
        void shouldHandleIllegalArgumentException() {
            var exception = new IllegalArgumentException("Invalid input");
            
            CommandHandlingResult result = resolver.resolve(exception);
            
            assertThat(result.message()).startsWith(ERROR_PREFIX);
            assertThat(result.message()).contains("Invalid input");
        }

        @Test
        void shouldHandleGenericException() {
            var exception = new RuntimeException("Unexpected error");
            
            CommandHandlingResult result = resolver.resolve(exception);
            
            assertThat(result.message()).startsWith(ERROR_PREFIX);
            assertThat(result.message()).contains("Unexpected error");
        }

        @Test
        void shouldHandleExceptionWithNullMessage() {
            var exception = new RuntimeException((String) null);
            
            CommandHandlingResult result = resolver.resolve(exception);
            
            assertThat(result.message()).startsWith(ERROR_PREFIX);
        }
    }
}