package com.cohort.razorpay.vault.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ExpiryYearValidator implements ConstraintValidator<ExpiryYear, Integer> {

    @Override
    public boolean isValid(Integer inputYear, ConstraintValidatorContext context) {
        if (inputYear == null) {
            return false;
        }
        int currentYear = java.time.Year.now().getValue();
        return inputYear >= currentYear;
    }
}
