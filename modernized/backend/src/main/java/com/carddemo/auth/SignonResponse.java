package com.carddemo.auth;

/**
 * Result of a successful sign-on. {@code nextTransaction}/{@code nextProgram} reproduce the
 * XCTL decision of COSGN00C: admins go to COADM01C (CA00), regular users to COMEN01C (CM00).
 */
public record SignonResponse(String token, long expiresIn, String userId, String userType, String firstName,
                             String lastName, String nextTransaction, String nextProgram) {
}
