package com.daj.backend.infra.jobs;

import com.daj.backend.domain.ports.articleports.in.ArticleCloseExpired;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Cada poco tiempo cierra las subastas que ya han terminado. */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuctionClosingJob {

    private final ArticleCloseExpired articleCloseExpired;

    @Scheduled(initialDelayString = "${app.auctions.close-every}", fixedDelayString = "${app.auctions.close-every}")
    public void closeExpiredAuctions() {
        int closed = articleCloseExpired.apply();
        if (closed > 0) {
            log.info("Subastas cerradas: {}", closed);
        }
    }
}
