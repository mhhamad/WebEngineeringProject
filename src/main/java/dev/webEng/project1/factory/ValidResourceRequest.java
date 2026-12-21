package dev.webEng.project1.factory;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ResourceRequestValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidResourceRequest {

    String message() default "Invalid resource request";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
