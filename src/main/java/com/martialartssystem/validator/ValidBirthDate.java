package com.martialartssystem.validator;

import com.martialartssystem.constant.AppConstants;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = BirthDateValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidBirthDate {

    String message() default "Ngày sinh không hợp lệ (độ tuổi phải từ 4 đến 100 tuổi).";

    int minAge() default AppConstants.MIN_USER_AGE_YEARS;

    int maxAge() default AppConstants.MAX_USER_AGE_YEARS;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
