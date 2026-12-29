package com.example.amlak;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Locale;
import java.io.File;

public class CategoryActivity extends Activity {

    String category = "";
    LinearLayout list;
    EditText search;

    int gold = 0xFFC7A35B;
    int navy = 0xFF111D30;
    int ink = 0xFF242B34;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        category = getIntent().getStringExtra("type");
        if (category == null) category = "همه املاک";

        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        buildPage();
    }

    void buildPage() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(14), dp(12), dp(14), dp(10));
        root.setBackgroundColor(0xFFF7F5F0);

        TextView title = txt("✦  " + category, 22, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(10, dp(18), 10, dp(18));
        title.setBackground(round(gold, dp(16)));
        root.addView(title);

        TextView back = txt("‹  بازگشت به صفحه اصلی", 14, navy, true);
        back.setPadding(5, dp(12), 5, dp(12));
        back.setOnClickListener(v -> finish());
        root.addView(back);

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setHint("جست‌وجو در " + category);
        search.setPadding(dp(12), dp(10), dp(12), dp(10));
        search.setBackground(round(Color.WHITE, dp(12)));

        searchRow.addView(search, new LinearLayout.LayoutParams(0, dp(52), 1));

        Button add = button("＋ ثبت ملک", gold, Color.WHITE);
        LinearLayout.LayoutParams addParams =
            new LinearLayout.LayoutParams(dp(125), dp(52));
        addParams.setMargins(dp(6), 0, 0, 0);
        searchRow.addView(add, addParams);

        add.setOnClickListener(v -> {
            Intent in = new Intent(this, PropertyFormActivity.class);
            in.putExtra("type", category);
            startActivity(in);
        });

        root.addView(searchRow);

        TextView heading = txt("آگهی‌های " + category, 18, ink, true);
        heading.setPadding(2, dp(16), 2, dp(8));
        root.addView(heading);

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
        if (list == null) return;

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

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(1);
            card.setPadding(dp(11), dp(11), dp(11), dp(11));
            card.setBackground(round(Color.WHITE, dp(15)));

            LinearLayout.LayoutParams cp =
                new LinearLayout.LayoutParams(-1, -2);
            cp.setMargins(0, dp(5), 0, dp(9));
            card.setLayoutParams(cp);

            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(155)));

            String photo = o.optString("photo", "");

            if (photo.isEmpty() && o.optJSONArray("photos") != null &&
                o.optJSONArray("photos").length() > 0) {
                photo = o.optJSONArray("photos").optString(0);
            }

            try {
                if (photo.startsWith("content://")) {
                    image.setImageURI(Uri.parse(photo));
                } else if (photo.startsWith("/")) {
                    image.setImageURI(Uri.fromFile(new File(photo)));
                } else {
                    image.setImageResource(R.drawable.property_placeholder);
                }
            } catch (Exception e) {
                image.setImageResource(R.drawable.property_placeholder);
            }

            card.addView(image);

            TextView info = txt(
                o.optString("title") + "\n" +
                type + "  |  " + o.optString("price") + "\n" +
                "آدرس: " + o.optString("address") + "\n" +
                "متراژ: " + o.optString("area") + " متر  |  اتاق: " +
                o.optString("rooms") + "\n" +
                "تماس: " + o.optString("phone"),
                14, ink, false
            );

            info.setPadding(0, dp(10), 0, dp(8));
            card.addView(info);

            LinearLayout actions = new LinearLayout(this);
            final int ix = i;

            Button edit = button("ویرایش", navy, Color.WHITE);
            edit.setOnClickListener(v -> {
                Intent in = new Intent(this, PropertyFormActivity.class);
                in.putExtra("index", ix);
                startActivity(in);
            });

            Button call = button("تماس", gold, Color.WHITE);
            call.setOnClickListener(v -> {
                String p = o.optString("phone");
                if (!p.isEmpty()) {
                    startActivity(new Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:" + Uri.encode(p))
                    ));
                }
            });

            Button del = button("حذف", 0xFFF2E9E5, 0xFF8A352A);
            del.setOnClickListener(v ->
                new android.app.AlertDialog.Builder(this)
                    .setMessage("این آگهی حذف شود؟")
                    .setNegativeButton("انصراف", null)
                    .setPositiveButton("حذف", (d, w) -> {
                        PropertyStorage.deleteProperty(this, ix);
                        render();
                    }).show()
            );

            actions.addView(edit, new LinearLayout.LayoutParams(0, -2, 1));
            actions.addView(call, new LinearLayout.LayoutParams(0, -2, 1));
            actions.addView(del, new LinearLayout.LayoutParams(0, -2, 1));

            card.addView(actions);
            list.addView(card);
        }

        if (count == 0) {
            TextView empty = txt(
                "هنوز آگهی‌ای در این دسته ثبت نشده است.",
                15, ink, false
            );
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(35), 0, dp(35));
            list.addView(empty);
        }
    }

    int dp(int x) {
        return (int)(x * getResources().getDisplayMetrics().density + .5f);
    }

    TextView txt(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    android.graphics.drawable.GradientDrawable round(int color, int radius) {
        android.graphics.drawable.GradientDrawable d =
            new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(dp(1), 0xFFE8E1D4);
        return d;
    }

    Button button(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(12);
        b.setTextColor(fg);
        b.setAllCaps(false);
        b.setBackground(round(bg, dp(12)));
        return b;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (list != null) render();
    }
}
