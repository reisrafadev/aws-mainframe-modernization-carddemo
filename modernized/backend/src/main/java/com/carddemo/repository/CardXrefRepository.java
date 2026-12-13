package com.carddemo.repository;

import com.carddemo.domain.CardXref;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardXrefRepository extends JpaRepository<CardXref, String> {

    /** Equivalent of reading the CXACAIX alternate index (key XREF-ACCT-ID): first card of the account. */
    Optional<CardXref> findFirstByAcctIdOrderByCardNum(Long acctId);

    List<CardXref> findAllByOrderByCardNum();
}
