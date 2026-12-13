package com.carddemo.auth;

import com.carddemo.common.BusinessException;
import com.carddemo.common.Cobol;
import com.carddemo.domain.UserSecurity;
import com.carddemo.repository.UserSecurityRepository;
import com.carddemo.security.JwtService;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Port of COSGN00C PROCESS-ENTER-KEY / READ-USER-SEC-FILE. */
@Service
public class AuthService {

    private final UserSecurityRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserSecurityRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public SignonResponse signon(SignonRequest request) {
        String userIdIn = request == null ? null : request.userId();
        String passwordIn = request == null ? null : request.password();
        if (Cobol.isBlank(userIdIn)) {
            throw BusinessException.badRequest("Please enter User ID ...", "userId");
        }
        if (Cobol.isBlank(passwordIn)) {
            throw BusinessException.badRequest("Please enter Password ...", "password");
        }
        // MOVE FUNCTION UPPER-CASE(USERIDI / PASSWDI) TO WS-USER-ID / WS-USER-PWD
        String userId = userIdIn.strip().toUpperCase(Locale.ROOT);
        String password = normalizePassword(passwordIn);

        UserSecurity user = users.findById(userId).orElseThrow(() ->
                new BusinessException(HttpStatus.UNAUTHORIZED, "User not found. Try again ...", "userId"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Wrong Password. Try again ...", "password");
        }
        boolean admin = user.isAdmin();
        return new SignonResponse(jwtService.issue(user), jwtService.getExpirationSeconds(), user.getUsrId(),
                user.getUsrType(), user.getFirstName(), user.getLastName(),
                admin ? "CA00" : "CM00", admin ? "COADM01C" : "COMEN01C");
    }

    /** Passwords are compared upper-cased, as COSGN00C does before matching SEC-USR-PWD. */
    public static String normalizePassword(String password) {
        return password.strip().toUpperCase(Locale.ROOT);
    }
}
