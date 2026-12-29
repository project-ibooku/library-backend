package org.duckdns.ibooku.dto.request.user;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** 달력에 있는 날짜이고 오늘(한국 시간)보다 뒤가 아닌 yyyyMMdd. 형식 자체는 @Pattern이 확인한다. */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = BirthDate.Validator.class)
public @interface BirthDate {
    String message() default "실제로 있는 지난 날짜여야 합니다";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<BirthDate, String> {
        private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuuMMdd").withResolverStyle(ResolverStyle.STRICT);

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null || !value.matches("\\d{8}")) {
                return true;
            }
            try {
                return !LocalDate.parse(value, FORMAT).isAfter(LocalDate.now(ZoneId.of("Asia/Seoul")));
            } catch (DateTimeParseException e) {
                return false;
            }
        }
    }
}
