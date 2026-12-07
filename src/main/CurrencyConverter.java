package main;

import java.util.*;

public class CurrencyConverter {

    // US dollars per 1 unit of each currency (fixed rates, ECB reference rates from 3 Dec 2026)
    private static final Map<String, Double> USD_PER_UNIT = new LinkedHashMap<>();

    static {
        USD_PER_UNIT.put("EUR", 1.0827);
        USD_PER_UNIT.put("GBP", 1.2982);
        USD_PER_UNIT.put("JPY", 0.006236);
        USD_PER_UNIT.put("CNY", 0.1502);
        USD_PER_UNIT.put("CAD", 0.7013);
    }

    public static boolean isSupported(String currency) {
        return currency != null && USD_PER_UNIT.containsKey(currency.toUpperCase());
    }

    public static List<String> getSupportedCurrencies() {
        return new ArrayList<>(USD_PER_UNIT.keySet());
    }

    public static double toUsd(double amount, String currency) {
        if (!isSupported(currency)) {
            throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
        return amount * USD_PER_UNIT.get(currency.toUpperCase());
    }
}
