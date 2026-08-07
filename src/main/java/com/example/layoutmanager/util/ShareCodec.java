package com.example.layoutmanager.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ShareCodec {
    /**
     * Превращает содержимое файла раскладки в код для обмена.
     */
    public static String encode(File layoutFile) throws IOException {
        String content = readFileToString(layoutFile);
        // Простой вариант: Base64 без сжатия, чтобы было читаемо (хоть и длинно).
        // Для уменьшения длины можно добавить сжатие, но пока так.
        return Base64.getUrlEncoder().withoutPadding().encodeToString(content.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Декодирует код обратно в JSON-строку.
     */
    public static String decode(String code) {
        byte[] bytes = Base64.getUrlDecoder().decode(code);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static String readFileToString(File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString().trim();
    }
}
