package ru.mephi.sf.exception;

public class UsedOtpException extends RuntimeException {
    public UsedOtpException(String message) {
        super(message);
    }
}
