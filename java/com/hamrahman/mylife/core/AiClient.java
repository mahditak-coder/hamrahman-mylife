package com.hamrahman.mylife.core;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** کلاینت سازگار با OpenAI API — کاملاً اختیاری، فقط با کلید و اینترنت مالک.
 *  کلید هرگز لاگ یا ذخیرهٔ متنی نمیشود. */
public final class AiClient {
    private AiClient() {}

    public static boolean online(Context c) {
        ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo n = cm == null ? null : cm.getActiveNetworkInfo();
        return n != null && n.isConnected();
    }

    public static boolean ready(Context c) {
        return !(!Prefs.getBool(c, Prefs.KEY_AI_ENABLED, false)
                || !Crypto.hasApiKey(c)
                || Prefs.get(c, Prefs.KEY_AI_BASE, "").trim().length() == 0
                || Prefs.get(c, Prefs.KEY_AI_MODEL, "").trim().length() == 0);
    }

    public static String chat(Context c, String system, String user) throws Exception {
        if (!online(c)) throw new IllegalStateException("دستگاه به اینترنت متصل نیست");
        if (!ready(c)) throw new IllegalStateException("دستیار تنظیم یا فعال نشده است");
        int limit = Prefs.getInt(c, "ai_daily_limit", 0);
        String today = PersianDate.dateKey(System.currentTimeMillis());
        if (limit > 0) {
            int used = today.equals(Prefs.get(c, "ai_count_date", "")) ? Prefs.getInt(c, "ai_count", 0) : 0;
            if (used >= limit) throw new IllegalStateException("محدودیت درخواست روزانه به پایان رسید");
            Prefs.put(c, "ai_count_date", today);
            Prefs.putInt(c, "ai_count", used + 1);
        }
        String base = Prefs.get(c, Prefs.KEY_AI_BASE, "").trim();
        while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        String model = Prefs.get(c, Prefs.KEY_AI_MODEL, "").trim();
        String key = Crypto.loadApiKey(c);

        JSONObject msg1 = new JSONObject(); msg1.put("role", "system"); msg1.put("content", system);
        JSONObject msg2 = new JSONObject(); msg2.put("role", "user"); msg2.put("content", user);
        JSONArray msgs = new JSONArray(); msgs.put(msg1); msgs.put(msg2);
        JSONObject body = new JSONObject();
        body.put("model", model); body.put("messages", msgs); body.put("temperature", 0.3);
        body.put("max_tokens", 1200);

        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(base + "/chat/completions").openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Authorization", "Bearer " + key);
            conn.setConnectTimeout(15000); conn.setReadTimeout(25000);
            conn.setDoOutput(true);
            DataOutputStream os = new DataOutputStream(conn.getOutputStream());
            os.write(body.toString().getBytes(StandardCharsets.UTF_8)); os.flush(); os.close();
            int code = conn.getResponseCode();
            StringBuilder sb = new StringBuilder();
            BufferedReader br = new BufferedReader(new InputStreamReader(
                    code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append("\n");
            br.close();
            if (code < 200 || code >= 300) {
                String msg = "خطای سرویس (" + code + ")";
                try {
                    JSONObject e = new JSONObject(sb.toString()).optJSONObject("error");
                    if (e != null && e.has("message")) msg = e.getString("message");
                } catch (Exception ignored) {}
                throw new IllegalStateException(msg);
            }
            JSONObject resp = new JSONObject(sb.toString());
            JSONArray choices = resp.getJSONArray("choices");
            if (choices.length() == 0) throw new IllegalStateException("پاسخی از مدل دریافت نشد");
            return choices.getJSONObject(0).getJSONObject("message").getString("content");
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** تست اتصال واقعی — فقط پیام کوچک، بدون ارسال اطلاعات شخصی. */
    public static String test(Context c) throws Exception {
        return chat(c, "You are a connectivity test. Reply with the single word: OK", "test");
    }
}
