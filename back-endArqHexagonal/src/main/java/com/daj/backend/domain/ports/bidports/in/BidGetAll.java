package com.daj.backend.domain.ports.bidports.in;

import com.daj.backend.domain.models.Bid;

import java.util.List;
import java.util.function.Supplier;

public interface BidGetAll extends Supplier<List<Bid>> {
}
