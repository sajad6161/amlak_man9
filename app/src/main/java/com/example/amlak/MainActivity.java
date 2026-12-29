
package com.example.amlak;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout list,root;
    EditText search;
    String selected="همه املاک";
    double minPrice=0,maxPrice=Double.MAX_VALUE,minArea=0,maxArea=Double.MAX_VALUE;

    final String[] cats={"همه املاک","اجاره مسکونی","فروش مسکونی","فروش تجاری","اجاره تجاری","زمین و کلنگی"};
    final String[] icons={"⌂","⌂","▣","▤","▥","△"};

    int navy=0xFF111D30,gold=0xFFC7A35B,cream=0xFFF7F5F0,ink=0xFF242B34;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        if(!AccessControl.requireAccess(this)) return;
        build();
    }

    void build() {
        boolean light=getSharedPreferences("amlak_ui",0).getBoolean("light",false);
        if(light){cream=Color.WHITE;ink=0xFF242B34;}
        else{cream=0xFFF7F5F0;ink=0xFF242B34;}

        root=new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(14),dp(10),dp(14),dp(8));
        root.setBackgroundColor(cream);

        ScrollView page=new ScrollView(this);
        LinearLayout content=new LinearLayout(this);
        content.setOrientation(1);
        page.addView(content);

        LinearLayout header=new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16),dp(14),dp(16),dp(14));
        header.setBackground(round(navy,dp(18)));

        LinearLayout brand=new LinearLayout(this);
        brand.setOrientation(1);
        brand.addView(txt("املاک من",25,Color.WHITE,true));
        brand.addView(txt("سامانه مدیریت و جست‌وجوی املاک",12,0xFFE0CDA5,false));

        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));

        Button admin=button("⚙ مدیر",gold,navy);
        header.addView(admin);
        admin.setOnClickListener(v->AccessControl.showAdmin(this));
        content.addView(header);

        TextView welcome=txt("ملک مناسب خود را پیدا کنید",19,ink,true);
        welcome.setPadding(dp(3),dp(18),dp(3),dp(10));
        content.addView(welcome);

        search=new EditText(this);
        search.setSingleLine(true);
        search.setHint("عنوان، آدرس، قیمت، متراژ یا شماره تماس");
        search.setTextSize(14);
        search.setPadding(dp(14),dp(11),dp(14),dp(11));
        search.setBackground(round(Color.WHITE,dp(13)));
        content.addView(search);

        LinearLayout filterRow=new LinearLayout(this);
        filterRow.setPadding(0,dp(7),0,dp(5));

        Button filters=button("فیلتر پیشرفته  ⌄",navy,Color.WHITE);
        Button reset=button("پاک‌کردن فیلتر",0xFFE9E2D6,navy);

        filterRow.addView(filters,new LinearLayout.LayoutParams(0,-2,1));
        filterRow.addView(reset,new LinearLayout.LayoutParams(0,-2,1));
        content.addView(filterRow);

        filters.setOnClickListener(v->filterDialog());

        reset.setOnClickListener(v->{
            selected="همه املاک";
            minPrice=0;
            maxPrice=Double.MAX_VALUE;
            minArea=0;
            maxArea=Double.MAX_VALUE;
            render();
        });

        content.addView(txt("دسته‌بندی املاک",17,ink,true));

        GridLayout grid=new GridLayout(this);
        grid.setColumnCount(3);

        for(int i=0;i<cats.length;i++) {
            final String c=cats[i];

            LinearLayout tile=new LinearLayout(this);
            tile.setOrientation(1);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(dp(4),dp(9),dp(4),dp(9));
            tile.setBackground(round(Color.WHITE,dp(13)));

            tile.addView(txt(icons[i],25,gold,true));
            tile.addView(txt(c,11,ink,true));

            GridLayout.LayoutParams gp=new GridLayout.LayoutParams();
            gp.width=0;
            gp.height=dp(78);
            gp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);
            gp.setMargins(dp(3),dp(4),dp(3),dp(4));

            grid.addView(tile,gp);

            tile.setOnClickListener(v->{
                selected=c;
                render();
            });
        }

        content.addView(grid);

        LinearLayout row=new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView results=txt("آگهی‌های ثبت‌شده",18,ink,true);
        row.addView(results,new LinearLayout.LayoutParams(0,-2,1));

        Button add=button("＋ ثبت ملک",navy,Color.WHITE);
        row.addView(add);

        add.setOnClickListener(v->{
            Intent in=new Intent(this,PropertyFormActivity.class);
            if(!selected.equals("همه املاک")) {
                in.putExtra("type",selected);
            }
            startActivity(in);
        });

        row.setPadding(0,dp(15),0,dp(7));
        content.addView(row);

        list=new LinearLayout(this);
        list.setOrientation(1);
        content.addView(list);

        root.addView(page,new LinearLayout.LayoutParams(-1,0,1));

        TextView contact=txt(
            "ارتباط با مدیر  |  مهندس شیرزاد  |  09215464521",
            13,gold,true
        );

        contact.setGravity(Gravity.CENTER);
        contact.setPadding(0,dp(10),0,dp(4));

        contact.setOnClickListener(v->
            new android.app.AlertDialog.Builder(this)
                .setTitle("ارتباط با مهندس شیرزاد")
                .setItems(new String[]{"تماس تلفنی","ارسال پیامک"},(d,w)->
                    startActivity(new Intent(
                        w==0?Intent.ACTION_DIAL:Intent.ACTION_SENDTO,
                        Uri.parse((w==0?"tel:":"smsto:")+"09215464521")
                    ))
                ).show()
        );

        root.addView(contact);
        setContentView(root);

        search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int b,int c){render();}
            public void afterTextChanged(android.text.Editable e){}
        });

        render();
    }

    EditText number(String hint) {
        EditText e=new EditText(this);
        e.setSingleLine(true);
        e.setInputType(2);
        e.setHint(hint);
        return e;
    }

    TextView label(String s) {
        return txt(s,13,ink,true);
    }

    double parse(String s,double d) {
        try {
            return Double.parseDouble(s.replace(",","").trim());
        } catch(Exception e) {
            return d;
        }
    }

    void filterDialog() {
        LinearLayout box=new LinearLayout(this);
        box.setPadding(dp(18),dp(4),dp(18),dp(4));
        box.setOrientation(1);

        Spinner cat=new Spinner(this);
        cat.setAdapter(new ArrayAdapter<String>(
            this,android.R.layout.simple_spinner_dropdown_item,cats
        ));

        for(int i=0;i<cats.length;i++) {
            if(cats[i].equals(selected)) cat.setSelection(i);
        }

        box.addView(label("دسته‌بندی"));
        box.addView(cat);

        EditText p1=number("حداقل قیمت (تومان)");
        EditText p2=number("حداکثر قیمت (تومان)");
        EditText a1=number("حداقل متراژ (متر)");
        EditText a2=number("حداکثر متراژ (متر)");

        box.addView(p1);
        box.addView(p2);
        box.addView(a1);
        box.addView(a2);

        new android.app.AlertDialog.Builder(this)
            .setTitle("فیلتر حرفه‌ای آگهی‌ها")
            .setView(box)
            .setPositiveButton("اعمال فیلتر",(d,w)->{
                selected=String.valueOf(cat.getSelectedItem());
                minPrice=parse(p1.getText().toString(),0);
                maxPrice=parse(p2.getText().toString(),Double.MAX_VALUE);
                minArea=parse(a1.getText().toString(),0);
                maxArea=parse(a2.getText().toString(),Double.MAX_VALUE);
                render();
            })
            .setNegativeButton("انصراف",null)
            .show();
    }

    int dp(int x) {
        return (int)(x*getResources().getDisplayMetrics().density+.5f);
    }

    TextView txt(String s,int z,int c,boolean b) {
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextSize(z);
        t.setTextColor(c);
        if(b)t.setTypeface(null,Typeface.BOLD);
        return t;
    }

    android.graphics.drawable.GradientDrawable round(int c,int r) {
        android.graphics.drawable.GradientDrawable d=
            new android.graphics.drawable.GradientDrawable();
        d.setColor(c);
        d.setCornerRadius(r);
        d.setStroke(dp(1),0xFFE8E1D4);
        return d;
    }

    Button button(String s,int bg,int fg) {
        Button b=new Button(this);
        b.setText(s);
        b.setTextSize(12);
        b.setTextColor(fg);
        b.setAllCaps(false);
        b.setBackground(round(bg,dp(12)));
        return b;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(list!=null)render();
    }

    @Override
    protected void onActivityResult(int req,int res,Intent data) {
        super.onActivityResult(req,res,data);
        if(BackupManager.handle(this,req,res,data))return;
    }

    void render() {
        if(list==null)return;

        list.removeAllViews();
        JSONArray data=PropertyStorage.getProperties(this);
        String q=search==null?"":search.getText().toString().trim().toLowerCase(Locale.ROOT);
        int count=0;

        for(int i=0;i<data.length();i++) {
            JSONObject o=data.optJSONObject(i);
            if(o==null)continue;

            String type=o.optString("type","فروش مسکونی");

            if(!selected.equals("همه املاک")&&!type.equals(selected))continue;

            double price=parse(o.optString("price").replaceAll("[^0-9.]",""),-1);
            double area=parse(o.optString("area"),-1);

            if(price>=0&&(price<minPrice||price>maxPrice))continue;
            if(area>=0&&(area<minArea||area>maxArea))continue;

            String hay=(o.optString("title")+" "+o.optString("address")+" "+
                o.optString("phone")+" "+o.optString("price")+" "+
                o.optString("area")).toLowerCase(Locale.ROOT);

            if(!hay.contains(q))continue;

            count++;

            LinearLayout card=new LinearLayout(this);
            card.setOrientation(1);
            card.setPadding(dp(11),dp(11),dp(11),dp(11));
            card.setBackground(round(Color.WHITE,dp(16)));

            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
            cp.setMargins(0,dp(5),0,dp(8));
            card.setLayoutParams(cp);

            ImageView image=new ImageView(this);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(165)));

            String photo=o.optString("photo","");

            if(photo.isEmpty()&&o.optJSONArray("photos")!=null&&
                o.optJSONArray("photos").length()>0) {
                photo=o.optJSONArray("photos").optString(0);
            }

            try {
                if(photo.startsWith("content://"))
                    image.setImageURI(Uri.parse(photo));
                else if(photo.startsWith("/"))
                    image.setImageURI(Uri.fromFile(new File(photo)));
                else
                    image.setImageResource(R.drawable.property_placeholder);
            } catch(Exception e) {
                image.setImageResource(R.drawable.property_placeholder);
            }

            card.addView(image);

            TextView info=txt(
                o.optString("title")+"\n"+type+"  |  "+o.optString("price")+
                "\n"+o.optString("address")+
                "\nمتراژ: "+o.optString("area")+" متر  |  اتاق: "+
                o.optString("rooms")+"\nتماس: "+o.optString("phone"),
                14,ink,false
            );

            info.setPadding(0,dp(9),0,dp(7));
            card.addView(info);

            LinearLayout actions=new LinearLayout(this);
            final int ix=i;

            Button edit=button("ویرایش",navy,Color.WHITE);
            edit.setOnClickListener(v->{
                Intent in=new Intent(this,PropertyFormActivity.class);
                in.putExtra("index",ix);
                startActivity(in);
            });

            Button call=button("تماس",gold,navy);
            call.setOnClickListener(v->{
                String p=o.optString("phone");
                if(!p.isEmpty())
                    startActivity(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+Uri.encode(p))));
            });

            Button del=button("حذف",0xFFF2E9E5,0xFF8A352A);
            del.setOnClickListener(v->
                new android.app.AlertDialog.Builder(this)
                    .setMessage("این آگهی حذف شود؟")
                    .setNegativeButton("انصراف",null)
                    .setPositiveButton("حذف",(d,w)->{
                        PropertyStorage.deleteProperty(this,ix);
                        render();
                    }).show()
            );

            actions.addView(edit,new LinearLayout.LayoutParams(0,-2,1));
            actions.addView(call,new LinearLayout.LayoutParams(0,-2,1));
            actions.addView(del,new LinearLayout.LayoutParams(0,-2,1));

            card.addView(actions);
            list.addView(card);
        }

        if(count==0) {
            TextView empty=txt("آگهی مطابق فیلترهای انتخابی پیدا نشد.",14,ink,false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0,dp(28),0,dp(28));
            list.addView(empty);
        }
    }
}
