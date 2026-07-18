package fauzy.dev.generatepix.service;

import java.nio.charset.StandardCharsets;

public class Crc16Utils {

    public static String calcularCrc16(String payload) {
        int crc = 0xFFFF;
        int polynomial = 0x1021;

        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);

        for (byte b : bytes) {
            for (int i = 0; i < 8; i++) {
                boolean bit = ((b >> (7 - i) & 1) == 1);
                boolean c15 = ((crc >> 15 & 1) == 1);

                crc <<= 1;
                if (c15 ^ bit) {
                    crc ^= polynomial;
                }
            }
        }

        return String.format("%04X", crc & 0xFFFF);
    }
}