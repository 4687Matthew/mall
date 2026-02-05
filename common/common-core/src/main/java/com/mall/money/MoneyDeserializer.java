package com.mall.money;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class MoneyDeserializer extends JsonDeserializer<Long> {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Override
    public Long deserialize(JsonParser p, DeserializationContext ctx)
            throws IOException {
        String yuan = p.getText();          // "277.99"
        if (yuan == null || yuan.isBlank()) return 0L;
        try {
            return new BigDecimal(yuan)
                    .multiply(HUNDRED)
                    .setScale(0, RoundingMode.HALF_UP)
                    .longValue();            // 27799
        } catch (NumberFormatException e) {
            throw new IOException("Invalid money format: " + yuan, e);
        }
    }
}
