package com.networkdevice.cli.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class MacAddressValidatorTest {

    @Mock
    private ConstraintValidatorContext context;

    @InjectMocks
    private MacAddressValidator validator;

    @Nested
    class ValidMacAddresses {

        @ParameterizedTest
        @ValueSource(strings = {
                "aa:bb:cc:dd:ee:ff",
                "AA:BB:CC:DD:EE:FF",
                "00:11:22:33:44:55",
                "FF:FF:FF:FF:FF:FF",
                "aa-bb-cc-dd-ee-ff",
                "AA-BB-CC-DD-EE-FF",
                "aA:bB:cC:dD:eE:fF"
        })
        void shouldAcceptValidMacAddresses(String macAddress) {
            assertThat(validator.isValid(macAddress, context)).isTrue();
        }

        @Test
        void shouldTrimWhitespaceAndValidate() {
            assertThat(validator.isValid(" aa:bb:cc:dd:ee:ff ", context)).isTrue();
        }
    }

    @Nested
    class InvalidMacAddresses {

        @ParameterizedTest
        @ValueSource(strings = {
                "invalid",
                "aa:bb:cc:dd:ee",
                "aa:bb:cc:dd:ee:ff:gg",
                "gg:bb:cc:dd:ee:ff",
                "aa:bb:cc:dd:ee:gg",
                "aabb:cc:dd:ee:ff",
                "aa:bbcc:dd:ee:ff",
                ":bb:cc:dd:ee:ff",
                "aa::cc:dd:ee:ff",
                "aa:bb:cc:dd:ee:",
                "192.168.1.1",
                "aa bb cc dd ee ff"
        })
        void shouldRejectInvalidMacAddresses(String macAddress) {
            assertThat(validator.isValid(macAddress, context)).isFalse();
        }

        @Test
        void shouldRejectNullValue() {
            assertThat(validator.isValid(null, context)).isFalse();
        }

        @Test
        void shouldRejectEmptyString() {
            assertThat(validator.isValid("", context)).isFalse();
        }

        @Test
        void shouldRejectBlankString() {
            assertThat(validator.isValid("   ", context)).isFalse();
        }
    }
}