package br.com.pixmanager.utilitarios.core.domain.entity;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

/** BR Code estático ("Pix copia e cola"), EMV com CRC16/CCITT. */
public final class BrCodeFactory {

    private BrCodeFactory() {}

    public static String staticCode(String key, BigDecimal amount, String name, String city) {
        StringBuilder code = new StringBuilder(field("00", "01")).append(field("01", "11"))
                .append(field("26", field("00", "br.gov.bcb.pix") + field("01", key)))
                .append(field("52", "0000")).append(field("53", "986"));
        if (amount != null) {
            code.append(field("54", amount.setScale(2).toPlainString()));
        }
        code.append(field("58", "BR")).append(field("59", limit(name, 25))).append(field("60", limit(city, 15)))
                .append(field("62", field("05", "***"))).append("6304");
        return code + crc16(code.toString());
    }

    private static String limit(String value, int max) {
        return value.length() > max ? value.substring(0, max) : value;
    }

    private static String field(String tag, String value) {
        return tag + String.format("%02d", value.length()) + value;
    }

    static String crc16(String data) {
        int crc = 0xFFFF;
        for (byte b : data.getBytes(StandardCharsets.UTF_8)) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                crc = (crc & 0x8000) != 0 ? ((crc << 1) ^ 0x1021) & 0xFFFF : (crc << 1) & 0xFFFF;
            }
        }
        return String.format("%04X", crc);
    }
}
