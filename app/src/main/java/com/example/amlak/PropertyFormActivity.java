
package com.example.amlak;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;

public class PropertyFormActivity extends Activity {
    EditText title,address,price,area,rooms,phone,notes;
    Spinner type;
    TextView photoLabel;
    ArrayList<String> photos=new ArrayList<>();
    int index=-1;

    static final int PICK_IMAGES=44,TAKE_PHOTO=45;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        index=getIntent().getIntExtra("index",-1);

        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(18,18,18,18);
        root.setBackgroundColor(0xFFF7F5F0);

        ScrollView sc=new ScrollView(this);
        sc.addView(root);

        TextView heading=new TextView(this);
        heading.setText(index<0?"ثبت آگهی جدید":"ویرایش آگهی");
        heading.setTextSize(23);
        heading.setTextColor(0xFF111D30);
        heading.setPadding(0,0,0,12);
        root.addView(heading);

        title=field(root,"عنوان ملک *");
        address=field(root,"آدرس و محله *");
        price=field(root,"قیمت به تومان *");
        area=field(root,"متراژ (متر)");
        rooms=field(root,"تعداد اتاق");
        phone=field(root,"شماره تماس مالک");

        type=new Spinner(this);
        type.setAdapter(new ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            new String[]{
                "اجاره مسکونی",
                "فروش مسکونی",
                "فروش تجاری",
                "اجاره تجاری",
                "زمین و کلنگی"
            }
        ));

        // دریافت دسته انتخاب‌شده از صفحه اصلی
        String initialType=getIntent().getStringExtra("type");

        if(initialType!=null) {
            for(int i=0;i<type.getCount();i++) {
                if(type.getItemAtPosition(i).toString().equals(initialType)) {
                    type.setSelection(i);
                    break;
                }
            }
        }

        root.addView(type);

        notes=field(root,"توضیحات و امکانات ملک");

        Button camera=button("📷 عکس‌برداری با دوربین");
        root.addView(camera);

        camera.setOnClickListener(v->{
            Intent in=new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if(in.resolveActivity(getPackageManager())!=null)
                startActivityForResult(in,TAKE_PHOTO);
            else
                Toast.makeText(this,"دوربین در دسترس نیست",Toast.LENGTH_SHORT).show();
        });

        Button gallery=button("▧ انتخاب چند عکس از گالری");
        root.addView(gallery);

        gallery.setOnClickListener(v->{
            Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            in.addCategory(Intent.CATEGORY_OPENABLE);
            in.setType("image/*");
            in.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
            startActivityForResult(in,PICK_IMAGES);
        });

        photoLabel=new TextView(this);
        photoLabel.setText("هنوز عکسی انتخاب نشده است");
        photoLabel.setPadding(0,10,0,12);
        root.addView(photoLabel);

        Button save=button(index<0?"ذخیره آگهی":"ذخیره تغییرات");
        root.addView(save);
        save.setOnClickListener(v->save());

        if(index>=0) load();

        setContentView(sc);
    }

    EditText field(LinearLayout p,String h) {
        EditText e=new EditText(this);
        e.setHint(h);
        e.setTextSize(15);
        e.setPadding(12,10,12,10);
        p.addView(e);
        return e;
    }

    Button button(String s) {
        Button b=new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundColor(0xFF111D30);
        b.setPadding(8,10,8,10);
        return b;
    }

    void load() {
        JSONObject o=PropertyStorage.getProperties(this).optJSONObject(index);

        if(o==null) {
            finish();
            return;
        }

        title.setText(o.optString("title"));
        address.setText(o.optString("address"));
        price.setText(o.optString("price"));
        area.setText(o.optString("area"));
        rooms.setText(o.optString("rooms"));
        phone.setText(o.optString("phone"));
        notes.setText(o.optString("notes"));

        String t=o.optString("type");

        for(int i=0;i<type.getCount();i++) {
            if(type.getItemAtPosition(i).toString().equals(t)) {
                type.setSelection(i);
                break;
            }
        }

        JSONArray a=o.optJSONArray("photos");

        if(a!=null) {
            for(int i=0;i<a.length();i++) {
                photos.add(a.optString(i));
            }
        }

        if(photos.isEmpty()&&!o.optString("photo").isEmpty()) {
            photos.add(o.optString("photo"));
        }

        updatePhotoLabel();
    }

    @Override
    protected void onActivityResult(int req,int res,Intent data) {
        super.onActivityResult(req,res,data);

        if(res!=RESULT_OK||data==null)return;

        if(req==PICK_IMAGES) {
            try {
                if(data.getClipData()!=null) {
                    for(int i=0;i<data.getClipData().getItemCount();i++) {
                        Uri u=data.getClipData().getItemAt(i).getUri();
                        persist(u);
                        photos.add(u.toString());
                    }
                } else if(data.getData()!=null) {
                    Uri u=data.getData();
                    persist(u);
                    photos.add(u.toString());
                }
            } catch(Exception ignored) {}

            updatePhotoLabel();

        } else if(req==TAKE_PHOTO) {
            Object obj=data.getExtras()==null?null:data.getExtras().get("data");

            if(obj instanceof Bitmap) {
                try {
                    File f=new File(
                        getFilesDir(),
                        "property_"+System.currentTimeMillis()+".jpg"
                    );

                    FileOutputStream out=new FileOutputStream(f);
                    ((Bitmap)obj).compress(Bitmap.CompressFormat.JPEG,92,out);
                    out.close();

                    photos.add(f.getAbsolutePath());
                    updatePhotoLabel();

                } catch(Exception e) {
                    Toast.makeText(this,"ذخیره عکس دوربین ناموفق بود",Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    void persist(Uri u) {
        try {
            getContentResolver().takePersistableUriPermission(
                u,Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch(Exception ignored) {}
    }

    void updatePhotoLabel() {
        photoLabel.setText(photos.size()+" عکس انتخاب شده است");
    }

    void save() {
        String t=title.getText().toString().trim();
        String a=address.getText().toString().trim();
        String p=price.getText().toString().trim();

        if(t.isEmpty()||a.isEmpty()||p.isEmpty()) {
            Toast.makeText(this,"عنوان، آدرس و قیمت الزامی است",Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject o=new JSONObject();

        try {
            o.put("title",t);
            o.put("address",a);
            o.put("price",p);
            o.put("area",area.getText().toString().trim());
            o.put("rooms",rooms.getText().toString().trim());
            o.put("phone",phone.getText().toString().trim());
            o.put("type",String.valueOf(type.getSelectedItem()));
            o.put("notes",notes.getText().toString().trim());

            JSONArray aPhotos=new JSONArray();

            for(String x:photos) {
                aPhotos.put(x);
            }

            o.put("photos",aPhotos);
            o.put("photo",photos.isEmpty()?"":photos.get(0));
            o.put("updated",System.currentTimeMillis());

        } catch(Exception e) {
            Toast.makeText(this,"خطا در ساخت اطلاعات",Toast.LENGTH_SHORT).show();
            return;
        }

        if(index<0)
            PropertyStorage.addProperty(this,o);
        else
            PropertyStorage.updateProperty(this,index,o);

        Toast.makeText(this,"آگهی ذخیره شد",Toast.LENGTH_SHORT).show();
        finish();
    }
}
