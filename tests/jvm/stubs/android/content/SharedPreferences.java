package android.content;

import java.util.Set;

public interface SharedPreferences {
    String getString(String key, String def);
    int getInt(String key, int def);
    boolean getBoolean(String key, boolean def);
    Set<String> getStringSet(String key, Set<String> def);
    Editor edit();

    interface Editor {
        Editor putString(String key, String value);
        Editor putInt(String key, int value);
        Editor putBoolean(String key, boolean value);
        Editor putStringSet(String key, Set<String> value);
        Editor remove(String key);
        void apply();
    }
}
