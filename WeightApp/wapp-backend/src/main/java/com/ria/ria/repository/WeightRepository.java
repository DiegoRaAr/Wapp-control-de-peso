package com.ria.ria.repository;

import com.ria.ria.entities.WeightEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WeightRepository extends JpaRepository<WeightEntity, Long> {
    List<WeightEntity> findByUserId(Long userId);
    Optional<WeightEntity> findByUserIdAndDate(Long userId, LocalDate date);
}
