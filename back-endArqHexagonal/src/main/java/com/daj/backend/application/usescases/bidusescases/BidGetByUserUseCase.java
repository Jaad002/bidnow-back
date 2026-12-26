package com.daj.backend.application.usescases.bidusescases;

import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.bidports.in.BidGetAllByUser;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class BidGetByUserUseCase implements BidGetAllByUser{

    private final BidRepository bidRepository;
    private final UserRepository userRepository;

    @Override
    public List<Bid> apply(Long aLong) {
        userRepository.getUser(aLong)
                .orElseThrow(() -> new UserNotFoundException(aLong));
        return bidRepository.findByUser(aLong);
    }
}