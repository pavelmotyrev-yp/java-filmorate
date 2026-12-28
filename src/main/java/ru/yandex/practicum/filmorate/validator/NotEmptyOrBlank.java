package ru.yandex.practicum.filmorate.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NotEmptyOrBlankValidator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NotEmptyOrBlank {
    String message() default "поле не может быть пустым или состоять только из пробелов";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
