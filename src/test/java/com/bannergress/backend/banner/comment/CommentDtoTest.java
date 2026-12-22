package com.bannergress.backend.banner.comment;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class CommentDtoTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @CsvSource({
        "text, , , true",
        "text, , 5, true",
        ", , 5, true",
        "'', unrestricted, , true",
        ", , , false",
        "' ', , , false",
        ", , 6, false",
    })
    void requiresTextOrRating(String comment, RoundTheClockType roundTheClock, Integer overall, boolean valid) {
        CommentDto dto = new CommentDto(null, comment, null, null, roundTheClock, overall, null, null);

        assertThat(validator.validate(dto).isEmpty()).isEqualTo(valid);
    }
}
