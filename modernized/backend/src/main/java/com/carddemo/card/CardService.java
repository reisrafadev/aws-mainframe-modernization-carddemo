package com.carddemo.card;

import com.carddemo.card.CardDtos.CardDetails;
import com.carddemo.card.CardDtos.CardPage;
import com.carddemo.card.CardDtos.CardRow;
import com.carddemo.card.CardDtos.CardUpdateRequest;
import com.carddemo.common.BusinessException;
import com.carddemo.common.Cobol;
import com.carddemo.domain.Card;
import com.carddemo.repository.CardRepository;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ports of COCRDLIC (list), COCRDSLC (detail) and COCRDUPC (update). */
@Service
public class CardService {

    /** WS-MAX-SCREEN-LINES of COCRDLIC. */
    public static final int PAGE_SIZE = 7;

    public static final String MSG_NO_RECORDS = "NO RECORDS FOUND FOR THIS SEARCH CONDITION.";
    public static final String MSG_NOT_FOUND = "Did not find cards for this search condition";
    public static final String MSG_CHANGES_VALIDATED = "Changes validated.Press F5 to save";
    public static final String MSG_CHANGES_COMMITTED = "Changes committed to database";
    public static final String MSG_NO_CHANGES = "No change detected with respect to values fetched.";
    public static final String MSG_CHANGED_BY_OTHER = "Record changed by some one else. Please review";

    private final CardRepository cards;

    public CardService(CardRepository cards) {
        this.cards = cards;
    }

    /** COCRDLIC 2200-EDIT-INPUTS + 9000-READ-FORWARD / 9500-FILTER-RECORDS. */
    @Transactional(readOnly = true)
    public CardPage list(String accountFilter, String cardFilter, int page) {
        Long acctId = null;
        String cardNum = null;
        if (!isBlankOrZero(accountFilter)) {
            String v = accountFilter.strip();
            if (v.length() > 11 || !Cobol.isNumeric(v)) {
                throw BusinessException.badRequest("ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER", "accountId");
            }
            acctId = Long.parseLong(v);
        }
        if (!isBlankOrZero(cardFilter)) {
            String v = cardFilter.strip();
            if (v.length() > 16 || !Cobol.isNumeric(v)) {
                throw BusinessException.badRequest("CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER", "cardNumber");
            }
            cardNum = String.format("%16s", v).replace(' ', '0');
        }
        int pageIndex = Math.max(page, 1) - 1;
        Page<Card> result = cards.search(acctId, cardNum, PageRequest.of(pageIndex, PAGE_SIZE));
        String message = result.isEmpty() ? MSG_NO_RECORDS : null;
        return new CardPage(result.map(CardRow::of).getContent(), pageIndex + 1, result.hasNext(),
                result.hasPrevious(), message);
    }

    /** COCRDSLC 2200-EDIT-MAP-INPUTS + 9100-GETCARD-BYACCTCARD. */
    @Transactional(readOnly = true)
    public CardDetails detail(String accountId, String cardNumber) {
        if (Cobol.isBlank(accountId) && Cobol.isBlank(cardNumber)) {
            throw BusinessException.badRequest("No input received", "accountId");
        }
        long acct = editDetailAccount(accountId);
        String card = editDetailCard(cardNumber);
        return CardDetails.of(find(acct, card));
    }

    /** COCRDUPC ENTER: edits only. */
    @Transactional(readOnly = true)
    public void validateUpdate(String cardNumber, CardUpdateRequest request) {
        Card card = loadForUpdate(cardNumber, request);
        editChanges(card, request);
    }

    /** COCRDUPC F5: 9200-WRITE-PROCESSING. */
    @Transactional
    public CardDetails update(String cardNumber, CardUpdateRequest request) {
        Card card = loadForUpdate(cardNumber, request);
        if (request.version() != null && request.version() != card.getVersion()) {
            throw BusinessException.conflict(MSG_CHANGED_BY_OTHER);
        }
        editChanges(card, request);
        int month = Integer.parseInt(request.expiryMonth().strip());
        int year = Integer.parseInt(request.expiryYear().strip());
        int day = card.getExpirationDate() == null ? 1 : card.getExpirationDate().getDayOfMonth();
        card.setEmbossedName(request.embossedName().strip());
        card.setActiveStatus(request.activeStatus().strip());
        card.setExpirationDate(safeDate(year, month, day));
        cards.saveAndFlush(card);
        return CardDetails.of(card);
    }

    private Card loadForUpdate(String cardNumber, CardUpdateRequest request) {
        long acct = editUpdateAccount(request.accountId());
        String card = editUpdateCard(cardNumber);
        return find(acct, card);
    }

