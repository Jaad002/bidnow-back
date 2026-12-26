package com.daj.backend.infra.repositories.mongorepositories.jparepositories;

import com.daj.backend.infra.entities.NotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationJPARepository extends JpaRepository<NotificationEntity, Long> {
}
