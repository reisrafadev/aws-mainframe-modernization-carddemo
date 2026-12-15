package com.carddemo.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Ledger entry of a COBIL00C online bill payment. */
@Entity
@Table(name = "bill_payment")
public class BillPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;
    private Long acctId;
    private String cardNum;
    private String tranId;
    private BigDecimal amount;
    private LocalDateTime paymentTs;
    private String usrId;

    public Long getPaymentId() { return paymentId; }
    public Long getAcctId() { return acctId; }
    public void setAcctId(Long acctId) { this.acctId = acctId; }
    public String getCardNum() { return cardNum; }
    public void setCardNum(String cardNum) { this.cardNum = cardNum; }
    public String getTranId() { return tranId; }
    public void setTranId(String tranId) { this.tranId = tranId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getPaymentTs() { return paymentTs; }
    public void setPaymentTs(LocalDateTime paymentTs) { this.paymentTs = paymentTs; }
    public String getUsrId() { return usrId; }
    public void setUsrId(String usrId) { this.usrId = usrId; }
}
