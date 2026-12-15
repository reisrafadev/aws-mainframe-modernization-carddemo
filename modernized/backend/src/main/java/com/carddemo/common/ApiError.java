package com.carddemo.common;

import java.time.Instant;

public record ApiError(int status, String error, String message, String field, String path, Instant timestamp) {
}
