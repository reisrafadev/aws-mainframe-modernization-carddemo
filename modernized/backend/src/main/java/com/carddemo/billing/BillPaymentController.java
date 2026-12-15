package com.carddemo.billing;

import com.carddemo.billing.BillPaymentService.BalanceView;
import com.carddemo.billing.BillPaymentService.PaymentResult;
import com.carddemo.common.ScreenResponse;
import com.carddemo.security.CurrentUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** CB00 / COBIL00C. */
@RestController
@RequestMapping("/api/bill-payments")
public class BillPaymentController {

    public record PaymentRequest(String accountId, String confirm) {
    }

    private final BillPaymentService service;

    public BillPaymentController(BillPaymentService service) {
        this.service = service;
    }

    @GetMapping("/{accountId}")
    public BalanceView balance(@PathVariable String accountId) {
        return service.balance(accountId);
    }

    @PostMapping
    public ScreenResponse<PaymentResult> pay(@RequestBody PaymentRequest request,
                                             @AuthenticationPrincipal CurrentUser user) {
        PaymentResult result = service.pay(request.accountId(), request.confirm(), user == null ? null : user.userId());
        if (result == null) {
            return ScreenResponse.of(null);
        }
        return ScreenResponse.success(result,
                "Payment successful.  Your Transaction ID is " + result.transactionId() + ".");
    }
}
