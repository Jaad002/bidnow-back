package com.daj.backend.infra.repositories.mongorepositories.jparepositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.daj.backend.infra.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserJPArepository extends JpaRepository<UserEntity,Long> {
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    Optional<UserEntity> findByEmail(String email);

    Page<UserEntity> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(String username, String email, Pageable pageable);

    @Query("SELECT DISTINCT b.user FROM BidEntity b WHERE b.article.id = :articleId")
    List<UserEntity> findUsersByArticleId(@Param("articleId") Long articleId);
}
