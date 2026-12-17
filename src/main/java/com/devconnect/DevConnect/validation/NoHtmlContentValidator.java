package com.devconnect.DevConnect.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NoHtmlContentValidator implements ConstraintValidator<NoHtmlContent, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || (!value.contains("<") && !value.contains(">"));
    }
}
