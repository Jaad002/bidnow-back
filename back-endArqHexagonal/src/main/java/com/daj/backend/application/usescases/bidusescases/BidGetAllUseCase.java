package com.daj.backend.application.usescases.bidusescases;

import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.bidports.in.BidGetAll;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@AllArgsConstructor
@Service
public class BidGetAllUseCase implements BidGetAll {
    private final BidRepository bidRepository;

    @Override
    public List<Bid> get() {
        return bidRepository.getAll();
    }
}
