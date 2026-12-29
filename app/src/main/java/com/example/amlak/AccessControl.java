package com.example.amlak;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Offline device-local access. Signed invitations can be transferred manually between devices. */
public final class AccessControl {
    private static final String PREF="amlak_access_v3";
    private static final String OWNER_SETUP="AMLAK-1405"; // Initial owner bootstrap; change before public distribution.
    // Offline signatures are a convenience, not equivalent to server-side authentication.
    private static final String SIGNING_KEY="AmlakMan-Offline-Invite-Key-Change-Before-Release-2026";
    private AccessControl(){}
    private static SharedPreferences p(Context c){return c.getSharedPreferences(PREF,0);}
    public static boolean isActivated(Context c){return p(c).getBoolean("activated",false);}
    public static boolean isManager(Context c){return p(c).getBoolean("manager",false);}

    public static boolean requireAccess(Activity a){
        if(isActivated(a)) return true;
        String[] opts={"راه‌اندازی مدیر اصلی این گوشی","فعال‌سازی با کد تأیید مدیر"};
        new AlertDialog.Builder(a).setTitle("فعال‌سازی املاک من")
          .setMessage("برای استفاده، این دستگاه باید توسط مدیر تأیید شود. در حالت آفلاین، کد دعوت باید به‌صورت دستی از مدیر دریافت شود.")
          .setItems(opts,(d,w)->{if(w==0) setupOwner(a);else activate(a);}).setCancelable(false).show();
        return false;
    }
    private static void setupOwner(Activity a){
        LinearLayout box=new LinearLayout(a);box.setPadding(24,8,24,8);box.setOrientation(1);
        EditText bootstrap=new EditText(a);bootstrap.setSingleLine(true);bootstrap.setHint("کد راه‌اندازی اولیه مالک");box.addView(bootstrap);
        EditText name=new EditText(a);name.setSingleLine(true);name.setHint("نام مدیر");box.addView(name);
        EditText pin=new EditText(a);pin.setSingleLine(true);pin.setHint("رمز پنل مدیر (حداقل ۶ رقم)");pin.setInputType(2);box.addView(pin);
        new AlertDialog.Builder(a).setTitle("ساخت مدیر اصلی").setView(box).setPositiveButton("ایجاد مدیر",(d,w)->{
            String b=bootstrap.getText().toString().trim(), n=name.getText().toString().trim(), pass=pin.getText().toString();
            if(!OWNER_SETUP.equals(b)){toast(a,"کد راه‌اندازی صحیح نیست");return;}
            if(pass.length()<6||n.isEmpty()){toast(a,"نام و رمز حداقل ۶ رقمی الزامی است");return;}
            p(a).edit().putString("manager_name",n).putString("pin_hash",hash(pass)).putBoolean("activated",true).putBoolean("manager",true).apply();
            addUser(a,n,"مدیر اصلی");toast(a,"پنل مدیر ساخته شد. اکنون از پنل مدیر برای ساخت کد دعوت استفاده کنید.");a.recreate();
        }).setNegativeButton("انصراف",null).show();
    }
    private static void activate(Activity a){
        LinearLayout box=new LinearLayout(a);box.setPadding(24,8,24,8);box.setOrientation(1);
        EditText name=new EditText(a);name.setSingleLine(true);name.setHint("نام و نام خانوادگی");box.addView(name);
        EditText code=new EditText(a);code.setHint("کد دعوت صادرشده توسط مدیر");code.setMinLines(2);box.addView(code);
        AlertDialog dialog = new AlertDialog.Builder(a)
          .setTitle("درخواست فعال‌سازی")
          .setMessage("ابتدا درخواست پیامکی را برای مدیر ارسال کنید. پس از بررسی، کد دعوت آفلاین را از مدیر دریافت کرده و در کادر وارد کنید.")
          .setView(box)
          .setPositiveButton("ارسال درخواست پیامکی",(d,w)->sendApprovalSms(a,name.getText().toString().trim()))
          .setNeutralButton("تأیید کد مدیر",(d,w)->{
            String n=name.getText().toString().trim(), token=code.getText().toString().trim();
            if(n.isEmpty()||!verifyInvite(token)){toast(a,"نام یا کد دعوت نامعتبر است یا اعتبار آن پایان یافته است.");return;}
            String nonce=token.split("\\.")[1];String used=p(a).getString("used_invites","");
            if(("|"+used+"|").contains("|"+nonce+"|")){toast(a,"این کد قبلاً روی این گوشی استفاده شده است.");return;}
            p(a).edit().putString("used_invites",used+"|"+nonce).putBoolean("activated",true).putBoolean("manager",false).putString("user_name",n).apply();
            addUser(a,n,"کاربر");toast(a,"این گوشی فعال شد.");a.recreate();
          }).setNegativeButton("انصراف",null).create();
        dialog.show();
    }

