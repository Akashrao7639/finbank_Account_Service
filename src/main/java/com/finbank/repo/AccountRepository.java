package com.finbank.repo;

import com.finbank.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account,Long> {


 // Optional<Account> findByAccountNumber(String accountNumber);

  List<Account> findByCustomerId(Long customerId);


 //  boolean  existsByAccountNumber(String accountNumber);


  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT a FROM Account a WHERE a.accountId = :id")
  Optional<Account> findByIdForUpdate(@Param("id") Long id);


}

