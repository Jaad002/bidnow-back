package com.daj.backend.infra.repositories.external;

import com.daj.backend.infra.config.SendGridConfig;
import com.daj.backend.infra.dto.emaildto.SendGridRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "sendgrid", url = "${app.email-provider.url}", configuration = SendGridConfig.class)
public interface EmailClient {

    @PostMapping("/v3/mail/send")
    void sendEmail(@RequestBody SendGridRequest request);
}

