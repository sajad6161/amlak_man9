package com.example.amlak;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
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

        String[] options = {
                "ساخت کد فعال‌سازی کاربر",
                "نمایش کلید عمومی مالک"
        };

        new AlertDialog.Builder(a)
                .setTitle("پنل مدیریت املاک")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        createUserCode(a);
                    } else {
                        showPublicKey(a);
                    }
                })
                .setNegativeButton("بستن", null)
                .show();
    }

    private static void createUserCode(Activity a) {

        EditText phone = new EditText(a);
        phone.setHint("شماره موبایل کاربر");
        phone.setSingleLine(true);
        phone.setInputType(3);

        new AlertDialog.Builder(a)
                .setTitle("ساخت کد فعال‌سازی")
                .setMessage("شماره موبایل کاربر را وارد کنید:")
                .setView(phone)
                .setPositiveButton("تولید کد", (dialog, which) -> {

                    String number = phone.getText()
                            .toString().trim();

                    if (number.isEmpty()) {
                        Toast.makeText(a,
                                "شماره موبایل را وارد کنید",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String code = AccessKeyManager.signPhone(number);

                    if (code == null) {
                        Toast.makeText(a,
                                "تولید کد ناموفق بود",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    showGeneratedCode(a, number, code);
                })
                .setNegativeButton("انصراف", null)
                .show();
    }

    private static void showGeneratedCode(
            Activity a, String phone, String code) {

        LinearLayout layout = new LinearLayout(a);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 8, 24, 8);

        TextView number = new TextView(a);
        number.setText("شماره موبایل: " + phone);
        layout.addView(number);

        EditText result = new EditText(a);
        result.setText(code);
        result.setTextIsSelectable(true);
        result.setSingleLine(false);
        result.setMinLines(3);
        layout.addView(result);

        new AlertDialog.Builder(a)
                .setTitle("کد فعال‌سازی آماده شد")
                .setMessage("این کد را برای همین کاربر ارسال کنید.")
                .setView(layout)
                .setPositiveButton("کپی کد", (dialog, which) -> {
                    ClipboardManager clipboard =
                            (ClipboardManager) a.getSystemService(
                                    Context.CLIPBOARD_SERVICE);

                    if (clipboard != null) {
                        clipboard.setPrimaryClip(
                                ClipData.newPlainText("Activation Code", code));

                        Toast.makeText(a,
                                "کد کپی شد",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("بستن", null)
                .show();
    }

    private static void showPublicKey(Activity a) {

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
        field.setMinLines(4);

        new AlertDialog.Builder(a)
                .setTitle("کلید عمومی مالک")
                .setMessage("این کلید برای اعتبارسنجی کد کاربران است.")
                .setView(field)
                .setPositiveButton("کپی کلید", (dialog, which) -> {

                    ClipboardManager clipboard =
                            (ClipboardManager) a.getSystemService(
                                    Context.CLIPBOARD_SERVICE);

                    if (clipboard != null) {
                        clipboard.setPrimaryClip(
                                ClipData.newPlainText(
                                        "Owner Public Key", publicKey));

                        Toast.makeText(a,
                                "کلید عمومی کپی شد",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("بستن", null)
                .show();
    }
}
