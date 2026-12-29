
package com.example.amlak;

import android.app.Activity;
import android.content.Context;
import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.Toast;

public final class AccessControl {

    private static final String PREF = "amlak_access_v3";

    private AccessControl() {}

    private static android.content.SharedPreferences p(Context c) {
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

        if (!AccessKeyManager.createOwnerKey()) {
            Toast.makeText(a,
                    "ساخت کلید مالک ناموفق بود",
                    Toast.LENGTH_LONG).show();
            return;
        }

        String publicKey = AccessKeyManager.getPublicKey();

        if (publicKey == null) {
            Toast.makeText(a,
                    "دریافت کلید عمومی ناموفق بود",
                    Toast.LENGTH_LONG).show();
            return;
        }

        EditText field = new EditText(a);
        field.setText(publicKey);
        field.setTextIsSelectable(true);
        field.setSingleLine(false);

        new AlertDialog.Builder(a)
                .setTitle("کلید عمومی مالک")
                .setMessage("این کلید را کپی و نزد خودت نگهداری کن.")
                .setView(field)
                .setPositiveButton("باشه", null)
                .show();
    }
}
