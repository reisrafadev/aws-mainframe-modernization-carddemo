package com.carddemo.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** TRAN-CAT-BAL-RECORD (app/cpy/CVTRA01Y.cpy). */
@Entity
@Table(name = "transaction_category_balance")
@IdClass(TransactionCategoryBalanceId.class)
public class TransactionCategoryBalance {

    @Id
    private Long acctId;
    @Id
    private String tranTypeCd;
    @Id
    private Integer tranCatCd;
    private BigDecimal balance = BigDecimal.ZERO;

    public TransactionCategoryBalance() {
    }

    public TransactionCategoryBalance(Long acctId, String tranTypeCd, Integer tranCatCd, BigDecimal balance) {
        this.acctId = acctId;
        this.tranTypeCd = tranTypeCd;
        this.tranCatCd = tranCatCd;
        this.balance = balance;
    }

    public Long getAcctId() { return acctId; }
    public String getTranTypeCd() { return tranTypeCd; }
    public Integer getTranCatCd() { return tranCatCd; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
