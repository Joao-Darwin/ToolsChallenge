package com.darwin.payment.repositories;

import com.darwin.payment.models.Transaction;
import com.darwin.payment.models.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {

    List<Transaction> findAllByStatus(TransactionStatus status);
}
