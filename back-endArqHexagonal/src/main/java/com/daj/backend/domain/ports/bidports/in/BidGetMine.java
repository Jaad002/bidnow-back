package com.daj.backend.domain.ports.bidports.in;

import com.daj.backend.domain.models.MyBid;

import java.util.List;

public interface BidGetMine {
    List<MyBid> apply(Long userId);
}
