package com.carddemo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** TRAN-TYPE-RECORD (app/cpy/CVTRA03Y.cpy). */
@Entity
@Table(name = "transaction_type")
public class TransactionType {

    @Id
    @Column(name = "tran_type_cd")
    private String tranTypeCd;
    private String description;

    public TransactionType() {
    }

    public TransactionType(String tranTypeCd, String description) {
        this.tranTypeCd = tranTypeCd;
        this.description = description;
    }

    public String getTranTypeCd() { return tranTypeCd; }
    public void setTranTypeCd(String tranTypeCd) { this.tranTypeCd = tranTypeCd; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
