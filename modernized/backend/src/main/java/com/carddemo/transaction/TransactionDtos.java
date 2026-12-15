package com.carddemo.transaction;

import com.carddemo.common.Cobol;
import com.carddemo.common.DateUtil;
import com.carddemo.domain.CardTransaction;
import java.math.BigDecimal;
import java.util.List;

public final class TransactionDtos {

    private TransactionDtos() {
    }

    /** COTRN00 row: TRNIDnn / TDATEnn (MM/DD/YY) / TDESCnn / TAMTnnn. */
    public record TransactionRow(String transactionId, String date, String description, BigDecimal amount,
                                 String amountFormatted) {
        public static TransactionRow of(CardTransaction t) {
            String date = t.getOrigTs() == null ? "" : DateUtil.MM_DD_YY.format(t.getOrigTs());
            return new TransactionRow(t.getTranId(), date, t.getDescription(), t.getAmount(),
                    Cobol.signedAmount(t.getAmount()));
        }
    }

    public record TransactionPage(List<TransactionRow> transactions, int page, boolean hasNextPage,
                                  boolean hasPreviousPage) {
    }

    /** COTRN01 fields. */
    public record TransactionDetails(String transactionId, String cardNumber, String typeCode, String categoryCode,
                                     String source, String description, BigDecimal amount, String amountFormatted,
                                     String origDate, String procDate, String merchantId, String merchantName,
                                     String merchantCity, String merchantZip) {
        public static TransactionDetails of(CardTransaction t) {
            return new TransactionDetails(t.getTranId(), t.getCardNum(), t.getTranTypeCd(),
                    t.getTranCatCd() == null ? "" : String.format("%04d", t.getTranCatCd()), t.getSource(),
                    t.getDescription(), t.getAmount(), Cobol.signedAmount(t.getAmount()),
                    DateUtil.formatTimestamp(t.getOrigTs()), DateUtil.formatTimestamp(t.getProcTs()),
                    t.getMerchantId() == null ? "" : String.format("%09d", t.getMerchantId()), t.getMerchantName(),
                    t.getMerchantCity(), t.getMerchantZip());
        }
    }

    /** COTRN02 input. */
    public record TransactionAddRequest(String accountId, String cardNumber, String typeCode, String categoryCode,
                                        String source, String description, String amount, String origDate,
                                        String procDate, String merchantId, String merchantName,
                                        String merchantCity, String merchantZip, String confirm) {
    }
}
