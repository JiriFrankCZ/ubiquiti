package com.networkdevice.cli.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = MacAddressValidator.class)
@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface MacAddress {
    String message() default "Invalid MAC address format. Expected: aa:bb:cc:dd:ee:ff or aa-bb-cc-dd-ee-ff";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}