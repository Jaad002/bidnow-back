package com.daj.backend.application.usescases.bidusescases;


import com.daj.backend.domain.exceptions.BidNotFoundException;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.bidports.in.BidGet;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class BidGetUseCase implements BidGet {

    private final BidRepository bidRepository;

    @Override
    public Bid apply(Long aLong) {
        return bidRepository.getBid(aLong)
                .orElseThrow(BidNotFoundException::new);
    }
}
