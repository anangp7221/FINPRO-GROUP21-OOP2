package com.finpro.frontend.save;

public class CorruptSaveException extends SaveException {
    public CorruptSaveException(String message) { super(message); }
    public CorruptSaveException(String message, Throwable cause) { super(message, cause); }
}
