package com.atyaf.shadd;

import android.content.Context;
import android.content.SharedPreferences;

public class LocalStore {
    private static final String PREFS_NAME = "atyaf_shadd_v8_prefs";

    public static final int FIXED_API_ID = 2040;
    public static final String FIXED_API_HASH = "b18441a1ff607e10a989891a5462e627";

    public static final String DEV_1_URL = "https://t.me/yokairos";
    public static final String DEV_2_URL = "https://t.me/nq6q6";

    private final SharedPreferences prefs;

    public LocalStore(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // Session / Auth state (MTProto / TDLib flow - no Bot API linkage)
    public String getPhoneNumber() { return prefs.getString("phone_number", ""); }
    public void setPhoneNumber(String v) { prefs.edit().putString("phone_number", v == null ? "" : v.trim()).apply(); }

    public String getAuthStage() { return prefs.getString("auth_stage", "LOGGED_OUT"); }
    public void setAuthStage(String v) { prefs.edit().putString("auth_stage", v == null ? "LOGGED_OUT" : v.trim()).apply(); }

    public boolean isOtpVerified() { return prefs.getBoolean("otp_verified", false); }
    public void setOtpVerified(boolean v) { prefs.edit().putBoolean("otp_verified", v).apply(); }

    public boolean isTwoFaEnabled() { return prefs.getBoolean("two_fa_enabled", false); }
    public void setTwoFaEnabled(boolean v) { prefs.edit().putBoolean("two_fa_enabled", v).apply(); }

    public String getSessionToken() { return prefs.getString("session_token", ""); }
    public void setSessionToken(String v) { prefs.edit().putString("session_token", v == null ? "" : v.trim()).apply(); }

    // Optional relay/endpoint URL for user-session reporting (no bot token)
    public String getRelayEndpoint() { return prefs.getString("relay_endpoint", ""); }
    public void setRelayEndpoint(String v) { prefs.edit().putString("relay_endpoint", v == null ? "" : v.trim()).apply(); }

    public String getLinks() { return prefs.getString("links", ""); }
    public void setLinks(String v) { prefs.edit().putString("links", v == null ? "" : v.trim()).apply(); }

    public String getViolation() { return prefs.getString("violation", ""); }
    public void setViolation(String v) { prefs.edit().putString("violation", v == null ? "" : v.trim()).apply(); }

    public String getReason() { return prefs.getString("reason", ""); }
    public void setReason(String v) { prefs.edit().putString("reason", v == null ? "" : v.trim()).apply(); }

    public String getCount() { return prefs.getString("count", ""); }
    public void setCount(String v) { prefs.edit().putString("count", v == null ? "" : v.trim()).apply(); }

    public String getDelay() { return prefs.getString("delay", ""); }
    public void setDelay(String v) { prefs.edit().putString("delay", v == null ? "" : v.trim()).apply(); }

    public int getTotalReports() { return prefs.getInt("total_reports", 0); }
    public void incTotalReports() { prefs.edit().putInt("total_reports", getTotalReports() + 1).apply(); }

    public String getAccounts() { return prefs.getString("accounts", ""); }
    public void addAccount(String name) {
        String cur = getAccounts();
        String updated = cur.isEmpty() ? name : cur + "\n" + name;
        prefs.edit().putString("accounts", updated).apply();
    }
    public int getAccountsCount() {
        String cur = getAccounts().trim();
        if (cur.isEmpty()) return 0;
        return cur.split("\n").length;
    }

    public String getLogs() { return prefs.getString("logs", ""); }
    public void appendLog(String line) {
        String cur = getLogs();
        String updated = cur.isEmpty() ? line : line + "\n" + cur;
        prefs.edit().putString("logs", updated).apply();
    }
    public void clearLogs() { prefs.edit().putString("logs", "").apply(); }
}
