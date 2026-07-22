package com.example.employee_management.validation.validator;

import com.example.employee_management.validation.annotation.StrongPassword;
import jakarta.validation.ConstraintValidator;

public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    @Override
    public boolean isValid(String password, jakarta.validation.ConstraintValidatorContext context) {
        if (password == null)
            return false;

        return password.matches(
                "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$"
        );
    }
}
