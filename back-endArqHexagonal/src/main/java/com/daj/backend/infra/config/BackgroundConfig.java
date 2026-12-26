package com.daj.backend.infra.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Activa @Async (correos en segundo plano) y @Scheduled (cierre de subastas). */
@Configuration
@EnableAsync
@EnableScheduling
public class BackgroundConfig {
}
