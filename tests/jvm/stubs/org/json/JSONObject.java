package org.json;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** minimal org.json implementation for JVM tests (same API used by app code). */
public class JSONObject {
    public static final Object NULL = new Object() {
        public String toString() { return "null"; }
    };
    private final Map<String, Object> map = new LinkedHashMap<String, Object>();

    public JSONObject() {}
    public JSONObject(String src) throws JSONException {
        Parser p = new Parser(src);
        Object v = p.parse();
        if (!(v instanceof JSONObject)) throw new JSONException("not an object");
        map.putAll(((JSONObject) v).map);
    }
    public JSONObject put(String k, Object v) throws JSONException { map.put(k, v); return this; }
    public boolean has(String k) { return map.containsKey(k); }
    public Object get(String k) throws JSONException {
        if (!map.containsKey(k)) throw new JSONException("missing " + k);
        return map.get(k);
    }
    public JSONObject getJSONObject(String k) throws JSONException {
        Object v = get(k);
        if (v instanceof JSONObject) return (JSONObject) v;
        throw new JSONException("not object " + k);
    }
    public String getString(String k) throws JSONException {
        Object v = get(k);
        if (v == NULL || v == null) throw new JSONException("null " + k);
        return String.valueOf(v);
    }
    public String optString(String k, String def) {
        Object v = map.get(k);
        return (v == null || v == NULL) ? def : String.valueOf(v);
    }
    public int getInt(String k) throws JSONException { return (int) num(k); }
    public int optInt(String k, int def) {
        try { return map.containsKey(k) ? (int) num(k) : def; } catch (Exception e) { return def; }
    }
    public long optLong(String k, long def) {
        try { return map.containsKey(k) ? (long) num(k) : def; } catch (Exception e) { return def; }
    }
    public double optDouble(String k, double def) {
        try { return map.containsKey(k) ? num(k) : def; } catch (Exception e) { return def; }
    }
    private double num(String k) throws JSONException {
        Object v = get(k);
        if (v instanceof Number) return ((Number) v).doubleValue();
        return Double.parseDouble(String.valueOf(v));
    }
    public Iterator<String> keys() { return map.keySet().iterator(); }
    public String toString() { return write(this); }

    static String write(Object v) {
        if (v == null || v == NULL) return "null";
        if (v instanceof String) {
            StringBuilder b = new StringBuilder("\"");
            for (char c : ((String) v).toCharArray()) {
                if (c == '"') b.append("\\\"");
                else if (c == '\\') b.append("\\\\");
                else if (c == '\n') b.append("\\n");
                else b.append(c);
            }
            return b.append("\"").toString();
        }
        if (v instanceof Number || v instanceof Boolean) return String.valueOf(v);
        if (v instanceof JSONObject) {
            StringBuilder b = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Object> e : ((JSONObject) v).map.entrySet()) {
                if (!first) b.append(",");
                first = false;
                b.append(write(e.getKey())).append(":").append(write(e.getValue()));
            }
            return b.append("}").toString();
        }
        if (v instanceof JSONArray) {
            StringBuilder b = new StringBuilder("[");
            JSONArray a = (JSONArray) v;
            for (int i = 0; i < a.length(); i++) {
                if (i > 0) b.append(",");
                b.append(write(a.opt(i)));
            }
            return b.append("]").toString();
        }
        return "\"" + v + "\"";
    }

    static final class Parser {
        private final String s;
        private int i;
        Parser(String s) { this.s = s; }
        void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }
        Object parse() throws JSONException {
            ws();
            if (i >= s.length()) throw new JSONException("empty");
            char c = s.charAt(i);
            if (c == '{') return object();
            if (c == '[') return array();
            if (c == '"') return string();
            if (c == 't') { expect("true"); return Boolean.TRUE; }
            if (c == 'f') { expect("false"); return Boolean.FALSE; }
            if (c == 'n') { expect("null"); return NULL; }
            return number();
        }
        void expect(String x) throws JSONException {
            if (!s.startsWith(x, i)) throw new JSONException("bad token at " + i);
            i += x.length();
        }
        JSONObject object() throws JSONException {
            JSONObject o = new JSONObject(); i++; ws();
            if (i < s.length() && s.charAt(i) == '}') { i++; return o; }
            while (i < s.length()) {
                ws(); String k = string(); ws();
                if (s.charAt(i++) != ':') throw new JSONException("expected :");
                o.put(k, parse()); ws();
                if (i < s.length() && s.charAt(i) == ',') { i++; continue; }
                if (i < s.length() && s.charAt(i) == '}') { i++; return o; }
                throw new JSONException("bad object");
            }
            throw new JSONException("unterminated object");
        }
        JSONArray array() throws JSONException {
            JSONArray a = new JSONArray(); i++; ws();
            if (i < s.length() && s.charAt(i) == ']') { i++; return a; }
            while (i < s.length()) {
                a.put(parse()); ws();
                if (i < s.length() && s.charAt(i) == ',') { i++; continue; }
                if (i < s.length() && s.charAt(i) == ']') { i++; return a; }
                throw new JSONException("bad array");
            }
            throw new JSONException("unterminated array");
        }
        String string() throws JSONException {
            if (s.charAt(i++) != '"') throw new JSONException("expected string");
            StringBuilder b = new StringBuilder();
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') return b.toString();
                if (c == '\\') {
                    char e = s.charAt(i++);
                    if (e == 'n') b.append('\n');
                    else if (e == 'r') b.append('\r');
                    else if (e == 't') b.append('\t');
                    else if (e == 'u') {
                        b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                    } else b.append(e);
                } else b.append(c);
            }
            throw new JSONException("unterminated string");
        }
        Object number() throws JSONException {
            int st = i;
            while (i < s.length() && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '-'
                    || s.charAt(i) == '+' || s.charAt(i) == '.' || s.charAt(i) == 'e' || s.charAt(i) == 'E')) i++;
            if (st == i) throw new JSONException("bad number");
            String n = s.substring(st, i);
            if (n.contains(".") || n.contains("e") || n.contains("E")) return Double.parseDouble(n);
            return Long.parseLong(n);
        }
    }
}
