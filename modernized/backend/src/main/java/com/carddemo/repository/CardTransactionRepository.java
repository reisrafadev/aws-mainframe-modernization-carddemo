package com.carddemo.repository;

import com.carddemo.domain.CardTransaction;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CardTransactionRepository extends JpaRepository<CardTransaction, String> {

    /** COTRN00C: STARTBR at TRAN-ID (GTEQ) then READNEXT. */
    Page<CardTransaction> findByTranIdGreaterThanEqualOrderByTranId(String tranId, Pageable pageable);

    /**
     * COTRN02C / COBIL00C: STARTBR with HIGH-VALUES + READPREV gives the highest TRAN-ID, which is
     * incremented to build the next id. Only purely numeric ids take part (interest ids from CBACT04C
     * start with a date).
     */
    @Query(value = "select max(tran_id) from card_transaction where tran_id not like '%-%'", nativeQuery = true)
    Optional<String> findMaxNumericTranId();

    Optional<CardTransaction> findFirstByOrderByTranIdDesc();

    /** CBTRN03C: TRAN-PROC-TS(1:10) between start and end date, grouped by card. */
    @Query("""
            select t from CardTransaction t
            where t.procTs >= :from and t.procTs < :to
            order by t.cardNum, t.tranId
            """)
    List<CardTransaction> findForReport(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    List<CardTransaction> findByCardNumOrderByTranId(String cardNum);

    List<CardTransaction> findByTranIdStartingWith(String prefix);
}
