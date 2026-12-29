
package com.example.amlak;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;

public class CategoryActivity extends Activity {

    String category = "";
    LinearLayout list;
    EditText search;

    int gold = 0xFFC7A35B;
    int navy = 0xFF111D30;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        category = getIntent().getStringExtra("type");
        if (category == null) category = "همه املاک";

        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(16, 16, 16, 12);
        root.setBackgroundColor(0xFFF7F5F0);

        TextView title = new TextView(this);
        title.setText("✦  " + category);
        title.setTextSize(21);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(10, 18, 10, 18);
        title.setBackgroundColor(gold);
        root.addView(title);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setHint("جست‌وجو در " + category);
        search.setPadding(14, 12, 14, 12);
        root.addView(search);

        TextView back = new TextView(this);
        back.setText("‹  بازگشت به صفحه اصلی");
        back.setTextSize(15);
        back.setTextColor(navy);
        back.setPadding(8, 14, 8, 14);
        back.setOnClickListener(v -> finish());
        root.addView(back);

        ScrollView scroll = new ScrollView(this);
        list = new LinearLayout(this);
        list.setOrientation(1);
        scroll.addView(list);

        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);

        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}

            public void onTextChanged(CharSequence s, int st, int before, int count) {
                render();
            }

            public void afterTextChanged(android.text.Editable e) {}
        });

        render();
    }

    void render() {
        list.removeAllViews();

        JSONArray data = PropertyStorage.getProperties(this);
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        int count = 0;

        for (int i = 0; i < data.length(); i++) {

            JSONObject o = data.optJSONObject(i);
            if (o == null) continue;

            String type = o.optString("type", "فروش مسکونی");

            if (!category.equals("همه املاک") && !type.equals(category)) {
                continue;
            }

            String hay = (
                o.optString("title") + " " +
                o.optString("address") + " " +
                o.optString("price") + " " +
                o.optString("area") + " " +
                o.optString("phone") + " " +
                o.optString("notes")
            ).toLowerCase(Locale.ROOT);

            if (!hay.contains(q)) continue;

            count++;

            TextView item = new TextView(this);

            item.setText(
                o.optString("title") + "\n" +
                type + "\n" +
                "قیمت: " + o.optString("price") + "\n" +
                "آدرس: " + o.optString("address") + "\n" +
                "متراژ: " + o.optString("area") + " متر\n" +
                "تلفن: " + o.optString("phone")
            );

            item.setTextSize(15);
            item.setTextColor(navy);
            item.setPadding(16, 18, 16, 18);

            android.graphics.drawable.GradientDrawable bg =
                new android.graphics.drawable.GradientDrawable();

            bg.setColor(Color.WHITE);
            bg.setCornerRadius(18);
            bg.setStroke(2, 0xFFE8E1D4);

            item.setBackground(bg);

            LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, -2);

            lp.setMargins(0, 8, 0, 8);
            list.addView(item, lp);
        }

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("در این دسته آگهی‌ای پیدا نشد.");
            empty.setTextSize(15);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(10, 35, 10, 35);
            list.addView(empty);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (list != null) render();
    }
}
