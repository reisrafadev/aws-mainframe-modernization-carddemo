package com.carddemo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DALYTRAN-RECORD (app/cpy/CVTRA06Y.cpy), staging input of CBTRN01C / CBTRN02C. */
@Entity
@Table(name = "daily_transaction")
public class DailyTransaction {

    @Id
    @Column(name = "tran_id")
    private String tranId;
    private String tranTypeCd;
    private Integer tranCatCd;
    private String source;
    private String description;
    private BigDecimal amount;
    private Long merchantId;
    private String merchantName;
    private String merchantCity;
    private String merchantZip;
    private String cardNum;
    private LocalDateTime origTs;
    private LocalDateTime procTs;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_POSTED = "POSTED";
    public static final String STATUS_REJECTED = "REJECTED";

    private String status = STATUS_PENDING;
    private Integer rejectCode;
    private String rejectReason;
    private LocalDateTime processedAt;

    public String getTranId() { return tranId; }
    public void setTranId(String tranId) { this.tranId = tranId; }
    public String getTranTypeCd() { return tranTypeCd; }
    public void setTranTypeCd(String tranTypeCd) { this.tranTypeCd = tranTypeCd; }
    public Integer getTranCatCd() { return tranCatCd; }
    public void setTranCatCd(Integer tranCatCd) { this.tranCatCd = tranCatCd; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
    public String getMerchantName() { return merchantName; }
    public void setMerchantName(String merchantName) { this.merchantName = merchantName; }
    public String getMerchantCity() { return merchantCity; }
    public void setMerchantCity(String merchantCity) { this.merchantCity = merchantCity; }
    public String getMerchantZip() { return merchantZip; }
    public void setMerchantZip(String merchantZip) { this.merchantZip = merchantZip; }
    public String getCardNum() { return cardNum; }
    public void setCardNum(String cardNum) { this.cardNum = cardNum; }
    public LocalDateTime getOrigTs() { return origTs; }
    public void setOrigTs(LocalDateTime origTs) { this.origTs = origTs; }
    public LocalDateTime getProcTs() { return procTs; }
    public void setProcTs(LocalDateTime procTs) { this.procTs = procTs; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getRejectCode() { return rejectCode; }
    public void setRejectCode(Integer rejectCode) { this.rejectCode = rejectCode; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
}
