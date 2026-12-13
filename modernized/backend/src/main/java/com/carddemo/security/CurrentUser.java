package com.carddemo.security;

import com.carddemo.domain.UserSecurity;

/** Authenticated principal: SEC-USR-ID and SEC-USR-TYPE ('A' admin, 'U' regular user). */
public record CurrentUser(String userId, String userType, String firstName, String lastName) {

    public boolean isAdmin() {
        return UserSecurity.TYPE_ADMIN.equals(userType);
    }
}
