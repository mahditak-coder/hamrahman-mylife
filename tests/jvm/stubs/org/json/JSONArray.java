package org.json;

import java.util.ArrayList;
import java.util.List;

public class JSONArray {
    private final List<Object> list = new ArrayList<Object>();
    public JSONArray() {}
    public JSONArray(String src) throws JSONException {
        Object v = new JSONObject.Parser(src).parse();
        if (!(v instanceof JSONArray)) throw new JSONException("not an array");
        list.addAll(((JSONArray) v).list);
    }
    public JSONArray put(Object v) { list.add(v); return this; }
    public int length() { return list.size(); }
    public Object opt(int i) { return i >= 0 && i < list.size() ? list.get(i) : null; }
    public JSONObject getJSONObject(int i) throws JSONException {
        Object v = opt(i);
        if (v instanceof JSONObject) return (JSONObject) v;
        throw new JSONException("not object at " + i);
    }
    public String optString(int i, String def) {
        Object v = opt(i);
        return (v == null || v == JSONObject.NULL) ? def : String.valueOf(v);
    }
}
