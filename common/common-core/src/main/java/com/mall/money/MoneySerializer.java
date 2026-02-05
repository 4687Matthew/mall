package com.mall.money;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class MoneySerializer extends JsonSerializer<Long> {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Override
    public void serialize(Long fen, JsonGenerator gen, SerializerProvider provider)
            throws IOException {
        if (fen == null) fen = 0L;
        String yuan = BigDecimal.valueOf(fen)
                .divide(HUNDRED, 2, RoundingMode.HALF_UP)
                .toPlainString();
        gen.writeString(yuan);   // 写字符串，避免 JS 精度丢失
    }
}
