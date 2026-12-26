package com.daj.backend.domain.ports.bidports.in;

import com.daj.backend.domain.models.Bid;

import java.util.function.Function;

public interface BidCreate extends Function<Bid,Bid> {
}
