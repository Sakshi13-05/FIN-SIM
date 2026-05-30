package com.finsim.repository;

import com.finsim.model.Transaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUsernameOrderByCreatedAtDesc(String username);
}
