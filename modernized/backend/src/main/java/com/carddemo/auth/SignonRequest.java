package com.carddemo.auth;

/** COSGN0AI map input: USERID (8) and PASSWD (8). */
public record SignonRequest(String userId, String password) {
}
