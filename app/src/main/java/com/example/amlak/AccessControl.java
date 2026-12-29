package com.example.amlak;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.Toast;

public final class AccessControl {

    private static final String PREF = "amlak_access_v3";

    private AccessControl() {}

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static boolean isManager(Context c) {
        return BuildConfig.IS_OWNER;
    }

    public static boolean isActivated(Context c) {
        if (BuildConfig.IS_OWNER) return true;
        return p(c).getBoolean("activated", false);
    }

    public static boolean requireAccess(Activity a) {
        if (isActivated(a)) return true;

        Intent intent = new Intent(a, ActivationActivity.class);
        a.startActivity(intent);
        a.finish();
        return false;
    }

    public static void showAdmin(Activity a) {
        if (!BuildConfig.IS_OWNER) {
            Toast.makeText(a, "دسترسی مدیر ندارید",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!AccessKeyManager.createOwnerKey()) {
            Toast.makeText(a, "ساخت کلید مالک ناموفق بود",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String publicKey = AccessKeyManager.getPublicKey();

        if (publicKey == null) {
            Toast.makeText(a, "دریافت کلید عمومی ناموفق بود",
                    Toast.LENGTH_LONG).show();
            return;
        }

        EditText field = new EditText(a);
        field.setText(publicKey);
        field.setTextIsSelectable(true);

        new AlertDialog.Builder(a)
                .setTitle("کلید عمومی مالک")
                .setMessage("این کلید را برای ساخت نسخه کاربران نگهداری کن.")
                .setView(field)
                .setPositiveButton("باشه", null)
                .show();
    }
}
