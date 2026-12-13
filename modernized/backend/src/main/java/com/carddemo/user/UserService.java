package com.carddemo.user;

import com.carddemo.auth.AuthService;
import com.carddemo.common.BusinessException;
import com.carddemo.common.Cobol;
import com.carddemo.domain.UserSecurity;
import com.carddemo.repository.UserSecurityRepository;
import com.carddemo.user.UserDtos.UserPage;
import com.carddemo.user.UserDtos.UserRequest;
import com.carddemo.user.UserDtos.UserView;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ports of COUSR00C (list), COUSR01C (add), COUSR02C (update) and COUSR03C (delete). */
@Service
public class UserService {

    /** COUSR0A shows 10 rows per page. */
    public static final int PAGE_SIZE = 10;

    private final UserSecurityRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserSecurityRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /** COUSR00C PROCESS-PAGE-FORWARD / BACKWARD starting at the "Search User ID" value. */
    @Transactional(readOnly = true)
    public UserPage list(String startUserId, int page) {
        String start = Cobol.isBlank(startUserId) ? "" : startUserId.strip().toUpperCase(Locale.ROOT);
        int pageIndex = Math.max(page, 1) - 1;
        Page<UserSecurity> result = users.findByUsrIdGreaterThanEqualOrderByUsrId(start,
                PageRequest.of(pageIndex, PAGE_SIZE));
        return new UserPage(result.map(UserView::of).getContent(), pageIndex + 1, result.hasNext(),
                result.hasPrevious());
    }

    /** COUSR02C / COUSR03C ENTER key: fetch the user by id. */
    @Transactional(readOnly = true)
    public UserView get(String userId) {
        return UserView.of(find(userId));
    }

    /** COUSR01C PROCESS-ENTER-KEY + WRITE-USER-SEC-FILE. */
    @Transactional
    public UserView add(UserRequest request) {
        if (Cobol.isBlank(request.firstName())) {
            throw BusinessException.badRequest("First Name can NOT be empty...", "firstName");
        }
        if (Cobol.isBlank(request.lastName())) {
            throw BusinessException.badRequest("Last Name can NOT be empty...", "lastName");
        }
        if (Cobol.isBlank(request.userId())) {
            throw BusinessException.badRequest("User ID can NOT be empty...", "userId");
        }
        if (Cobol.isBlank(request.password())) {
            throw BusinessException.badRequest("Password can NOT be empty...", "password");
        }
        if (Cobol.isBlank(request.userType())) {
            throw BusinessException.badRequest("User Type can NOT be empty...", "userType");
        }
        validateLengthsAndType(request);
        String userId = request.userId().strip().toUpperCase(Locale.ROOT);
        if (users.existsById(userId)) {
            throw BusinessException.badRequest("User ID already exist...", "userId");
        }
        UserSecurity user = new UserSecurity();
        user.setUsrId(userId);
        apply(user, request);
        users.save(user);
        return UserView.of(user);
    }

    /** COUSR02C UPDATE-USER-INFO. */
    @Transactional
    public UserView update(String userId, UserRequest request) {
        if (Cobol.isBlank(userId)) {
            throw BusinessException.badRequest("User ID can NOT be empty...", "userId");
        }
        UserSecurity user = find(userId);
        if (Cobol.isBlank(request.firstName())) {
            throw BusinessException.badRequest("First Name can NOT be empty...", "firstName");
        }
        if (Cobol.isBlank(request.lastName())) {
            throw BusinessException.badRequest("Last Name can NOT be empty...", "lastName");
        }
        if (Cobol.isBlank(request.password())) {
            throw BusinessException.badRequest("Password can NOT be empty...", "password");
        }
        if (Cobol.isBlank(request.userType())) {
            throw BusinessException.badRequest("User Type can NOT be empty...", "userType");
        }
        validateLengthsAndType(request);
        boolean modified = !request.firstName().strip().equals(user.getFirstName())
                || !request.lastName().strip().equals(user.getLastName())
                || !request.userType().strip().toUpperCase(Locale.ROOT).equals(user.getUsrType())
                || !passwordEncoder.matches(AuthService.normalizePassword(request.password()), user.getPasswordHash());
        if (!modified) {
            throw BusinessException.badRequest("Please modify to update ...", "firstName");
        }
        apply(user, request);
        users.save(user);
        return UserView.of(user);
    }

    /** COUSR03C DELETE-USER-INFO. */
    @Transactional
    public UserView delete(String userId) {
        UserSecurity user = find(userId);
        users.delete(user);
        return UserView.of(user);
    }

    private UserSecurity find(String userId) {
        if (Cobol.isBlank(userId)) {
            throw BusinessException.badRequest("User ID can NOT be empty...", "userId");
        }
        return users.findById(userId.strip().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> BusinessException.notFound("User ID NOT found...", "userId"));
    }

    private void apply(UserSecurity user, UserRequest request) {
        user.setFirstName(request.firstName().strip());
        user.setLastName(request.lastName().strip());
        user.setUsrType(request.userType().strip().toUpperCase(Locale.ROOT));
        user.setPasswordHash(passwordEncoder.encode(AuthService.normalizePassword(request.password())));
    }

    /** BMS field lengths (USERID/PASSWD 8, FNAME/LNAME 20) and the (A=Admin, U=User) domain. */
    private void validateLengthsAndType(UserRequest request) {
        if (request.userId() != null && request.userId().strip().length() > 8) {
            throw BusinessException.badRequest("User ID must be at most 8 characters...", "userId");
        }
        if (request.password().strip().length() > 8) {
            throw BusinessException.badRequest("Password must be at most 8 characters...", "password");
        }
        if (request.firstName().strip().length() > 20) {
            throw BusinessException.badRequest("First Name must be at most 20 characters...", "firstName");
        }
        if (request.lastName().strip().length() > 20) {
            throw BusinessException.badRequest("Last Name must be at most 20 characters...", "lastName");
        }
        String type = request.userType().strip().toUpperCase(Locale.ROOT);
        if (!type.equals(UserSecurity.TYPE_ADMIN) && !type.equals(UserSecurity.TYPE_USER)) {
            throw BusinessException.badRequest("User Type must be A (Admin) or U (User)...", "userType");
        }
    }
}
