package com.carddemo.card;

import com.carddemo.card.CardDtos.CardDetails;
import com.carddemo.card.CardDtos.CardPage;
import com.carddemo.card.CardDtos.CardUpdateRequest;
import com.carddemo.common.ScreenResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** CCLI / COCRDLIC, CCDL / COCRDSLC and CCUP / COCRDUPC. */
@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public CardPage list(@RequestParam(required = false) String accountId,
                         @RequestParam(required = false) String cardNumber,
                         @RequestParam(defaultValue = "1") int page) {
        return cardService.list(accountId, cardNumber, page);
    }

    @GetMapping("/{cardNumber}")
    public ScreenResponse<CardDetails> detail(@PathVariable String cardNumber,
                                              @RequestParam(required = false) String accountId) {
        return ScreenResponse.info(cardService.detail(accountId, cardNumber), " Displaying requested details");
    }

    @PostMapping("/{cardNumber}/validate")
    public ScreenResponse<Void> validate(@PathVariable String cardNumber, @RequestBody CardUpdateRequest request) {
        cardService.validateUpdate(cardNumber, request);
        return ScreenResponse.info(null, CardService.MSG_CHANGES_VALIDATED);
    }

    @PutMapping("/{cardNumber}")
    public ScreenResponse<CardDetails> update(@PathVariable String cardNumber, @RequestBody CardUpdateRequest request) {
        return ScreenResponse.success(cardService.update(cardNumber, request), CardService.MSG_CHANGES_COMMITTED);
    }
}
