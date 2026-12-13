package ru.dudarev.exceptions;

import java.util.ArrayList;
import java.util.List;

public class PaymentResult {

    private boolean success;
    private String message;
    private final List<String> warnings = new ArrayList<>();

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void addWarning(String warning) {
        warnings.add(warning);
    }
}
