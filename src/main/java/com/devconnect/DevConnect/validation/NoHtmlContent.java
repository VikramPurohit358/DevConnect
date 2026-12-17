package com.devconnect.DevConnect.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NoHtmlContentValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NoHtmlContent {
    String message() default "Value must not contain HTML tags";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
