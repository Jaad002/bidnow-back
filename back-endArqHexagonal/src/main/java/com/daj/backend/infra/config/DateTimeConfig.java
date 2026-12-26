package com.daj.backend.infra.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;

/**
 * Dentro se trabaja con la hora del servidor (Madrid); hacia fuera, las fechas llevan su desfase:
 * "2027-01-05T09:30:00+01:00". Así cada navegador enseña la hora correcta de donde está.
 * Al recibir, vale con desfase o sin él; sin él se entiende hora del servidor.
 */
@Configuration
public class DateTimeConfig {

    static String write(LocalDateTime date) {
        return DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(date.atZone(ZoneId.systemDefault()));
    }

    static LocalDateTime read(String text) {
        TemporalAccessor date = DateTimeFormatter.ISO_DATE_TIME
                .parseBest(text.trim(), ZonedDateTime::from, OffsetDateTime::from, LocalDateTime::from);
        return switch (date) {
            case ZonedDateTime zoned -> zoned.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
            case OffsetDateTime offset -> offset.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
            default -> LocalDateTime.from(date);
        };
    }

    /** Para el JSON, tanto de la API como del chat. */
    @Bean
    public JacksonModule datesWithOffset() {
        return new SimpleModule("fechas-con-desfase")
                .addSerializer(LocalDateTime.class, new ValueSerializer<>() {
                    @Override
                    public void serialize(LocalDateTime date, JsonGenerator json, SerializationContext context) {
                        json.writeString(write(date));
                    }
                })
                .addDeserializer(LocalDateTime.class, new ValueDeserializer<>() {
                    @Override
                    public LocalDateTime deserialize(JsonParser json, DeserializationContext context) throws JacksonException {
                        String text = json.getValueAsString("");
                        try {
                            return text.isBlank() ? null : read(text);
                        } catch (DateTimeException e) {
                            return (LocalDateTime) context.handleWeirdStringValue(LocalDateTime.class, text, "fecha no válida");
                        }
                    }
                });
    }

    /** Para los formularios con foto, que no son JSON. */
    @Bean
    public Converter<String, LocalDateTime> formDate() {
        return new Converter<>() {
            @Override
            public LocalDateTime convert(String text) {
                return text.isBlank() ? null : read(text);
            }
        };
    }
}
