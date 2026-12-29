
package com.example.amlak;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class ActivationActivity extends Activity {

    private static final String PREF = "amlak_access_v3";
    private static final String PUBLIC_KEY = "PUT_OWNER_PUBLIC_KEY_HERE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(Color.rgb(20, 25, 35));

        TextView title = new TextView(this);
        title.setText("فعال‌سازی املاک من");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        EditText phone = new EditText(this);
        phone.setHint("شماره موبایل");
        phone.setSingleLine(true);
        phone.setInputType(3);
        root.addView(phone);

        EditText code = new EditText(this);
        code.setHint("کد اختصاصی فعال‌سازی");
        code.setSingleLine(true);
        root.addView(code);

        Button activate = new Button(this);
        activate.setText("فعال‌سازی");
        root.addView(activate);

        setContentView(root);

        activate.setOnClickListener(v -> {
            String p = phone.getText().toString().trim();
            String c = code.getText().toString().trim();

            if (p.isEmpty() || c.isEmpty()) {
                Toast.makeText(this, "شماره و کد را وارد کنید",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (PUBLIC_KEY.equals("PUT_OWNER_PUBLIC_KEY_HERE")) {
                Toast.makeText(this, "کلید مالک هنوز تنظیم نشده است",
                        Toast.LENGTH_LONG).show();
                return;
            }

            if (AccessKeyManager.verifyPhone(p, c, PUBLIC_KEY)) {
                getSharedPreferences(PREF, MODE_PRIVATE)
                        .edit()
                        .putBoolean("activated", true)
                        .putString("phone", p)
                        .apply();

                Toast.makeText(this, "فعال‌سازی موفق بود",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();

            } else {
                Toast.makeText(this, "شماره یا کد اشتباه است",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
