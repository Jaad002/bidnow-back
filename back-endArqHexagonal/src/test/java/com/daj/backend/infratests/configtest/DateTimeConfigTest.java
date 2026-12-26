package com.daj.backend.infratests.configtest;

import com.daj.backend.infra.config.DateTimeConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DateTimeConfigTest {

    private static final LocalDateTime HALF_PAST_NINE = LocalDateTime.of(2027, 1, 5, 9, 30);

    private final TimeZone original = TimeZone.getDefault();
    private final DateTimeConfig config = new DateTimeConfig();
    private final JsonMapper mapper = JsonMapper.builder().addModule(config.datesWithOffset()).build();

    @BeforeEach
    void theServerIsInMadrid() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Madrid"));
    }

    @AfterEach
    void restore() {
        TimeZone.setDefault(original);
    }

    @Test
    void datesGoOutWithTheirOffsetInWinterAndSummer() {
        assertThat(mapper.writeValueAsString(HALF_PAST_NINE)).isEqualTo("\"2027-01-05T09:30:00+01:00\"");
        assertThat(mapper.writeValueAsString(HALF_PAST_NINE.withMonth(7))).isEqualTo("\"2027-07-05T09:30:00+02:00\"");
    }

    @ParameterizedTest
    @ValueSource(strings = {"2027-01-05T08:30:00Z", "2027-01-05T08:30:00.000Z", "2027-01-05T08:30:00+00:00", "2027-01-05T09:30", "2027-01-05T09:30:00"})
    void theSameMomentIsUnderstoodHoweverItIsWritten(String text) {
        assertThat(mapper.readValue('"' + text + '"', LocalDateTime.class)).isEqualTo(HALF_PAST_NINE);
        assertThat(config.formDate().convert(text)).isEqualTo(HALF_PAST_NINE);
    }

    @Test
    void emptyIsNoDateAndNonsenseIsAnError() {
        assertThat(mapper.readValue("\"\"", LocalDateTime.class)).isNull();
        assertThat(config.formDate().convert(" ")).isNull();
        assertThatThrownBy(() -> mapper.readValue("\"mañana\"", LocalDateTime.class)).isInstanceOf(JacksonException.class);
    }
}
