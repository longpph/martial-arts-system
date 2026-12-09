package com.martialartssystem.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;
import java.time.Period;

public class BirthDateValidator implements ConstraintValidator<ValidBirthDate, LocalDate> {

    private int minAge;
    private int maxAge;

    @Override
    public void initialize(ValidBirthDate annotation) {
        this.minAge = annotation.minAge();
        this.maxAge = annotation.maxAge();
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        LocalDate today = LocalDate.now();
        if (!value.isBefore(today)) {
            return false;
        }
        int age = Period.between(value, today).getYears();
        return age >= minAge && age <= maxAge;
    }
}
