package com.healthrecord.repository;

import com.healthrecord.model.AccessPermission;
import com.healthrecord.model.HealthRecord;
import com.healthrecord.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccessPermissionRepository extends JpaRepository<AccessPermission, Long> {
    List<AccessPermission> findByDoctorAndIsActiveTrue(User doctor);
    Optional<AccessPermission> findByRecordAndDoctor(HealthRecord record, User doctor);
    boolean existsByRecordAndDoctorAndIsActiveTrue(HealthRecord record, User doctor);
}

