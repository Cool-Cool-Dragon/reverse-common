package com.reverse.common.util;

public class StringUtil {
    public static String replace(String input, String pattern) {
        if (input == null) return null;
        String[] parts = pattern.split("->");
        if (parts.length == 2) {
            if (parts[1].trim().isEmpty()) {
                parts[1] = "";
            }
            return input.replace(parts[0], parts[1]);
        }
        return input;
    }

    public static String mask(String input, String pattern) {
        if (input == null) return null;

        switch (pattern) {
            case "PHONE":
                return input.length() >= 7 ?
                        input.substring(0, 3) + "****" + input.substring(7) : input;
            case "EMAIL":
                int atIndex = input.indexOf('@');
                if (atIndex > 2) {
                    return input.substring(0, 2) + "***" + input.substring(atIndex);
                }
                return input;
            case "NAME":
                return input.length() >= 2 ?
                        "*" + input.substring(1) : input;
            case "ID_CARD":
                return input.length() >= 10 ?
                        input.substring(0, 3) + "***********" + input.substring(input.length() - 4) : input;
            default:
                return input;
        }
    }

}
