package com.carddemo.card;

import com.carddemo.domain.Card;
import java.util.List;

public final class CardDtos {

    private CardDtos() {
    }

    /** One COCRDLI row: ACCTNOn / CRDNUMn / CRDSTSn. */
    public record CardRow(Long accountId, String cardNumber, String activeStatus) {
        public static CardRow of(Card c) {
            return new CardRow(c.getAcctId(), c.getCardNum(), c.getActiveStatus());
        }
    }

    public record CardPage(List<CardRow> cards, int page, boolean hasNextPage, boolean hasPreviousPage,
                           String message) {
    }

    /** COCRDSL / COCRDUP fields. */
    public record CardDetails(Long accountId, String cardNumber, String embossedName, String activeStatus,
                              String expiryMonth, String expiryYear, String expiryDay, long version) {
        public static CardDetails of(Card c) {
            String month = c.getExpirationDate() == null ? "" : String.format("%02d", c.getExpirationDate().getMonthValue());
            String year = c.getExpirationDate() == null ? "" : String.valueOf(c.getExpirationDate().getYear());
            String day = c.getExpirationDate() == null ? "" : String.format("%02d", c.getExpirationDate().getDayOfMonth());
            return new CardDetails(c.getAcctId(), c.getCardNum(), c.getEmbossedName(), c.getActiveStatus(), month,
                    year, day, c.getVersion());
        }
    }

    public record CardUpdateRequest(String accountId, String embossedName, String activeStatus, String expiryMonth,
                                    String expiryYear, Long version) {
    }
}
