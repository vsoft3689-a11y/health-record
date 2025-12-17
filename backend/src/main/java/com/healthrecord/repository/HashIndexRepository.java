package com.healthrecord.repository;

import com.healthrecord.model.HashIndex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HashIndexRepository extends JpaRepository<HashIndex, Long> {
    Optional<HashIndex> findByFileHash(String fileHash);
    boolean existsByFileHash(String fileHash);
}

