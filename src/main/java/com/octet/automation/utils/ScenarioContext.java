package com.octet.automation.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe scenario context for sharing state between Cucumber step definitions.
 * Injected via PicoContainer DI.
 */
public class ScenarioContext {

    private final Map<String, Object> context = new HashMap<>();

    public void set(String key, Object value) {
        context.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return (T) context.get(key);
    }

    public String getString(String key) {
        Object v = context.get(key);
        return v != null ? v.toString() : null;
    }

    public boolean has(String key) {
        return context.containsKey(key);
    }

    public void clear() {
        context.clear();
    }

    // ---- Predefined keys ----
    public static final String PAID_AMOUNT        = "paidAmount";
    public static final String PAID_CARD_NUMBER   = "paidCardNumber";
    public static final String PAID_EXPIRY        = "paidExpiry";
    public static final String TRANSACTION_ID     = "transactionId";
    public static final String SELECTED_BANK      = "selectedBank";
    public static final String SELECTED_POS_NAME  = "selectedPosName";
    public static final String TOMORROW_DATE       = "tomorrowDate";
}
