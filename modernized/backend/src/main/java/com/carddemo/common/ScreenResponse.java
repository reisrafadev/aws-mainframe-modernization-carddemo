package com.carddemo.common;

/**
 * Generic response mirroring a BMS screen round trip: the data shown plus the
 * message line (ERRMSG / INFOMSG) and its severity (red / green / neutral).
 */
public record ScreenResponse<T>(T data, String message, MessageType messageType) {

    public enum MessageType { INFO, SUCCESS, ERROR }

    public static <T> ScreenResponse<T> of(T data) {
        return new ScreenResponse<>(data, null, MessageType.INFO);
    }

    public static <T> ScreenResponse<T> info(T data, String message) {
        return new ScreenResponse<>(data, message, MessageType.INFO);
    }

    public static <T> ScreenResponse<T> success(T data, String message) {
        return new ScreenResponse<>(data, message, MessageType.SUCCESS);
    }
}
