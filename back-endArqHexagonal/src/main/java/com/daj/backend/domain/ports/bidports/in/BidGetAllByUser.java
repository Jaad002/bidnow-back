package com.daj.backend.domain.ports.bidports.in;

import com.daj.backend.domain.models.Bid;

import java.util.List;
import java.util.function.Function;

public interface BidGetAllByUser extends Function<Long, List<Bid>> {
}
