package com.carddemo.account;

import com.carddemo.account.AccountDtos.AccountDetails;
import com.carddemo.account.AccountDtos.AccountUpdateRequest;
import com.carddemo.common.ScreenResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** CAVW / COACTVWC (view) and CAUP / COACTUPC (update). */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{accountId}")
    public ScreenResponse<AccountDetails> view(@PathVariable String accountId) {
        return ScreenResponse.info(accountService.view(accountId), "Displaying details of given Account");
    }

    /** ENTER on COACTUP: edits only, the F5 save is a separate PUT. */
    @PostMapping("/{accountId}/validate")
    public ScreenResponse<Void> validate(@PathVariable String accountId, @RequestBody AccountUpdateRequest request) {
        accountService.validateUpdate(accountId, request);
        return ScreenResponse.info(null, AccountService.MSG_CHANGES_VALIDATED);
    }

    /** F5 on COACTUP. */
    @PutMapping("/{accountId}")
    public ScreenResponse<AccountDetails> update(@PathVariable String accountId,
                                                 @RequestBody AccountUpdateRequest request) {
        return ScreenResponse.success(accountService.update(accountId, request), AccountService.MSG_CHANGES_COMMITTED);
    }
}
