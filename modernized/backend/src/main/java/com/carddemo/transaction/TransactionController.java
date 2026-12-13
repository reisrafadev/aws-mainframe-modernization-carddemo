package com.carddemo.transaction;

import com.carddemo.common.ScreenResponse;
import com.carddemo.transaction.TransactionDtos.TransactionAddRequest;
import com.carddemo.transaction.TransactionDtos.TransactionDetails;
import com.carddemo.transaction.TransactionDtos.TransactionPage;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** CT00 / COTRN00C, CT01 / COTRN01C and CT02 / COTRN02C. */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public TransactionPage list(@RequestParam(required = false) String startTransactionId,
                                @RequestParam(defaultValue = "1") int page) {
        return transactionService.list(startTransactionId, page);
    }

    @GetMapping("/{transactionId}")
    public TransactionDetails view(@PathVariable String transactionId) {
        return transactionService.view(transactionId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScreenResponse<TransactionDetails> add(@RequestBody TransactionAddRequest request) {
        TransactionDetails details = transactionService.add(request);
        return ScreenResponse.success(details,
                "Transaction added successfully.  Your Tran ID is " + details.transactionId() + ".");
    }
}
