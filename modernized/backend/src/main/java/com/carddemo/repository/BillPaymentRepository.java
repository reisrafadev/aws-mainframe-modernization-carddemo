package com.carddemo.repository;

import com.carddemo.domain.BillPayment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillPaymentRepository extends JpaRepository<BillPayment, Long> {

    List<BillPayment> findByAcctIdOrderByPaymentTsDesc(Long acctId);
}