    /** Opens the user's SMS app with a prefilled approval request; the user must tap Send. */
    private static void sendApprovalSms(Activity a, String userName) {
        if (userName == null || userName.trim().isEmpty()) {
            toast(a, "ابتدا نام خود را وارد کنید.");
            return;
        }
        byte[] random = new byte[4];
        new SecureRandom().nextBytes(random);
        StringBuilder requestId = new StringBuilder();
        for (byte b : random) requestId.append(String.format(java.util.Locale.US, "%02X", b));
        String device = Build.MANUFACTURER + " " + Build.MODEL;
        String body = "درخواست فعال‌سازی اپلیکیشن املاک من"
            + "\\nنام: " + userName
            + "\\nدستگاه: " + device
            + "\\nکد درخواست: " + requestId
            + "\\nلطفاً پس از بررسی، کد دعوت فعال‌سازی آفلاین را برای من ارسال کنید.";
        p(a).edit().putString("pending_request_id", requestId.toString())
            .putString("pending_request_name", userName).apply();
        Intent sms = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:09215464521"));
        sms.putExtra("sms_body", body);
        try {
            a.startActivity(sms);
        } catch (Exception e) {
            toast(a, "برنامه پیامک روی این گوشی در دسترس نیست.");
        }
    }
    private static String hash(String s){try{byte[] b=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));StringBuilder x=new StringBuilder();for(byte v:b)x.append(String.format(java.util.Locale.US,"%02x",v));return x.toString();}catch(Exception e){return "";}}
    private static String sign(String s){try{Mac m=Mac.getInstance("HmacSHA256");m.init(new SecretKeySpec(SIGNING_KEY.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));byte[] b=m.doFinal(s.getBytes(StandardCharsets.UTF_8));StringBuilder x=new StringBuilder();for(int i=0;i<12;i++)x.append(String.format(java.util.Locale.US,"%02x",b[i]));return x.toString();}catch(Exception e){return "";}}
    private static boolean verifyInvite(String token){try{String[] a=token.split("\\.");if(a.length!=3)return false;long expiry=Long.parseLong(a[0]);if(System.currentTimeMillis()>expiry||expiry-System.currentTimeMillis()>8L*24*60*60*1000)return false;return MessageDigest.isEqual(sign(a[0]+"."+a[1]).getBytes(StandardCharsets.UTF_8),a[2].getBytes(StandardCharsets.UTF_8));}catch(Exception e){return false;}}
    private static void addUser(Context c,String name,String role){try{JSONArray a=new JSONArray(p(c).getString("users","[]"));JSONObject o=new JSONObject();o.put("name",name);o.put("role",role);o.put("device",Build.MANUFACTURER+" "+Build.MODEL);o.put("created",System.currentTimeMillis());o.put("status","فعال");a.put(o);p(c).edit().putString("users",a.toString()).apply();}catch(Exception ignored){}}
    private static void toast(Context c,String s){Toast.makeText(c,s,Toast.LENGTH_LONG).show();}

    public static void showAdmin(Activity a){if(!isManager(a)){toast(a,"فقط مدیر اصلی این دستگاه دسترسی دارد.");return;}
        EditText pin=new EditText(a);pin.setSingleLine(true);pin.setInputType(2);pin.setHint("رمز مدیر");
        new AlertDialog.Builder(a).setTitle("ورود امن به پنل مدیر").setView(pin).setPositiveButton("ورود",(d,w)->{if(MessageDigest.isEqual(hash(pin.getText().toString()).getBytes(StandardCharsets.UTF_8),p(a).getString("pin_hash","").getBytes(StandardCharsets.UTF_8)))dashboard(a);else toast(a,"رمز مدیر اشتباه است.");}).setNegativeButton("انصراف",null).show();
    }
    private static void dashboard(Activity a){
        JSONArray users;try{users=new JSONArray(p(a).getString("users","[]"));}catch(Exception e){users=new JSONArray();}
        StringBuilder s=new StringBuilder("کاربران ثبت‌شده روی همین گوشی: ").append(users.length()).append("\n\n");
        for(int i=0;i<users.length();i++){JSONObject u=users.optJSONObject(i);if(u!=null)s.append("• ").append(u.optString("name")).append(" | ").append(u.optString("role")).append(" | ").append(u.optString("device")).append("\n");}
        s.append("\nتوجه: به‌دلیل آفلاین بودن، کاربران سایر گوشی‌ها در این فهرست دیده نمی‌شوند.");
        new AlertDialog.Builder(a).setTitle("پنل مدیریت").setMessage(s.toString())
          .setPositiveButton("صدور کد دعوت",(d,w)->issueInvite(a))
          .setNeutralButton("تنظیمات",(d,w)->settings(a))
          .setNegativeButton("بستن",null).show();
    }
    private static void issueInvite(Activity a){
        try{byte[] r=new byte[6];new SecureRandom().nextBytes(r);StringBuilder n=new StringBuilder();for(byte b:r)n.append(String.format(java.util.Locale.US,"%02x",b));long exp=System.currentTimeMillis()+7L*24*60*60*1000;String body=exp+"."+n;String token=body+"."+sign(body);
            TextView t=new TextView(a);t.setText("کد دعوت (اعتبار ۷ روز):\n\n"+token+"\n\nاین کد را به کاربر موردنظر بدهید. هر دستگاه پس از استفاده، همان کد را روی خودش دوباره نمی‌پذیرد.");t.setTextIsSelectable(true);t.setPadding(36,24,36,24);
            new AlertDialog.Builder(a).setTitle("کد دعوت آفلاین").setView(t).setPositiveButton("کپی کد",(d,w)->{ClipboardManager cm=(ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("Amlak invite",token));toast(a,"کد کپی شد؛ آن را امن برای کاربر ارسال کنید.");}).setNegativeButton("بستن",null).show();
        }catch(Exception e){toast(a,"ساخت کد ناموفق بود.");}
    }
    private static void settings(Activity a){String[] choices={"تم سرمه‌ای و طلایی","تم روشن و طلایی","تغییر رمز مدیر","پشتیبان‌گیری و بازیابی"};new AlertDialog.Builder(a).setTitle("تنظیمات حرفه‌ای").setItems(choices,(d,w)->{if(w==0||w==1){a.getSharedPreferences("amlak_ui",0).edit().putBoolean("light",w==1).apply();a.recreate();}else if(w==2)changePin(a);else BackupManager.show(a);}).setNegativeButton("بازگشت",null).show();}
    private static void changePin(Activity a){EditText e=new EditText(a);e.setInputType(2);e.setHint("رمز جدید، حداقل ۶ رقم");new AlertDialog.Builder(a).setTitle("تغییر رمز مدیر").setView(e).setPositiveButton("ذخیره",(d,w)->{String x=e.getText().toString();if(x.length()<6)toast(a,"رمز باید حداقل ۶ رقم باشد.");else{p(a).edit().putString("pin_hash",hash(x)).apply();toast(a,"رمز مدیر تغییر کرد.");}}).setNegativeButton("انصراف",null).show();}
}
