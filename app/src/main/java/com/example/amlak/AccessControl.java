```java
package com.example.amlak;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

/**
 * موقتاً بدون سیستم کد تأیید و فعال‌سازی
 */
public final class AccessControl {

    private static final String PREF = "amlak_access_v3";

    private AccessControl() {}

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static boolean isActivated(Context c) {
        return true;
    }

    public static boolean isManager(Context c) {
        return true;
    }

    public static boolean requireAccess(Activity a) {
        return true;
    }

    public static void showAdmin(Activity a) {
        Toast.makeText(a, "پنل مدیریت", Toast.LENGTH_SHORT).show();
    }
}
```
