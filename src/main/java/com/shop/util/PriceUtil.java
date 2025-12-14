package com.shop.util;

public final class PriceUtil {

    private PriceUtil() {}

    public static long parseVnd(String priceText) {
        if (priceText == null) return 0L;
        String digits = priceText.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 0L;
        return Long.parseLong(digits);
    }

    /**
     * Formats a VND amount using '.' as thousands separator, matching the existing frontend.
     * Example: 3490000 -> "3.490.000"
     */
    public static String formatVnd(long amount) {
        String s = Long.toString(Math.max(0, amount));
        StringBuilder sb = new StringBuilder();
        int len = s.length();
        for (int i = 0; i < len; i++) {
            sb.append(s.charAt(i));
            int remaining = len - i - 1;
            if (remaining > 0 && remaining % 3 == 0) {
                sb.append('.');
            }
        }
        return sb.toString();
    }
}
