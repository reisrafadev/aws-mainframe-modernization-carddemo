package com.carddemo.transaction;

import com.carddemo.common.BusinessException;
import com.carddemo.common.Cobol;
import com.carddemo.common.DateUtil;
import com.carddemo.domain.CardTransaction;
import com.carddemo.domain.CardXref;
import com.carddemo.repository.CardTransactionRepository;
import com.carddemo.repository.CardXrefRepository;
import com.carddemo.transaction.TransactionDtos.TransactionAddRequest;
import com.carddemo.transaction.TransactionDtos.TransactionDetails;
import com.carddemo.transaction.TransactionDtos.TransactionPage;
import com.carddemo.transaction.TransactionDtos.TransactionRow;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ports of COTRN00C (list), COTRN01C (view) and COTRN02C (add). */
@Service
public class TransactionService {

    /** COTRN00 shows 10 rows per page. */
    public static final int PAGE_SIZE = 10;

    private final CardTransactionRepository transactions;
    private final CardXrefRepository xrefs;

    public TransactionService(CardTransactionRepository transactions, CardXrefRepository xrefs) {
        this.transactions = transactions;
        this.xrefs = xrefs;
    }

    /** COTRN00C PROCESS-PAGE-FORWARD starting at TRNIDINI. */
    @Transactional(readOnly = true)
    public TransactionPage list(String startTranId, int page) {
        String start = "";
        if (!Cobol.isBlank(startTranId)) {
            start = startTranId.strip();
            if (!Cobol.isNumeric(start)) {
                throw BusinessException.badRequest("Tran ID must be Numeric ...", "transactionId");
            }
        }
        int pageIndex = Math.max(page, 1) - 1;
        Page<CardTransaction> result = transactions.findByTranIdGreaterThanEqualOrderByTranId(start,
                PageRequest.of(pageIndex, PAGE_SIZE));
        return new TransactionPage(result.map(TransactionRow::of).getContent(), pageIndex + 1, result.hasNext(),
                result.hasPrevious());
    }

    /** COTRN01C PROCESS-ENTER-KEY + READ-TRANSACT-FILE. */
    @Transactional(readOnly = true)
    public TransactionDetails view(String tranId) {
        if (Cobol.isBlank(tranId)) {
            throw BusinessException.badRequest("Tran ID can NOT be empty...", "transactionId");
        }
        return transactions.findById(tranId.strip()).map(TransactionDetails::of)
                .orElseThrow(() -> BusinessException.notFound("Transaction ID NOT found...", "transactionId"));
    }

    /** COTRN02C PROCESS-ENTER-KEY: VALIDATE-INPUT-KEY-FIELDS, VALIDATE-INPUT-DATA-FIELDS, confirmation, ADD-TRANSACTION. */
    @Transactional
    public TransactionDetails add(TransactionAddRequest r) {
        CardXref xref = resolveKey(r);
        validateData(r);
        String confirm = r.confirm() == null ? "" : r.confirm().strip().toUpperCase(java.util.Locale.ROOT);
        switch (confirm) {
            case "Y" -> {
                return TransactionDetails.of(write(r, xref));
            }
            case "", "N" -> throw BusinessException.badRequest("Confirm to add this transaction...", "confirm");
            default -> throw BusinessException.badRequest("Invalid value. Valid values are (Y/N)...", "confirm");
        }
    }

    /** VALIDATE-INPUT-KEY-FIELDS: account id or card number, resolved through the card cross reference. */
    private CardXref resolveKey(TransactionAddRequest r) {
        if (!Cobol.isBlank(r.accountId())) {
            String acct = r.accountId().strip();
            if (!Cobol.isNumeric(acct) || acct.length() > 11) {
                throw BusinessException.badRequest("Account ID must be Numeric...", "accountId");
            }
            return xrefs.findFirstByAcctIdOrderByCardNum(Long.parseLong(acct))
                    .orElseThrow(() -> BusinessException.badRequest("Account ID NOT found...", "accountId"));
        }
        if (!Cobol.isBlank(r.cardNumber())) {
            String card = r.cardNumber().strip();
            if (!Cobol.isNumeric(card) || card.length() > 16) {
                throw BusinessException.badRequest("Card Number must be Numeric...", "cardNumber");
            }
            return xrefs.findById(String.format("%16s", card).replace(' ', '0'))
                    .orElseThrow(() -> BusinessException.badRequest("Card Number NOT found...", "cardNumber"));
        }
        throw BusinessException.badRequest("Account or Card Number must be entered...", "accountId");
    }

