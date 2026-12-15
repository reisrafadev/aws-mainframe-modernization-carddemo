package com.carddemo.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** DIS-GROUP-RECORD (app/cpy/CVTRA02Y.cpy): interest rate per account group / type / category. */
@Entity
@Table(name = "disclosure_group")
@IdClass(DisclosureGroupId.class)
public class DisclosureGroup {

    @Id
    private String acctGroupId;
    @Id
    private String tranTypeCd;
    @Id
    private Integer tranCatCd;
    private BigDecimal intRate = BigDecimal.ZERO;

    public DisclosureGroup() {
    }

    public DisclosureGroup(String acctGroupId, String tranTypeCd, Integer tranCatCd, BigDecimal intRate) {
        this.acctGroupId = acctGroupId;
        this.tranTypeCd = tranTypeCd;
        this.tranCatCd = tranCatCd;
        this.intRate = intRate;
    }

    public String getAcctGroupId() { return acctGroupId; }
    public String getTranTypeCd() { return tranTypeCd; }
    public Integer getTranCatCd() { return tranCatCd; }
    public BigDecimal getIntRate() { return intRate; }
}
