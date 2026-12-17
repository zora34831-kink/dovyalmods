package com.dovyalmods.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int GREEN=Color.rgb(76,145,38), INK=Color.rgb(32,37,31), MUTED=Color.rgb(119,127,117);
    private static final String CATALOG_URL="https://raw.githubusercontent.com/zora34831-kink/dovyalmods/main/catalog.json";
    private final ArrayList<JSONObject> catalog=new ArrayList<>();
    private LinearLayout list, chips;
    private EditText search;
    private ScrollView contentScroll;
    private String category="Semua";
    private final String[] categories={"Semua","Alat","Fotografi","Produktivitas","Hiburan","Game"};

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.WHITE); getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        buildScreen(); loadCatalog();
    }
    private GradientDrawable shape(int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius);
        if(stroke!=0)d.setStroke(1,stroke); return d;
    }
    private TextView text(String value,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t;
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private void buildScreen(){
        LinearLayout shell=vertical();shell.setBackgroundColor(Color.WHITE);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(18),dp(10),dp(18),dp(10));
        TextView mark=text("D",20,Color.WHITE,true);mark.setGravity(Gravity.CENTER);mark.setBackground(shape(GREEN,dp(9),0));
        header.addView(mark,new LinearLayout.LayoutParams(dp(38),dp(38)));
        TextView brand=text(" DOVYAL",20,INK,true); TextView mods=text("MODS",20,GREEN,true);header.addView(brand);header.addView(mods);
        View spacer=new View(this);header.addView(spacer,new LinearLayout.LayoutParams(0,1,1));
        TextView download=text("Install",13,Color.WHITE,true);download.setGravity(Gravity.CENTER);download.setPadding(dp(16),0,dp(16),0);download.setBackground(shape(GREEN,dp(8),0));
        header.addView(download,new LinearLayout.LayoutParams(-2,dp(38)));
        download.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/zora34831-kink/dovyalmods/releases/latest/download/DOVYALMODS.apk")));}catch(Exception e){Toast.makeText(this,"Tautan pemasangan tidak dapat dibuka.",Toast.LENGTH_SHORT).show();}});
        shell.addView(header,new LinearLayout.LayoutParams(-1,-2));
        contentScroll=new ScrollView(this);contentScroll.setFillViewport(true);contentScroll.setBackgroundColor(Color.WHITE);
        LinearLayout root=vertical();root.setPadding(dp(18),dp(16),dp(18),dp(24));contentScroll.addView(root);
        TextView eyebrow=text("APLIKASI & GAME ANDROID",10,GREEN,true);eyebrow.setLetterSpacing(.12f);
        LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-2,-2);ep.topMargin=dp(22);root.addView(eyebrow,ep);
        TextView title=text("Temukan aplikasi\nyang kamu butuhkan.",31,INK,true);
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(8);root.addView(title,tp);
        TextView subtitle=text("Jelajahi koleksi aplikasi dan game Android.",14,MUTED,false);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(10);root.addView(subtitle,sp);
        search=new EditText(this);search.setSingleLine(true);search.setTextSize(14);search.setHint("Cari aplikasi atau game...");
        search.setPadding(dp(14),0,dp(14),0);search.setBackground(shape(Color.WHITE,dp(9),Color.rgb(223,230,217)));
        LinearLayout.LayoutParams qp=new LinearLayout.LayoutParams(-1,dp(50));qp.topMargin=dp(20);root.addView(search,qp);
        TextView catTitle=text("Kategori",22,INK,true);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(30);root.addView(catTitle,cp);
        HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);
        chips=new LinearLayout(this);chips.setOrientation(LinearLayout.HORIZONTAL);hsv.addView(chips);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,dp(48));hp.topMargin=dp(12);root.addView(hsv,hp);renderChips();
        LinearLayout heading=new LinearLayout(this);heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView apps=text("Aplikasi & game",22,INK,true);heading.addView(apps);
        TextView refresh=text("  Muat ulang",12,GREEN,true);refresh.setOnClickListener(v->loadCatalog());heading.addView(refresh);
        LinearLayout.LayoutParams hdp=new LinearLayout.LayoutParams(-1,-2);hdp.topMargin=dp(24);root.addView(heading,hdp);
        list=vertical();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(12);root.addView(list,lp);
        TextView foot=text("© DOVYALMODS",11,MUTED,false);foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2);fp.topMargin=dp(28);root.addView(foot,fp);
        shell.addView(contentScroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(shell);
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){renderList();}public void afterTextChanged(android.text.Editable e){}});
    }
    private void renderChips(){
        chips.removeAllViews();
        for(String c:categories){TextView b=text(c,12,c.equals(category)?Color.WHITE:MUTED,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(16),0,dp(16),0);b.setBackground(shape(c.equals(category)?GREEN:Color.WHITE,dp(8),c.equals(category)?GREEN:Color.rgb(232,236,229)));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,dp(36));p.rightMargin=dp(8);chips.addView(b,p);b.setOnClickListener(v->{category=c;renderChips();renderList();});}
    }
    private void loadCatalog(){
        new Thread(()->{ArrayList<JSONObject> fresh=new ArrayList<>();String error=null;
            try{HttpURLConnection c=(HttpURLConnection)new URL(CATALOG_URL).openConnection();c.setConnectTimeout(10000);c.setReadTimeout(10000);c.setRequestMethod("GET");
                java.io.InputStream in=c.getInputStream();java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);c.disconnect();
                JSONObject data=new JSONObject(out.toString("UTF-8"));JSONArray arr=data.optJSONArray("apps");if(arr!=null)for(int i=0;i<arr.length();i++){JSONObject o=arr.optJSONObject(i);if(o!=null&&o.optString("name").length()>0)fresh.add(o);}
            }catch(Exception e){error=e.getMessage();}
            final String message=error;runOnUiThread(()->{catalog.clear();catalog.addAll(fresh);renderList();if(message!=null)Toast.makeText(this,"Katalog belum dapat dimuat. Periksa koneksi.",Toast.LENGTH_LONG).show();});
        }).start();
    }
    private void renderList(){
        if(list==null)return;list.removeAllViews();String q=search==null?"":search.getText().toString().toLowerCase(Locale.ROOT);int shown=0;
        for(JSONObject o:catalog){String name=o.optString("name"),cat=o.optString("category","Lainnya");
            String hay=(name+" "+cat+" "+o.optString("description")+" "+o.optString("developer")).toLowerCase(Locale.ROOT);
            if((!category.equals("Semua")&&!cat.equalsIgnoreCase(category))||!hay.contains(q))continue;
            LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(12),dp(12),dp(12),dp(12));card.setBackground(shape(Color.WHITE,dp(10),Color.rgb(232,236,229)));
            LinearLayout.LayoutParams cardp=new LinearLayout.LayoutParams(-1,-2);cardp.bottomMargin=dp(9);list.addView(card,cardp);
            TextView icon=text(name.isEmpty()?"D":name.substring(0,1).toUpperCase(Locale.ROOT),22,GREEN,true);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(Color.rgb(245,248,242),dp(12),0));card.addView(icon,new LinearLayout.LayoutParams(dp(54),dp(54)));
            LinearLayout meta=vertical();LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(0,-2,1);mp.leftMargin=dp(12);card.addView(meta,mp);
            meta.addView(text(name,14,INK,true));meta.addView(text(cat+" · "+o.optString("version","Versi belum dicantumkan"),12,MUTED,false));
            card.setOnClickListener(v->showDetail(o));shown++;
        }
        if(shown==0){TextView empty=text(catalog.isEmpty()?"Belum ada aplikasi yang tersedia.":"Tidak ada aplikasi yang cocok.",13,MUTED,false);empty.setGravity(Gravity.CENTER);empty.setPadding(dp(12),dp(28),dp(12),dp(28));list.addView(empty);}
    }
    private void showDetail(JSONObject o){
        LinearLayout box=vertical();box.setPadding(dp(8),dp(4),dp(8),dp(4));
        box.addView(text(o.optString("name"),21,INK,true));
        box.addView(text(o.optString("category")+" · Versi "+o.optString("version","-"),13,MUTED,false));
        if(o.has("developer"))box.addView(text("Pengembang: "+o.optString("developer"),13,MUTED,false));
        if(o.has("size"))box.addView(text("Ukuran: "+o.optString("size"),13,MUTED,false));
        TextView desc=text(o.optString("description","Belum ada deskripsi."),14,INK,false);desc.setPadding(0,dp(12),0,dp(12));box.addView(desc);
        JSONArray history=o.optJSONArray("versionHistory");if(history!=null&&history.length()>0){TextView h=text("Riwayat versi",16,INK,true);h.setPadding(0,dp(10),0,dp(6));box.addView(h);for(int i=0;i<history.length();i++){JSONObject v=history.optJSONObject(i);if(v!=null){box.addView(text("Versi "+v.optString("version")+" · "+v.optString("date"),13,GREEN,true));box.addView(text(v.optString("notes"),13,MUTED,false));}}}
        AlertDialog dialog=new AlertDialog.Builder(this).setView(box).setNegativeButton("Tutup",null).setPositiveButton(o.optString("downloadUrl").isEmpty()?"Oke":"Download APK",(d,w)->{
            String url=o.optString("downloadUrl");if(!url.isEmpty())try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){Toast.makeText(this,"Tautan unduhan tidak dapat dibuka.",Toast.LENGTH_SHORT).show();}
        }).create();dialog.show();
    }
}
