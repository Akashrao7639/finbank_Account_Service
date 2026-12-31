package com.finbank.repo;

import com.finbank.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LedgerRepository extends JpaRepository<LedgerEntry,Long> {

    List<LedgerEntry> findByAccountIdOrderByLedgerIdDesc(Long accountId);


}
