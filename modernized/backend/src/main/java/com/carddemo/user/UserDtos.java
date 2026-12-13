package com.carddemo.user;

import com.carddemo.domain.UserSecurity;
import java.util.List;

public final class UserDtos {

    private UserDtos() {
    }

    /** One row of the COUSR0A list (USRIDnn / FNAMEnn / LNAMEnn / UTYPEnn). */
    public record UserView(String userId, String firstName, String lastName, String userType) {
        public static UserView of(UserSecurity u) {
            return new UserView(u.getUsrId(), u.getFirstName(), u.getLastName(), u.getUsrType());
        }
    }

    public record UserPage(List<UserView> users, int page, boolean hasNextPage, boolean hasPreviousPage) {
    }

    /** COUSR1A / COUSR2A input. */
    public record UserRequest(String userId, String firstName, String lastName, String password, String userType) {
    }
}