    /** COCRDUPC 1230..1260 edits, preceded by the "no change" check. */
    private void editChanges(Card card, CardUpdateRequest r) {
        boolean unchanged = Objects.equals(trimUpper(card.getEmbossedName()), trimUpper(r.embossedName()))
                && Objects.equals(trimUpper(card.getActiveStatus()), trimUpper(r.activeStatus()))
                && sameNumber(card.getExpirationDate() == null ? null : card.getExpirationDate().getMonthValue(),
                r.expiryMonth())
                && sameNumber(card.getExpirationDate() == null ? null : card.getExpirationDate().getYear(),
                r.expiryYear());
        if (unchanged) {
            throw BusinessException.badRequest(MSG_NO_CHANGES);
        }
        String name = r.embossedName();
        if (Cobol.isBlank(name) || name.strip().chars().allMatch(ch -> ch == '0')) {
            throw BusinessException.badRequest("Card name not provided", "embossedName");
        }
        if (!Cobol.isAlphaOrSpaces(name) || name.length() > 50) {
            throw BusinessException.badRequest("Card name can only contain alphabets and spaces", "embossedName");
        }
        String status = r.activeStatus() == null ? "" : r.activeStatus().strip();
        if (!status.equals("Y") && !status.equals("N")) {
            throw BusinessException.badRequest("Card Active Status must be Y or N", "activeStatus");
        }
        String month = r.expiryMonth() == null ? "" : r.expiryMonth().strip();
        if (!Cobol.isNumeric(month) || month.length() > 2 || Integer.parseInt(month) < 1 || Integer.parseInt(month) > 12) {
            throw BusinessException.badRequest("Card expiry month must be between 1 and 12", "expiryMonth");
        }
        String year = r.expiryYear() == null ? "" : r.expiryYear().strip();
        if (!Cobol.isNumeric(year) || year.length() != 4 || Integer.parseInt(year) < 1950
                || Integer.parseInt(year) > 2099) {
            throw BusinessException.badRequest("Invalid card expiry year", "expiryYear");
        }
    }

    private Card find(long acct, String cardNum) {
        Card card = cards.findById(cardNum).orElseThrow(() -> BusinessException.notFound(MSG_NOT_FOUND, "cardNumber"));
        if (card.getAcctId() != acct) {
            throw BusinessException.notFound(MSG_NOT_FOUND, "cardNumber");
        }
        return card;
    }

    private long editDetailAccount(String value) {
        if (Cobol.isBlank(value)) {
            throw BusinessException.badRequest("Account number not provided", "accountId");
        }
        String v = value.strip();
        if (v.length() > 11 || !Cobol.isNumeric(v) || Long.parseLong(v) == 0) {
            throw BusinessException.badRequest("Account number must be a non zero 11 digit number", "accountId");
        }
        return Long.parseLong(v);
    }

    private String editDetailCard(String value) {
        if (Cobol.isBlank(value)) {
            throw BusinessException.badRequest("Card number not provided", "cardNumber");
        }
        String v = value.strip();
        if (v.length() != 16 || !Cobol.isNumeric(v)) {
            throw BusinessException.badRequest("Card number if supplied must be a 16 digit number", "cardNumber");
        }
        return v;
    }

    /** COCRDUPC 1210-EDIT-ACCOUNT. */
    private long editUpdateAccount(String value) {
        if (isBlankOrZero(value)) {
            throw BusinessException.badRequest("Account number not provided", "accountId");
        }
        String v = value.strip();
        if (v.length() > 11 || !Cobol.isNumeric(v)) {
            throw BusinessException.badRequest("ACCOUNT FILTER,IF SUPPLIED MUST BE A 11 DIGIT NUMBER", "accountId");
        }
        return Long.parseLong(v);
    }

    /** COCRDUPC 1220-EDIT-CARD. */
    private String editUpdateCard(String value) {
        if (isBlankOrZero(value)) {
            throw BusinessException.badRequest("Card number not provided", "cardNumber");
        }
        String v = value.strip();
        if (v.length() != 16 || !Cobol.isNumeric(v)) {
            throw BusinessException.badRequest("CARD ID FILTER,IF SUPPLIED MUST BE A 16 DIGIT NUMBER", "cardNumber");
        }
        return v;
    }

    private static boolean isBlankOrZero(String value) {
        return Cobol.isBlank(value) || value.strip().chars().allMatch(ch -> ch == '0');
    }

    private static String trimUpper(String value) {
        return value == null ? "" : value.strip().toUpperCase(java.util.Locale.ROOT);
    }

    private static boolean sameNumber(Integer stored, String entered) {
        if (entered == null || !Cobol.isNumeric(entered.strip())) {
            return false;
        }
        return stored != null && stored == Integer.parseInt(entered.strip());
    }

    private static LocalDate safeDate(int year, int month, int day) {
        try {
            return LocalDate.of(year, month, day);
        } catch (DateTimeException ex) {
            return YearMonth.of(year, month).atEndOfMonth();
        }
    }
}
