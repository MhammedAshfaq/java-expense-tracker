package com.ashfaq.Expense_track_api.common;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class TxnIdGenerator {
    public static String generateTxnId() {
        String prefix = "TXN";
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); // yyyyMMdd
        String random = UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase();
        return prefix + date + random;
    }

    public static void main(String[] args) {
        System.out.println(generateTxnId());
    }

}
