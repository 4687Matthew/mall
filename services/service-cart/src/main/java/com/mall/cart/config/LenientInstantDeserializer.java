package com.mall.cart.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class LenientInstantDeserializer extends JsonDeserializer<Instant> {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")
                    .withZone(ZoneId.systemDefault());

    @Override
    public Instant deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
        String text = p.getText();
        try {
            // 先按 Instant 自带解析器走，带 Z / +xx:xx 的直接成功
            return Instant.parse(text);
        } catch (DateTimeParseException ignore) {
            // 不带时区时，按系统时区解析
            return FORMATTER.parse(text, Instant::from);
        }
    }
}
