package com.inventory.biz.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class Ids {
    private Ids() {}

    public static String suggestionNo(int seq) {
        return "RS" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + String.format("%04d", seq);
    }

    public static String stepId() {
        return "step_" + uuid12();
    }

    public static String ledgerNo() {
        return "LG" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    public static String idempotencyKey(String suggestionNo) {
        return "stock-agent:" + suggestionNo + ":1";
    }

    private static String uuid12() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
