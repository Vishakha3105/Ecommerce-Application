package com.ecommerce.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NoScriptValidator.class)
@Documented
public @interface NoScript {
    String message() default "Script tags are not allowed";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}