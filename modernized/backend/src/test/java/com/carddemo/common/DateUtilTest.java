package com.carddemo.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DateUtilTest {

    @Test
    void validatesLikeCeedays() {
        assertThat(DateUtil.validate("2024-02-29", "YYYY-MM-DD").isValid()).isTrue();
        assertThat(DateUtil.validate("2023-02-29", "YYYY-MM-DD").isValid()).isFalse();
        assertThat(DateUtil.validate("2023-13-01", "YYYY-MM-DD").isValid()).isFalse();
        assertThat(DateUtil.validate("20230115", "YYYYMMDD").isValid()).isTrue();
        assertThat(DateUtil.isValidIsoDate("2023-1-15")).isFalse();
    }

    @Test
    void dateEditsFromCsutldpy() {
        assertThat(DateEdits.editYear("Open Date", "1899")).isNotNull();
        assertThat(DateEdits.editYear("Open Date", "2001")).isNull();
        assertThat(DateEdits.editMonth("Open Date", "13")).isNotNull();
        assertThat(DateEdits.editDateCcyymmdd("Open Date", "2023", "02", "29")).isNotNull();
        assertThat(DateEdits.editDateCcyymmdd("Open Date", "2024", "02", "29")).isNull();
        assertThat(DateEdits.editDateOfBirth("Date of Birth", LocalDate.of(2999, 1, 1), LocalDate.of(2024, 1, 1)))
                .isNotNull();
    }

    @Test
    void cobolNumericEdits() {
        assertThat(Cobol.signedAmount(new java.math.BigDecimal("504.77"))).isEqualTo("+00000504.77");
        assertThat(Cobol.isNumeric("12a")).isFalse();
        assertThat(Cobol.isBlank("   ")).isTrue();
    }
}
