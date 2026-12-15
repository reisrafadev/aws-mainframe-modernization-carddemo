package com.carddemo.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

/** TRAN-CAT-RECORD (app/cpy/CVTRA04Y.cpy). */
@Entity
@Table(name = "transaction_category")
@IdClass(TransactionCategoryId.class)
public class TransactionCategory {

    @Id
    private String tranTypeCd;
    @Id
    private Integer tranCatCd;
    private String description;

    public TransactionCategory() {
    }

    public TransactionCategory(String tranTypeCd, Integer tranCatCd, String description) {
        this.tranTypeCd = tranTypeCd;
        this.tranCatCd = tranCatCd;
        this.description = description;
    }

    public String getTranTypeCd() { return tranTypeCd; }
    public Integer getTranCatCd() { return tranCatCd; }
    public String getDescription() { return description; }
}
