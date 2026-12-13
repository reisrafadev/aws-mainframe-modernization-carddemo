package com.carddemo.repository;

import com.carddemo.domain.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CardRepository extends JpaRepository<Card, String> {

    /** COCRDLIC 9500-FILTER-RECORDS: optional account and card filters, browse in card-number order. */
    @Query("""
            select c from Card c
            where (:acctId is null or c.acctId = :acctId)
              and (:cardNum is null or c.cardNum = :cardNum)
            order by c.cardNum
            """)
    Page<Card> search(@Param("acctId") Long acctId, @Param("cardNum") String cardNum, Pageable pageable);
}
