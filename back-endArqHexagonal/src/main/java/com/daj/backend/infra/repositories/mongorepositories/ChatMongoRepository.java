package com.daj.backend.infra.repositories.mongorepositories;

import com.daj.backend.infra.documents.ChatDocument;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMongoRepository extends MongoRepository<ChatDocument, String> {
    List<ChatDocument> findByArticleIdOrderByTimestampAsc(Long articleId);
}