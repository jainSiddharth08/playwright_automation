package com.demo.framework.enums;

import com.demo.framework.exceptions.FrameworkException;

public enum BrowserType {
    CHROMIUM,
    FIREFOX,
    WEBKIT;

    public static BrowserType from(String value) {
        try {
            return BrowserType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new FrameworkException("Unsupported browser supplied: " + value, exception);
        }
    }
}
