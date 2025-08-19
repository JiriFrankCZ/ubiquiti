package com.networkdevice.cli.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class MacAddressValidator implements ConstraintValidator<MacAddress, String> {
    
    private static final Pattern MAC_PATTERN = Pattern.compile(
        "^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$"
    );
    
    @Override
    public void initialize(MacAddress constraintAnnotation) {
        // No initialization needed
    }
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String normalizedValue = normalizeMacAddress(value.trim());
        return MAC_PATTERN.matcher(normalizedValue).matches();
    }
    
    public static String normalizeMacAddress(String mac) {
        if (mac == null || mac.isBlank()) {
            return mac;
        }
        return mac.toLowerCase().replace("-", ":");
    }
}