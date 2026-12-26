package com.daj.backend.infra.dto.emaildto;

import java.util.List;

public record SendGridRequest(
        List<Personalization> personalizations,
        From from,
        String subject,
        List<Content> content
) {

    public record Personalization(List<To> to) {}
    public record To(String email) {}
    public record From(String email) {}
    public record Content(String type, String value) {}


    public static SendGridRequest create(String fromEmail, String toEmail, String subject, String body) {
        return new SendGridRequest(
                List.of(new Personalization(List.of(new To(toEmail)))),
                new From(fromEmail),
                subject,
                List.of(new Content("text/html", body))
        );
    }
}