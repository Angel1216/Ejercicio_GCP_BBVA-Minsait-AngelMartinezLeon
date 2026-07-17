package com.bbva.operationalevents.repository;

import com.bbva.operationalevents.entity.OperationalEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OperationalEventRepository
        extends JpaRepository<OperationalEvent, String> {

    List<OperationalEvent> findAllByOrderByEventTimeAscEventIdAsc();

    List<OperationalEvent> findByAccountIdOrderByEventTimeAscEventIdAsc(
            String accountId
    );
}
