package com.carddemo.user;

import com.carddemo.common.ScreenResponse;
import com.carddemo.user.UserDtos.UserPage;
import com.carddemo.user.UserDtos.UserRequest;
import com.carddemo.user.UserDtos.UserView;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** CU00..CU03 - security user maintenance (admin only). */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** CU00 / COUSR00C. */
    @GetMapping
    public UserPage list(@RequestParam(required = false) String startUserId,
                         @RequestParam(defaultValue = "1") int page) {
        return userService.list(startUserId, page);
    }

    /** CU02 / CU03 fetch. */
    @GetMapping("/{userId}")
    public UserView get(@PathVariable String userId) {
        return userService.get(userId);
    }

    /** CU01 / COUSR01C. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScreenResponse<UserView> add(@RequestBody UserRequest request) {
        UserView user = userService.add(request);
        return ScreenResponse.success(user, "User " + user.userId() + " has been added ...");
    }

    /** CU02 / COUSR02C. */
    @PutMapping("/{userId}")
    public ScreenResponse<UserView> update(@PathVariable String userId, @RequestBody UserRequest request) {
        UserView user = userService.update(userId, request);
        return ScreenResponse.success(user, "User " + user.userId() + " has been updated ...");
    }

    /** CU03 / COUSR03C. */
    @DeleteMapping("/{userId}")
    public ScreenResponse<UserView> delete(@PathVariable String userId) {
        UserView user = userService.delete(userId);
        return ScreenResponse.success(user, "User " + user.userId() + " has been deleted ...");
    }
}
