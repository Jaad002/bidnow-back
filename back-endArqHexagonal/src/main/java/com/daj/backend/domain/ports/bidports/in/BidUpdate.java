package com.daj.backend.domain.ports.bidports.in;

import com.daj.backend.domain.models.Bid;

import java.util.function.BiFunction;

public interface BidUpdate extends BiFunction<Long,Bid, Bid> {
}
