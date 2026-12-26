package com.daj.backend.infra.repositories.adapters;

import com.daj.backend.domain.models.PasswordResetToken;
import com.daj.backend.domain.ports.passwordports.out.PasswordResetTokenRepository;
import com.daj.backend.infra.entities.PasswordResetTokenEntity;
import com.daj.backend.infra.repositories.mongorepositories.jparepositories.PasswordResetTokenJPARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PasswordResetTokenJPArepositoryAdapter implements PasswordResetTokenRepository {

    private final PasswordResetTokenJPARepository jpaRepository;

    @Override
    public void save(PasswordResetToken token) {
        jpaRepository.save(new PasswordResetTokenEntity(
                null, token.userId(), token.tokenHash(), token.createdAt(), token.expiresAt()));
    }

    @Override
    public Optional<PasswordResetToken> findByHash(String tokenHash) {
        return jpaRepository.findByTokenHash(tokenHash).map(PasswordResetTokenJPArepositoryAdapter::toModel);
    }

    @Override
    public Optional<PasswordResetToken> findByUser(Long userId) {
        return jpaRepository.findByUserId(userId).map(PasswordResetTokenJPArepositoryAdapter::toModel);
    }

    @Override
    public void deleteByUser(Long userId) {
        jpaRepository.deleteByUserId(userId);
    }

    private static PasswordResetToken toModel(PasswordResetTokenEntity entity) {
        return new PasswordResetToken(
                entity.getUserId(), entity.getTokenHash(), entity.getCreatedAt(), entity.getExpiresAt());
    }
}
