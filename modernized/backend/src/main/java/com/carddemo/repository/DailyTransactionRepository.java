package com.carddemo.repository;

import com.carddemo.domain.DailyTransaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailyTransactionRepository extends JpaRepository<DailyTransaction, String> {

    List<DailyTransaction> findByStatusOrderByTranId(String status);

    long countByStatus(String status);
}
