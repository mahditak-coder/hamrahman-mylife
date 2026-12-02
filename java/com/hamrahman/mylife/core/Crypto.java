package com.hamrahman.mylife.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/** امنیت: کلید API در Android Keystore، PIN با PBKDF2، پشتیبان رمزنگاریشده AES-GCM. */
public final class Crypto {
    public static final String PREFS = "secure_prefs";
    private static final String KEY_ALIAS = "hamrahman_api_key";
    private static final String API_KEY_FIELD = "ai_api_key_enc";
    private static final byte[] MAGIC = "HAMRAHMAN1".getBytes(StandardCharsets.US_ASCII);
    private static final int BACKUP_VERSION = 1;
    private static final SecureRandom RNG = new SecureRandom();

    private Crypto() {}

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------- Android Keystore: API Key ----------
    private static SecretKey deviceKey(Context c) throws GeneralSecurityException, java.io.IOException {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (!ks.containsAlias(KEY_ALIAS)) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M)
                throw new GeneralSecurityException("AndroidKeyStore unavailable");
            KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build();
            KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            kg.init(spec);
            kg.generateKey();
        }
        return (SecretKey) ks.getKey(KEY_ALIAS, null);
    }

    public static void saveApiKey(Context c, String apiKey) {
        try {
            if (apiKey == null || apiKey.length() == 0) {
                sp(c).edit().remove(API_KEY_FIELD).apply();
                return;
            }
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, deviceKey(c));
            byte[] iv = cipher.getIV();
            byte[] enc = cipher.doFinal(apiKey.getBytes(StandardCharsets.UTF_8));
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(bos);
            dos.writeInt(iv.length); dos.write(iv); dos.writeInt(enc.length); dos.write(enc);
            sp(c).edit().putString(API_KEY_FIELD, b64(bos.toByteArray())).apply();
        } catch (Exception e) {
            throw new RuntimeException("ذخیرهٔ کلید API ناموفق بود", e);
        }
    }

    public static String loadApiKey(Context c) {
        String raw = sp(c).getString(API_KEY_FIELD, null);
        if (raw == null) return "";
        try {
            byte[] blob = unb64(raw);
            DataInputStream dis = new DataInputStream(new java.io.ByteArrayInputStream(blob));
            int ivLen = dis.readInt(); byte[] iv = new byte[ivLen]; dis.readFully(iv);
            int encLen = dis.readInt(); byte[] enc = new byte[encLen]; dis.readFully(enc);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, deviceKey(c), new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(enc), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    public static boolean hasApiKey(Context c) { return loadApiKey(c).length() > 0; }

    // ---------- PIN ----------
    public static void setPin(Context c, String pin) {
        byte[] salt = new byte[16]; RNG.nextBytes(salt);
        byte[] hash = pbkdf2(pin, salt, 120000);
        sp(c).edit()
                .putString("pin_salt", b64(salt))
                .putString("pin_hash", b64(hash))
                .apply();
    }
    public static boolean checkPin(Context c, String pin) {
        String s = sp(c).getString("pin_salt", null), h = sp(c).getString("pin_hash", null);
        if (s == null || h == null) return false;
        try {
            byte[] expected = unb64(h);
            byte[] actual = pbkdf2(pin, unb64(s), 120000);
            return Arrays.equals(expected, actual);
        } catch (Exception e) { return false; }
    }
    public static boolean hasPin(Context c) { return sp(c).getString("pin_hash", null) != null; }

    private static byte[] pbkdf2(String pass, byte[] salt, int iter) {
        try {
            String alg = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? "PBKDF2WithHmacSHA256" : "PBKDF2WithHmacSHA1";
            KeySpec spec = new PBEKeySpec(pass.toCharArray(), salt, iter, 256);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(alg);
            return skf.generateSecret(spec).getEncoded();
        } catch (Exception e) { throw new RuntimeException("PBKDF2 failed", e); }
    }

    // ---------- Backup encryption ----------
    private static SecretKey backupKey(char[] pass, byte[] salt) throws GeneralSecurityException {
        String alg = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? "PBKDF2WithHmacSHA256" : "PBKDF2WithHmacSHA1";
        SecretKeyFactory skf = SecretKeyFactory.getInstance(alg);
        KeySpec spec = new PBEKeySpec(pass, salt, 150000, 256);
        return new SecretKeySpec(skf.generateSecret(spec).getEncoded(), "AES");
    }

    public static byte[] encryptBackup(byte[] plaintext, char[] password) throws GeneralSecurityException {
        byte[] salt = new byte[16], iv = new byte[12];
        RNG.nextBytes(salt); RNG.nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, backupKey(password, salt), new GCMParameterSpec(128, iv));
        byte[] enc = c.doFinal(plaintext);
        org.json.JSONObject header = new org.json.JSONObject();
        try {
            header.put("format", "hamrahman-backup");
            header.put("v", BACKUP_VERSION);
            header.put("created", System.currentTimeMillis());
            header.put("salt", b64(salt));
            header.put("iv", b64(iv));
            header.put("cipher", "AES-256-GCM");
        } catch (org.json.JSONException ignored) {}
        byte[] hb = header.toString().getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);
        try {
            dos.write(MAGIC);
            dos.writeInt(BACKUP_VERSION);
            dos.writeInt(hb.length); dos.write(hb);
            dos.writeInt(enc.length); dos.write(enc);
        } catch (IOException ignored) {}
        return bos.toByteArray();
    }

    /** @throws GeneralSecurityException رمز اشتباه یا فایل خراب */
    public static byte[] decryptBackup(byte[] blob, char[] password) throws GeneralSecurityException {
        try {
            DataInputStream dis = new DataInputStream(new java.io.ByteArrayInputStream(blob));
            byte[] magic = new byte[MAGIC.length];
            dis.readFully(magic);
            if (!Arrays.equals(magic, MAGIC)) throw new GeneralSecurityException("فایل پشتیبان معتبر نیست");
            int version = dis.readInt();
            if (version < 1 || version > BACKUP_VERSION) throw new GeneralSecurityException("نسخهٔ پشتیبان پشتیبانی نمی‌شود");
            int hlen = dis.readInt();
            if (hlen < 10 || hlen > 65536) throw new GeneralSecurityException("سرصفحه خراب است");
            byte[] hb = new byte[hlen]; dis.readFully(hb);
            org.json.JSONObject header = new org.json.JSONObject(new String(hb, StandardCharsets.UTF_8));
            if (!"hamrahman-backup".equals(header.getString("format"))) throw new GeneralSecurityException("قالب پشتیبان ناشناخته است");
            if (header.getInt("v") != version) throw new GeneralSecurityException("عدم تطابق نسخه");
            byte[] salt = unb64(header.getString("salt"));
            byte[] iv = unb64(header.getString("iv"));
            int elen = dis.readInt();
            if (elen < 16 || elen > blob.length) throw new GeneralSecurityException("دادهٔ پشتیبان خراب است");
            byte[] enc = new byte[elen]; dis.readFully(enc);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, backupKey(password, salt), new GCMParameterSpec(128, iv));
            return c.doFinal(enc);
        } catch (org.json.JSONException | IOException e) {
            throw new GeneralSecurityException("فایل پشتیبان خراب است", e);
        }
    }

    // ---------- utils ----------
    public static String b64(byte[] b) { return android.util.Base64.encodeToString(b, android.util.Base64.NO_WRAP); }
    public static byte[] unb64(String s) { return android.util.Base64.decode(s, android.util.Base64.NO_WRAP); }
    public static String sha256(byte[] data) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(data);
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b & 0xff));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}
