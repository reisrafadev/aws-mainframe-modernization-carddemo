package com.carddemo.menu;

/**
 * One CDEMO-MENU-OPT / CDEMO-ADMIN-OPT entry. {@code transactionId} is the CICS transaction
 * the target program runs under and doubles as the frontend route.
 */
public record MenuOption(int number, String name, String program, String transactionId, String userType,
                         boolean installed) {
}
