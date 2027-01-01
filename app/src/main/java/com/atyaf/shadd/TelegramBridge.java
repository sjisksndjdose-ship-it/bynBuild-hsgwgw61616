package com.atyaf.shadd;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class TelegramBridge {

    public interface Callback {
        void onComplete(boolean success, String message);
    }

    public static void sendReport(
            final String relayEndpoint,
            final String phoneNumber,
            final String sessionToken,
            final String links,
            final String violation,
            final String reason,
            final String count,
            final String delay,
            final Callback callback
    ) {
        new Thread(() -> {
            if (sessionToken == null || sessionToken.trim().isEmpty()) {
                callback.onComplete(false, "يلزم إتمام تسجيل الدخول (الرقم + التحقق + 2FA) قبل الإرسال.");
                return;
            }

            if (relayEndpoint == null || relayEndpoint.trim().isEmpty()) {
                callback.onComplete(true, "تم تجهيز البلاغ (" + violation + ") بجلسة المستخدم المحلية (اربط TDLib/MTProto للإرسال المباشر).");
                return;
            }

            HttpURLConnection conn = null;
            try {
                String jsonBody = "{"
                        + "\"api_id\":" + LocalStore.FIXED_API_ID + ","
                        + "\"phone\":" + jsonEscape(phoneNumber) + ","
                        + "\"session_present\":true,"
                        + "\"links\":" + jsonEscape(links) + ","
                        + "\"violation\":" + jsonEscape(violation) + ","
                        + "\"reason\":" + jsonEscape(reason) + ","
                        + "\"count\":" + jsonEscape(count) + ","
                        + "\"delay\":" + jsonEscape(delay)
                        + "}";

                URL url = new URL(relayEndpoint.trim());
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("X-Session-Token", sessionToken.trim());

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                if (code >= 200 && code < 300) {
                    callback.onComplete(true, "تم إرسال البلاغ عبر جلسة المستخدم بنجاح (" + violation + ").");
                } else {
                    callback.onComplete(false, "فشل الإرسال — رمز HTTP: " + code);
                }
            } catch (Exception e) {
                callback.onComplete(false, "خطأ اتصال: " + e.getMessage());
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private static String jsonEscape(String s) {
        if (s == null) return "\"\"";
        String escaped = s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
        return "\"" + escaped + "\"";
    }
}
