package com.ecommerce.validation;


import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

public class NoScriptValidator implements ConstraintValidator<NoScript, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        // Remove any HTML/Script content
        String cleaned = Jsoup.clean(value, Safelist.none());
        return cleaned.equals(value);
    }
}