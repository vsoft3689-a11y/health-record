package com.healthrecord.repository;

import com.healthrecord.model.HealthRecord;
import com.healthrecord.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HealthRecordRepository extends JpaRepository<HealthRecord, Long> {
    List<HealthRecord> findByUser(User user);
    Optional<HealthRecord> findByIdAndUser(Long id, User user);
    long count();
}

