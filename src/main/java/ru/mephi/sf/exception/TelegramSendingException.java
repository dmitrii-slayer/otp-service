package ru.mephi.sf.exception;

public class TelegramSendingException extends RuntimeException {
    public TelegramSendingException(String message) {
        super(message);
    }
    
    public TelegramSendingException(String message, Throwable cause) {
        super(message, cause);
    }
}
