package com.daj.backend.infra.repositories.mongorepositories;

import com.daj.backend.infra.documents.ChatReadStatusDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatReadStatusMongoRepository extends MongoRepository<ChatReadStatusDocument, String> {

    Optional<ChatReadStatusDocument> findByUserIdAndArticleId(Long userId, Long articleId);
}
