package uz.mimigoals;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.MessageDigest;

/**
 * Foydalanuvchilarni saqlaydi. Ma'lumotlar bazasi yo'q: faqat SharedPreferences
 * (kalit-qiymat). Parol ochiq holda emas, SHA-256 xesh ko'rinishida saqlanadi.
 */
final class UserStore {
    private static final String PREFS = "users";

    private final SharedPreferences prefs;

    UserStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    boolean exists(String username) {
        return prefs.contains("p_" + key(username));
    }

    /** Yangi foydalanuvchi qo'shadi. Login band bo'lsa false qaytaradi. */
    boolean add(String username, String fullName, String password) {
        if (exists(username)) {
            return false;
        }
        String k = key(username);
        prefs.edit()
                .putString("p_" + k, hash(password))
                .putString("n_" + k, fullName)
                .apply();
        return true;
    }

    /** Muvaffaqiyatli bo'lsa to'liq ismni, aks holda null qaytaradi. */
    String login(String username, String password) {
        String k = key(username);
        String saved = prefs.getString("p_" + k, null);
        if (saved == null || !saved.equals(hash(password))) {
            return null;
        }
        return prefs.getString("n_" + k, username);
    }

    private static String key(String username) {
        return username.trim().toLowerCase();
    }

    private static String hash(String password) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
