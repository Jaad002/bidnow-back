package com.daj.backend.domain.ports.bidports.in;

import com.daj.backend.domain.models.Bid;

import java.util.List;
import java.util.function.Function;

public interface BidGetAllByArticle extends Function<Long, List<Bid>> {
}