    /** VALIDATE-INPUT-DATA-FIELDS. */
    static void validateData(TransactionAddRequest r) {
        required(r.typeCode(), "Type CD can NOT be empty...", "typeCode");
        required(r.categoryCode(), "Category CD can NOT be empty...", "categoryCode");
        required(r.source(), "Source can NOT be empty...", "source");
        required(r.description(), "Description can NOT be empty...", "description");
        required(r.amount(), "Amount can NOT be empty...", "amount");
        required(r.origDate(), "Orig Date can NOT be empty...", "origDate");
        required(r.procDate(), "Proc Date can NOT be empty...", "procDate");
        required(r.merchantId(), "Merchant ID can NOT be empty...", "merchantId");
        required(r.merchantName(), "Merchant Name can NOT be empty...", "merchantName");
        required(r.merchantCity(), "Merchant City can NOT be empty...", "merchantCity");
        required(r.merchantZip(), "Merchant Zip can NOT be empty...", "merchantZip");

        String type = r.typeCode().strip();
        if (!Cobol.isNumeric(type) || type.length() > 2) {
            throw BusinessException.badRequest("Type CD must be Numeric...", "typeCode");
        }
        String cat = r.categoryCode().strip();
        if (!Cobol.isNumeric(cat) || cat.length() > 4) {
            throw BusinessException.badRequest("Category CD must be Numeric...", "categoryCode");
        }
        if (!isAmountFormat(r.amount().strip())) {
            throw BusinessException.badRequest("Amount should be in format -99999999.99", "amount");
        }
        if (!isIsoShape(r.origDate().strip())) {
            throw BusinessException.badRequest("Orig Date should be in format YYYY-MM-DD", "origDate");
        }
        if (!isIsoShape(r.procDate().strip())) {
            throw BusinessException.badRequest("Proc Date should be in format YYYY-MM-DD", "procDate");
        }
        if (!DateUtil.validate(r.origDate().strip(), DateUtil.FORMAT_ISO).isAcceptable()) {
            throw BusinessException.badRequest("Orig Date - Not a valid date...", "origDate");
        }
        if (!DateUtil.validate(r.procDate().strip(), DateUtil.FORMAT_ISO).isAcceptable()) {
            throw BusinessException.badRequest("Proc Date - Not a valid date...", "procDate");
        }
        String merchant = r.merchantId().strip();
        if (!Cobol.isNumeric(merchant) || merchant.length() > 9) {
            throw BusinessException.badRequest("Merchant ID must be Numeric...", "merchantId");
        }
    }

    /** TRNAMTI: sign in position 1, 8 digits, '.', 2 digits (picture +99999999.99). */
    static boolean isAmountFormat(String amount) {
        return amount.length() == 12
                && (amount.charAt(0) == '-' || amount.charAt(0) == '+')
                && Cobol.isNumeric(amount.substring(1, 9))
                && amount.charAt(9) == '.'
                && Cobol.isNumeric(amount.substring(10, 12));
    }

    /** TORIGDTI / TPROCDTI: YYYY-MM-DD with numeric parts and dashes in positions 5 and 8. */
    static boolean isIsoShape(String date) {
        return date.length() == 10
                && Cobol.isNumeric(date.substring(0, 4)) && date.charAt(4) == '-'
                && Cobol.isNumeric(date.substring(5, 7)) && date.charAt(7) == '-'
                && Cobol.isNumeric(date.substring(8, 10));
    }

    private static void required(String value, String message, String field) {
        if (Cobol.isBlank(value)) {
            throw BusinessException.badRequest(message, field);
        }
    }

    private CardTransaction write(TransactionAddRequest r, CardXref xref) {
        CardTransaction t = new CardTransaction();
        t.setTranId(nextTransactionId());
        t.setTranTypeCd(String.format("%2s", r.typeCode().strip()).replace(' ', '0'));
        t.setTranCatCd(Integer.parseInt(r.categoryCode().strip()));
        t.setSource(r.source().strip());
        t.setDescription(r.description().strip());
        t.setAmount(Cobol.numvalC(r.amount()).setScale(2, RoundingMode.DOWN));
        t.setCardNum(xref.getCardNum());
        t.setMerchantId(Long.parseLong(r.merchantId().strip()));
        t.setMerchantName(r.merchantName().strip());
        t.setMerchantCity(r.merchantCity().strip());
        t.setMerchantZip(r.merchantZip().strip());
        t.setOrigTs(LocalDate.parse(r.origDate().strip()).atStartOfDay());
        t.setProcTs(LocalDate.parse(r.procDate().strip()).atStartOfDay());
        return transactions.saveAndFlush(t);
    }

    /** STARTBR HIGH-VALUES / READPREV / ADD 1 TO WS-TRAN-ID-N. */
    public String nextTransactionId() {
        long max = transactions.findMaxNumericTranId().map(String::strip).filter(Cobol::isNumeric)
                .map(Long::parseLong).orElse(0L);
        String next = Cobol.zeroPad(max + 1, 16);
        if (transactions.existsById(next)) {
            throw BusinessException.badRequest("Tran ID already exist...", "transactionId");
        }
        return next;
    }

    static BigDecimal parseAmount(String amount) {
        return Cobol.numvalC(amount).setScale(2, RoundingMode.DOWN);
    }
}
