package id.ridho.laporkita;

import android.app.*;
import android.content.*;
import android.location.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
  LinearLayout box; SharedPreferences db; Uri media; String mime="image/*", lokasi="";
  TextView tLok, tMedia; Handler h=new Handler(); int sesi=0;
  // nama | kata kunci | telepon | whatsapp | email | portal
  static final String[] AWAL={
   "Pemprov DKJ (JAKI/CRM)|sampah,jalan,lubang,trotoar,got,selokan,banjir,pohon,taman,lampu jalan,fasilitas,pelayanan,kelurahan,parkir|112|628111272206|dki@jakarta.go.id|https://jaki.jakarta.go.id|",
   "PLN|listrik,padam,mati lampu,tiang listrik,kabel listrik,gardu,meteran,setrum|123||pln123@pln.co.id|https://web.pln.co.id|https://chat123.pln.co.id",
   "PAM JAYA|air,pipa,pdam,keran,bocor,keruh|02129979999|6281212222423||https://www.pamjaya.co.id|",
   "Telkom / Operator Internet|internet,wifi,indihome,sinyal,jaringan,kabel optik,telepon|188|628116147147|cs@telkomsel.com|https://www.telkom.co.id|",
   "Kepolisian|maling,pencurian,begal,tawuran,kecelakaan,narkoba,penipuan,kekerasan|110|||https://www.polri.go.id|",
   "Pemadam Kebakaran|kebakaran,api,asap,ular,tawon,evakuasi,terjebak|113|||https://www.jakartafire.net|",
   "Ambulans AGD Dinkes DKI|pingsan,sakit,terluka,korban,ambulans,darurat|119|6281112119119|pk3d.dinkes@jakarta.go.id|https://pk3d.jakarta.go.id|"};
  static final String[] STATUS={"Draf","Dikirim","Diproses","Selesai"};
  // kode wilayah:nama kecamatan
  static final String WIL="31.71.01:Gambir,31.71.02:Sawah Besar,31.71.03:Kemayoran,31.71.04:Senen,31.71.05:Cempaka Putih,31.71.06:Menteng,31.71.07:Tanah Abang,31.71.08:Johar Baru,31.72.01:Penjaringan,31.72.02:Tanjung Priok,31.72.03:Koja,31.72.04:Cilincing,31.72.05:Pademangan,31.72.06:Kelapa Gading,31.73.01:Cengkareng,31.73.02:Grogol Petamburan,31.73.03:Taman Sari,31.73.04:Tambora,31.73.05:Kebon Jeruk,31.73.06:Kalideres,31.73.07:Palmerah,31.73.08:Kembangan,31.74.01:Tebet,31.74.02:Setiabudi,31.74.03:Mampang Prapatan,31.74.04:Pasar Minggu,31.74.05:Kebayoran Lama,31.74.06:Cilandak,31.74.07:Kebayoran Baru,31.74.08:Pancoran,31.74.09:Jagakarsa,31.74.10:Pesanggrahan,31.75.01:Matraman,31.75.02:Pulo Gadung,31.75.03:Jatinegara,31.75.04:Kramat Jati,31.75.05:Pasar Rebo,31.75.06:Cakung,31.75.07:Duren Sawit,31.75.08:Makasar,31.75.09:Ciracas,31.75.10:Cipayung";

  public void onCreate(Bundle b){ super.onCreate(b); db=getSharedPreferences("db",0); TextView sp=new TextView(this); sp.setText("📢\nLaporKita\n\nSuara warga Jakarta"); sp.setTextSize(30); sp.setTextColor(-1); sp.setGravity(17); sp.setBackground(gradasi(0)); int foto=getResources().getIdentifier("foto1","drawable",getPackageName());
    if(foto==0) setContentView(sp); else {
      sp.setGravity(81); sp.setPadding(0,0,0,180);
      sp.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x22000000,0x33000000,0xEE06264F}));
      ImageView latar=new ImageView(this); latar.setImageResource(foto); latar.setScaleType(ImageView.ScaleType.CENTER_CROP);
      FrameLayout f=new FrameLayout(this); f.addView(latar,new FrameLayout.LayoutParams(-1,-1)); f.addView(sp,new FrameLayout.LayoutParams(-1,-1)); setContentView(f); }
    getWindow().setStatusBarColor(0xFF083A73); h.postDelayed(()->home(),2500); CuacaJob.aktif(this); }
  public void onBackPressed(){ if(getTitle().equals("LaporKita")) finish(); else home(); }

  android.graphics.drawable.GradientDrawable bg(int warna){ android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable(); g.setColor(warna); g.setCornerRadius(32); return g; }
  android.graphics.drawable.Drawable tiga(int atas,int bawah,int sisi){
    android.graphics.drawable.GradientDrawable m=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{atas,bawah}); m.setCornerRadius(40);
    android.graphics.drawable.LayerDrawable l=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{bg(sisi),m}); l.setLayerInset(1,0,0,0,14); return l; }
  <T extends View> T taruh(T v){ v.setAlpha(0); v.setTranslationY(70); v.animate().alpha(1).translationY(0).setDuration(350); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,12,0,12); box.addView(v,p); return v; }
  void page(String judul){ sesi++; h.removeCallbacksAndMessages(null); setTitle(judul);
    getWindow().setStatusBarColor(0xFF083A73);
    box=new LinearLayout(this); box.setOrientation(1); box.setPadding(36,24,36,48);
    ScrollView s=new ScrollView(this); s.setBackgroundColor(0xFFEEF3FA); s.addView(box);
    LinearLayout akar=new LinearLayout(this), nav=new LinearLayout(this); akar.setOrientation(1); nav.setBackgroundColor(-1); nav.setElevation(24);
    if(!judul.equals("LaporKita")){ TextView kep=new TextView(this); kep.setText(judul); kep.setTextSize(21); kep.setTypeface(null,1); kep.setTextColor(-1); kep.setPadding(48,40,48,40); kep.setBackground(gradasi(0)); akar.addView(kep); }
    akar.addView(s,new LinearLayout.LayoutParams(-1,0,1));
    String[] m={"🏠\nBeranda","📝\nLapor","📋\nRiwayat","🚨\nDarurat","⛅\nCuaca"};
    for(int i=0;i<5;i++){ int n=i; TextView t=new TextView(this); t.setText(m[i]); t.setGravity(17); t.setPadding(0,20,0,20); boolean aktif=judul.startsWith(new String[]{"LaporKita","Buat","Riwayat","Direktori","Cuaca"}[i]); t.setTextSize(12); t.setTextColor(aktif?0xFF0B4F9C:0xFF8A94A6); t.setTypeface(null,aktif?1:0);
      t.setOnClickListener(v->{ if(n==0) home(); else if(n==1) lapor(); else if(n==2) riwayat(false); else if(n==3) direktori(); else cuaca(); });
      nav.addView(t,new LinearLayout.LayoutParams(0,-2,1)); }
    akar.addView(nav); setContentView(akar); }
  TextView text(String s){ TextView t=new TextView(this); t.setText(s.trim()); t.setTextSize(16); t.setTextColor(0xFF1B2A41); t.setPadding(36,28,36,28); t.setBackground(tiga(-1,0xFFF6F9FF,0xFFC5D2E8)); t.setElevation(6); return taruh(t); }
  Button gaya(String s,View.OnClickListener l){ Button x=new Button(this); x.setText(s); x.setAllCaps(false); x.setTextSize(16); x.setTextColor(-1); x.setBackground(tiga(0xFF3C97F5,0xFF1262C4,0xFF083A73)); x.setElevation(8);
    x.setOnTouchListener((v,e)->{ boolean tekan=e.getAction()==0||e.getAction()==2; v.animate().scaleX(tekan?0.95f:1).scaleY(tekan?0.95f:1).rotationX(tekan?12:0).setDuration(100); return false; }); x.setPadding(24,24,24,24); x.setStateListAnimator(null); x.setOnClickListener(l); return x; }
  android.graphics.drawable.GradientDrawable gradasi(int r){ android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xFF0A3D7A,0xFF1E7BE0}); g.setCornerRadius(r); return g; }
  Button btn(String s,View.OnClickListener l){ return taruh(gaya(s,l)); }
  EditText input(String hint){ EditText e=new EditText(this); e.setHint(hint); e.setBackground(bg(-1)); e.setPadding(36,32,36,32); return taruh(e); }
  Spinner pilih(String[] a){ Spinner s=new Spinner(this); s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,a)); box.addView(s); return s; }
  void toast(String s){ Toast.makeText(this,s,1).show(); }
  void buka(Intent i){ try{ startActivity(i); }catch(Exception e){ toast("Aplikasi tidak tersedia"); } }
  String[] agen(int i){ return db.getString("b"+i,AWAL[i]).split("\\|",-1); }
  String[] namaAgen(){ String[] n=new String[AWAL.length]; for(int i=0;i<n.length;i++) n[i]=agen(i)[0]; return n; }
  JSONArray data(){ try{ return new JSONArray(db.getString("lap","[]")); }catch(Exception e){ return new JSONArray(); } }
  void simpan(JSONArray a){ db.edit().putString("lap",a.toString()).apply(); }

  String awal="";
  void home(){ page("LaporKita"); JSONArray d=data(); int[] c=new int[4];
    for(int i=0;i<d.length();i++) c[d.optJSONObject(i).optInt("status")]++;
    TextView t=text("📢 LaporKita\n\nAda masalah di sekitarmu?\nLaporkan, kami bantu arahkan."); t.setTextSize(21); t.setTypeface(null,1); t.setTextColor(-1); t.setPadding(48,36,48,36); t.setBackground(gradasi(48)); t.setOnLongClickListener(v->{ login(); return true; });
    java.util.List<Integer> foto=new ArrayList<>();
    for(int i=1;i<=3;i++){ int id=getResources().getIdentifier("foto"+i,"drawable",getPackageName()); if(id!=0) foto.add(id); }
    if(foto.isEmpty()) foto.add(getResources().getIdentifier("kota","drawable",getPackageName()));
    ImageView im=new ImageView(this); im.setScaleType(ImageView.ScaleType.CENTER_CROP); im.setBackground(bg(0xFF0A3D7A)); im.setClipToOutline(true);
    box.addView(im,new LinearLayout.LayoutParams(-1,(getResources().getDisplayMetrics().widthPixels-72)*9/16));
    geser(im,foto,0,sesi);
    TextView jalan=text("🔴 Kabar Jakarta\nMemuat..."); jalan.setLines(3); jalan.setTextSize(14); jalan.setEllipsize(android.text.TextUtils.TruncateAt.END);
    jalan.setOnClickListener(v->berita("Kejadian Jakarta",Berita.JKT));
    int ses=sesi; new Thread(()->{ java.util.List<String[]> r=Berita.ambil(Berita.JKT,true);
      runOnUiThread(()->{ if(ses!=sesi) return; putar(jalan,r,0,ses); }); }).start();
    LinearLayout st=new LinearLayout(this); taruh(st);
    String[] isi={d.length()+"\nLaporan",c[2]+"\nDiproses",c[3]+"\nSelesai"};
    for(int i=0;i<3;i++){ TextView k1=new TextView(this); k1.setText(isi[i]); k1.setGravity(17); k1.setTextSize(15); k1.setTextColor(0xFF0B4F9C); k1.setPadding(0,28,0,36); k1.setBackground(tiga(-1,0xFFF6F9FF,0xFFC5D2E8));
      LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1); lp.setMargins(i==0?0:10,0,i==2?0:10,0); st.addView(k1,lp); }
    judul("Kategori Laporan");
    GridLayout g=new GridLayout(this); g.setColumnCount(3); taruh(g); ((LinearLayout.LayoutParams)g.getLayoutParams()).setMargins(-10,12,-10,12);
    String[][] k={{"🛣️\nJalan","Jalan rusak: "},{"🌊\nBanjir","Banjir: "},{"🗑️\nSampah","Sampah: "},{"⚡\nListrik","Listrik padam: "},{"🚰\nAir","Pipa air: "},{"📡\nInternet","Internet / kabel: "},{"🔥\nKebakaran","Kebakaran: "},{"🚓\nKeamanan","Pencurian: "},{"➕\nLainnya",""}};
    int lebar=(getResources().getDisplayMetrics().widthPixels-52)/3;
    for(String[] x:k){ Button b=gaya(x[0],v->{ awal=x[1]; lapor(); }); b.setTextColor(0xFF1B2A41); b.setTextSize(13); b.setBackground(tiga(-1,0xFFE9F1FF,0xFFB4C6E4));
      GridLayout.LayoutParams p=new GridLayout.LayoutParams(); p.width=lebar-20; p.height=240; p.setMargins(10,10,10,10); g.addView(b,p); }
    judul("Layanan");
    btn("🚨  Panggilan Darurat 112",v->buka(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:112")))).setBackground(tiga(0xFFF0524F,0xFFC62828,0xFF7F1010));
    denyut(box.getChildAt(box.getChildCount()-1),sesi,false);
    btn("🚨  Kejadian Jakarta (Live Monitor)",v->berita("Kejadian Jakarta",Berita.JKT));
    btn("🌋  Berita Bencana Nasional",v->berita("Bencana Nasional","bencana alam OR gempa OR banjir OR erupsi Indonesia"));
    btn("🚦  Lalu Lintas Jakarta",v->lalin());
    if(d.length()>0){ judul("Laporan Terakhir"); JSONObject o=d.optJSONObject(d.length()-1);
      text(o.optString("isi")+"\n"+o.optString("waktu")+"  •  "+STATUS[o.optInt("status")]).setOnClickListener(v->detail(d.length()-1,false)); } }
  void berita(String nama,String q){ page(nama); int ses=sesi; btn("🔄 Muat Ulang",v->berita(nama,q));
    if(q.equals(Berita.JKT)) btn("🔔 Tes Pop-up Sekarang",v->{ Context k=getApplicationContext(); toast("Mengambil berita terbaru..."); new Thread(()->Berita.pantau(k,true)).start(); });
    TextView info=text("Memuat... (sumber: Google News, 24 jam terakhir)");
    new Thread(()->{ java.util.List<String[]> r=Berita.ambil(q,q.equals(Berita.JKT));
      runOnUiThread(()->{ if(ses!=sesi) return; info.setText(r.isEmpty()?"Tidak ada berita atau gagal memuat.":"Sumber: Google News, 24 jam terakhir. Ketuk untuk membaca.");
        for(int i=0;i<Math.min(r.size(),15);i++){ String[] x=r.get(i); text(x[0]+"\n🕒 "+x[2]).setOnClickListener(v->buka(new Intent(Intent.ACTION_VIEW,Uri.parse(x[1])))); } }); }).start(); }
  void web(String label,String url){ btn(label,v->buka(new Intent(Intent.ACTION_VIEW,Uri.parse(url)))); }
  void lalin(){ page("Lalu Lintas Jakarta");
    web("🗺️ Peta Kemacetan Live (Google Maps)","https://www.google.com/maps/@-6.2,106.83,12z/data=!5m1!1e1");
    web("📸 TMC Polda Metro @tmcpoldametro","https://www.instagram.com/tmcpoldametro/");
    web("𝕏 TMC Polda Metro","https://x.com/TMCPoldaMetro");
    web("👮 Korlantas / NTMC Polri (resmi)","https://korlantas.polri.go.id");
    btn("📰 Berita Lalu Lintas Hari Ini",v->berita("Info Lalin","lalu lintas Jakarta TMC Polda Metro")); }
  void geser(ImageView im,java.util.List<Integer> f,int n,int s){ im.setImageResource(f.get(0)); im.setAlpha(0f); im.animate().alpha(1).setDuration(900); }
  void denyut(View v,int s,boolean besar){ if(s!=sesi) return; v.animate().scaleX(besar?1.03f:1).scaleY(besar?1.03f:1).setDuration(700); h.postDelayed(()->denyut(v,s,!besar),800); }
  void putar(TextView t,java.util.List<String[]> r,int n,int s){ if(s!=sesi) return;
    if(r.isEmpty()){ t.setText("🔴 Kabar Jakarta\nBelum bisa dimuat"); return; }
    t.setText("🔴 Kabar Jakarta • "+r.get(n)[2]+"\n"+r.get(n)[0]); t.setAlpha(0.2f); t.animate().alpha(1).setDuration(500);
    h.postDelayed(()->putar(t,r,(n+1)%Math.min(r.size(),5),s),5000); }
  void judul(String s){ TextView t=new TextView(this); t.setText(s); t.setTextSize(17); t.setTypeface(null,1); t.setTextColor(0xFF1B2A41); t.setPadding(8,24,0,0); taruh(t); }

  // Klasifikasi: skor kata kunci, nilai tertinggi menang
  int klasifikasi(String s){ s=" "+s.toLowerCase().replaceAll("[^a-z0-9]+"," ")+" "; int best=0,max=0; if(s.contains(" terbakar ")||s.contains(" kebakaran ")) return 5;
    for(int i=0;i<AWAL.length;i++){ int n=0; for(String k:agen(i)[1].split(",")) if(!k.trim().isEmpty()&&s.contains(" "+k.trim()+" ")) n+=k.trim().length();
      if(n>max){max=n;best=i;} } return best; }

  void lapor(){ page("Buat Laporan"); media=null; lokasi="";
    EditText isi=input("Jelaskan masalahnya, contoh: pipa air bocor"); isi.setMinLines(3); isi.setText(awal);
    text("Instansi tujuan (otomatis, bisa diganti):"); Spinner sp=pilih(namaAgen()); sp.setSelection(klasifikasi(awal)); awal="";
    btn("Deteksi Instansi",v->sp.setSelection(klasifikasi(isi.getText().toString())));
    tMedia=text("Bukti: belum ada");
    btn("Ambil Foto",v->kamera(false)); btn("Rekam Video",v->kamera(true));
    btn("Pilih dari Galeri",v->{ Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE);
      i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/*","video/*"}); startActivityForResult(i,2); });
    tLok=text("Lokasi: belum diambil"); btn("Ambil Lokasi GPS",v->gps());
    btn("Simpan Laporan",v->{ if(isi.getText().toString().trim().isEmpty()){toast("Isi laporan dulu");return;}
      try{ JSONArray a=data(); a.put(new JSONObject().put("isi",isi.getText().toString()).put("agen",sp.getSelectedItemPosition())
        .put("lok",lokasi).put("media",media==null?"":media.toString()).put("mime",mime).put("status",0)
        .put("waktu",new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date())));
        simpan(a); detail(a.length()-1,false); }catch(Exception e){toast(e.toString());} }); if(((LocationManager)getSystemService(LOCATION_SERVICE)).isLocationEnabled()) gps(); else tLok.setText("📍 Lokasi HP mati. Aktifkan, lalu tekan Ambil Lokasi GPS."); }

  void kamera(boolean video){ mime=video?"video/mp4":"image/jpeg";
    ContentValues c=new ContentValues(); c.put("_display_name","lapor_"+System.currentTimeMillis()); c.put("mime_type",mime);
    media=getContentResolver().insert(video?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI,c);
    Intent i=new Intent(video?MediaStore.ACTION_VIDEO_CAPTURE:MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT,media);
    i.addFlags(3); try{ startActivityForResult(i,1); }catch(Exception e){toast("Kamera tidak tersedia");} }

  protected void onActivityResult(int q,int r,Intent d){
    if(r!=RESULT_OK){ if(media!=null&&q==1){ getContentResolver().delete(media,null,null); media=null; tMedia.setText("Bukti: belum ada"); } return; }
    if(q==2){ media=d.getData(); getContentResolver().takePersistableUriPermission(media,1); mime=getContentResolver().getType(media); }
    tMedia.setText("Bukti: terlampir ("+mime+")");
    if(q==1&&mime.startsWith("image")) stempel(); }

  void stempel(){ try{
      android.graphics.BitmapFactory.Options op=new android.graphics.BitmapFactory.Options(); op.inSampleSize=2;
      InputStream in=getContentResolver().openInputStream(media); android.graphics.Bitmap b=android.graphics.BitmapFactory.decodeStream(in,null,op); in.close();
      in=getContentResolver().openInputStream(media); int o=new android.media.ExifInterface(in).getAttributeInt("Orientation",1); in.close();
      android.graphics.Matrix mx=new android.graphics.Matrix(); mx.postRotate(o==6?90:o==3?180:o==8?270:0);
      b=android.graphics.Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),mx,true).copy(android.graphics.Bitmap.Config.ARGB_8888,true);
      android.graphics.Canvas cv=new android.graphics.Canvas(b); android.graphics.Paint p=new android.graphics.Paint(1);
      float u=Math.min(b.getWidth(),b.getHeight())/30f; p.setColor(0x99000000); cv.drawRect(0,b.getHeight()-u*5,b.getWidth(),b.getHeight(),p);
      p.setColor(-1); p.setTextSize(u);
      SimpleDateFormat f=new SimpleDateFormat("dd-MM-yyyy HH:mm:ss",Locale.US); f.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
      cv.drawText("LaporKita • "+f.format(new Date())+" WIB",u,b.getHeight()-u*3,p);
      cv.drawText(lokasi.isEmpty()?"Lokasi belum tersedia":"Koordinat: "+lokasi.substring(lokasi.indexOf('=')+1),u,b.getHeight()-u*1.3f,p);
      OutputStream out=getContentResolver().openOutputStream(media,"wt"); b.compress(android.graphics.Bitmap.CompressFormat.JPEG,90,out); out.close();
      tMedia.setText("Bukti: foto bercap waktu ✔");
    }catch(Exception e){ toast("Gagal memberi cap waktu"); } }

  void gps(){ if(checkSelfPermission("android.permission.ACCESS_FINE_LOCATION")!=0){
      requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION","android.permission.ACCESS_COARSE_LOCATION"},3); return; }
    LocationManager m=(LocationManager)getSystemService(LOCATION_SERVICE);
    String p=m.isProviderEnabled("network")?"network":"gps";
    if(!m.isProviderEnabled(p)){toast("Aktifkan lokasi dulu");return;}
    tLok.setText("Mencari lokasi...");
    m.requestSingleUpdate(p,new LocationListener(){
      public void onLocationChanged(Location l){ lokasi="https://maps.google.com/?q="+l.getLatitude()+","+l.getLongitude(); tLok.setText("📍 Lokasi GPS terkunci ✔"); }
      public void onStatusChanged(String a,int b,Bundle c){} public void onProviderEnabled(String a){} public void onProviderDisabled(String a){}
    },null); }

  void detail(int n,boolean dev){ page("Detail Laporan"); JSONObject o=data().optJSONObject(n); String[] a=agen(o.optInt("agen"));
    String lok=o.optString("lok"), m=o.optString("media"), tipe=o.optString("mime");
    String pesan="Laporan LaporKita\nWaktu: "+o.optString("waktu")+"\nTujuan: "+a[0]+"\nIsi: "+o.optString("isi")+"\nLokasi: "+lok;
    text("🏛️ "+a[0]+"\n🕒 "+o.optString("waktu")+"\n📝 "+o.optString("isi")+"\n📌 Status: "+STATUS[o.optInt("status")]);
    if(!m.isEmpty()) btn("🖼️ Lihat Bukti",v->buka(new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(m),tipe).addFlags(1)));
    if(!lok.isEmpty()) btn("🗺️ Lihat di Maps",v->buka(new Intent(Intent.ACTION_VIEW,Uri.parse(lok))));
    judul("Kirim ke Instansi");
    kontak(a,pesan);
    if(a[3].isEmpty()){ String wa=agen(0)[3]; btn("🟢 WhatsApp Pemprov DKJ (diteruskan)",v->buka(new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/"+wa+"?text="+Uri.encode(pesan))))); }
    if(!a[4].isEmpty()) btn("✉️ Email + Bukti",v->{ Intent i=new Intent(Intent.ACTION_SEND).setType(m.isEmpty()?"message/rfc822":tipe);
      i.putExtra(Intent.EXTRA_EMAIL,new String[]{a[4]}).putExtra(Intent.EXTRA_SUBJECT,"Pengaduan Masyarakat").putExtra(Intent.EXTRA_TEXT,pesan);
      if(!m.isEmpty()){ i.putExtra(Intent.EXTRA_STREAM,Uri.parse(m)); i.setClipData(ClipData.newRawUri("",Uri.parse(m))); i.addFlags(1); }
      buka(Intent.createChooser(i,"Kirim lewat")); });
    btn("📤 Bagikan Foto/Video + Laporan",v->lempar("",pesan,m,tipe));
    if(o.optString("isi").toLowerCase().matches("(?s).*(internet|wifi|kabel|optik).*")) btn("📡 Provider Internet",v->provider(pesan));
    if(dev){ text("Ubah status:"); Spinner sp=pilih(STATUS); sp.setSelection(o.optInt("status")); btn("Simpan Status",v->set(n,sp.getSelectedItemPosition(),true));
      btn("🗑️ Hapus Laporan",v->new AlertDialog.Builder(this).setMessage("Hapus laporan ini permanen?").setNegativeButton("Batal",null)
        .setPositiveButton("Hapus",(d,w)->{ JSONArray ar=data(); ar.remove(n); simpan(ar); riwayat(true); }).show()); }
    else if(o.optInt("status")==0) btn("✅ Tandai Sudah Dikirim",v->set(n,1,false)); }
  void set(int n,int s,boolean dev){ try{ JSONArray a=data(); a.getJSONObject(n).put("status",s); simpan(a); detail(n,dev); }catch(Exception e){toast(e.toString());} }

  void lempar(String paket,String pesan,String m,String tipe){
    ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("laporan",pesan));
    Intent i=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,pesan);
    if(!m.isEmpty()&&!paket.equals("com.facebook.orca")){ Uri u=Uri.parse(m); i.setType(tipe).putExtra(Intent.EXTRA_STREAM,u); i.setClipData(ClipData.newRawUri("",u)); i.addFlags(1); }
    toast("Teks laporan disalin. Tempel kalau belum terisi.");
    if(!paket.isEmpty()) try{ startActivity(new Intent(i).setPackage(paket)); return; }catch(Exception e){}
    buka(Intent.createChooser(i,"Kirim laporan lewat")); }

  void kontak(String[] a,String pesan){
    String ig=a[0].startsWith("Pemadam")?"humasjakfire":a[0].startsWith("PAM")?"laporpam_jkt":a[0].startsWith("PLN")?"pln123_official":a[0].startsWith("Telkom /")||a[0].startsWith("IndiHome")?"indihomecare":a[0].startsWith("Pemprov")?"dkijakarta":a[0].startsWith("Kepolisian")?"poldametrojaya":a[0].startsWith("Ambulans")?"agddinkesdkijkt":"";
    if(!ig.isEmpty()) btn("📸 Instagram @"+ig,v->{ ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("laporan",pesan)); toast("Laporan disalin, tempel di DM"); buka(new Intent(Intent.ACTION_VIEW,Uri.parse("https://ig.me/m/"+ig))); });
    if(!a[6].isEmpty()) btn("💬 Situs / Live Chat (teks disalin)",v->{ ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("laporan",pesan)); buka(new Intent(Intent.ACTION_VIEW,Uri.parse(a[6]))); });
    if(!a[2].isEmpty()) btn("Telepon "+a[2],v->buka(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+a[2]))));
    if(!a[3].isEmpty()) btn("WhatsApp",v->buka(new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/"+a[3]+"?text="+Uri.encode(pesan)))));
    if(!a[5].isEmpty()) btn("Portal Resmi",v->buka(new Intent(Intent.ACTION_VIEW,Uri.parse(a[5])))); }

  void riwayat(boolean dev){ page(dev?"Dashboard":"Riwayat"); JSONArray a=data(); int[] c=new int[4];
    for(int i=0;i<a.length();i++) c[a.optJSONObject(i).optInt("status")]++;
    text("Total "+a.length()+" | Draf "+c[0]+" | Dikirim "+c[1]+" | Diproses "+c[2]+" | Selesai "+c[3]);
    for(int i=a.length()-1;i>=0;i--){ int n=i; JSONObject o=a.optJSONObject(i);
      btn(o.optString("waktu")+" ["+STATUS[o.optInt("status")]+"]\n"+o.optString("isi"),v->detail(n,dev)); } }

  static final String[] ISP={
    "IndiHome (Telkomsel)|R|188|628116147147|cs@telkomsel.com|https://www.telkomsel.com",
    "Biznet|R|1500933||home_care@biznetnetworks.com|https://www.biznetnetworks.com",
    "MyRepublic (MoraRepublic)|R|1500818|||https://myrepublic.co.id",
    "Oxygen.id (MoraRepublic)|R||||https://oxygen.id",
    "CBN|R|1500780|||https://www.cbn.id",
    "First Media|R||||https://www.firstmedia.com",
    "ICONNET (PLN Icon Plus)|R||||https://iconnet.id",
    "XL Satu|R||||https://www.xl.co.id",
    "Indosat HiFi|R||||https://ioh.co.id",
    "MNC Play|R||||https://www.mncplay.id",
    "Moratelindo|B||||https://www.moratelindo.co.id",
    "Telkom Infrastruktur|B|188|||https://www.telkom.co.id",
    "Lintasarta|B||||https://www.lintasarta.net",
    "Fiberstar|B||||https://www.fiberstar.net.id",
    "Link Net|B||||https://www.linknet.id",
    "iForte|B||||https://www.iforte.co.id"};
  static final String APJ="3D Tech;Akses Prima Indonesia;Alfa Nusantara Teknik;Almajara Indotama;Amron Citinet (Citinet);Anugerah Media Data Nusantara;Anugerah Terang Persada;Anugrah Karunia Perkasa Abadi (AKPA);Aplikanusa Lintasarta;Artha Lintas Data Mandiri;Asianet Media Teknologi;Atlas Fiber Indonesia;Bali Towerindo Sentra;Batam Bintan Telekomunikasi;Belacom Teknologi Indonesia;Bina Informatika Solusi;BIT Teknologi Nusantara;Blao Prima Perkasa;Blip Integrator Provider;Bytech Integra Solusi;Caesar Engineering And Works;Cahaya Anugerah Infrastruktur;Cahaya Data Nusantara;Cahaya Mitratama Technology;Capoeng Digital Nusantara;Cemerlang Multimedia;Cendikia Global Solusi;Centralindo Panca Sakti;Centrin Online Prima;Citra Agung Mestika;Citra Jelajah Informatika;Core Optik Nusantara;Cyberindo Aditama (CBN);Cyberplus Media Pratama;Data Arta Sedaya;Datakom Padma Jaya;Delta Art Star;Dwi Tunggal Putra (DTP);Eka Mas Republik;Elemen Jaringan Nusantara;Equatra Indonesia;Era Bangun Telecomindo;Fastel Sarana Indonesia;Fiber Akses Indonesia;Fiber Buana Indonesia;Fiber Media Indonesia;Fiber Networks Indonesia;Fiber Telekomunikasi Indonesia;Fibergrid Internusa Solusi Sejahtera;Forit Asta Solusindo;Garuda Lintas Cakrawala;Gemati Mitratama;Giandra Saka Media;Giga Patra Multimedia;Global Erasiber Teknologi;Globallink Semesta Nusantara;Graha Anugerah Sejahtera;Handayani Fiber Media;Hasian Prima Telindo;Iforte Solusi Infotek;Indo Internet;Indonusa System Integrator;Infotama Lintas Global;Infra Lintas Nusantara;Infratelindo Nusantara Investama;Intertel Media Prima;Inti Bangun Sejahtera;Jala Lintas Media;Jangkau Lintas Nusantara;Jaringan Citra Mandiri;Jaringan Komunikasi Data;Jaringan Komunikasi Lintas Data;Kawasan Lintas Biru Digital;Lambda Sinergi Telekomunikasi;Laxo Global Akses;Link Net;Lintas Data Prima;Lintas Jaringan Nusantara;Lintas Network Solusi;Litup Network Indonesia;Mandiri Daya Utama Nusantara;Manna Abadi Sejahtera;Media Firoptix Indonesia;Media Greentech Energy;Media Sarana Akses;Media Sembilan Sembilan Indonesia;Medianusa Permana;Mega Akses Persada (FiberStar);Menaksopal Link Nusantara;Mentari Pratama Konstruksi;Merdeka Telekomunikasi Center;Mitra Akses Globalindo;Mitra Visioner Pratama;MNC Kabel Mediacom (MNC Play);NAP Info Lintas Nusa (Matrix);Naraya Telematika;Neora Infrastructure Indonesia;Netciti Persada;Netco Trans Nusa;Nusantara Akses Telekomunikasi;Optical Lintas Teknologi;Opticom Global Cemerlang;Palapa Global Nusantara;Panca Duta Utama;Panglima Kamayo Media;Parsaoran Global Datatrans (X-Node);PC24 Telekomunikasi Indonesia;Planet Harapan Penuh Energy;Power Telecom;Pragata Makmur Persada;Prima Telekom Indonesia;Primacom Interbuana;Quantum Tera Network;Rona Persada Angkasa;Sandya Sistem Indonesia;Sarana Integrasi Prima;Satio Bintang Andalas;Satria Digital Media;Satu Interkoneksi Persada;Sentra Indo Telemedia;Sewiwi Indonesia;Siber Tech Indonesia;Skyline Semesta;Sokka Tama Fiber;Solnet Indonesia;Solusindo Bintang Pratama;Sumber Batu Kencana Permai;Sumber Cemerlang Kencana Permai;Sunvone Communication Network;Super Media Indonesia;Swin;Technology Data Indonesia (FiberOne);Telindo Flash Mediatama;Terra Sigma Solusi;Terus Raih Prestasi;Timor Lintas Nusantara;Tower Bersama;Trans Hybrid Communication;Trans Indonesia Superkoridor;Trias Infra Sarana;Trisari Data Indonusa;Tunas Media Data;Unicom Muda Utama;Usaha Adi Sanggoro;Vaquest Network;Victory Network Indonesia;Visioner Maju Bersama;Wahana Internet Nusantara;Widara Media Informasi;Wisuandha Network Globalindo;Xenobia Nusa Sampatti;Inti Data Telematika";
  void apjatel(){ page("Provider: Data APJATEL"); text("Peserta Munaslub APJATEL 2026 (152 perusahaan, seluruh Indonesia). Sumber: munaslub2026.apjatel.id/daftar-peserta");
    EditText q=input("Cari nama perusahaan"); Button b=btn("Cari",null); TextView hasil=text("");
    View.OnClickListener l=v->{ String k=q.getText().toString().trim().toLowerCase(); StringBuilder r=new StringBuilder(); int no=0;
      for(String x:APJ.split(";")) if(x.toLowerCase().contains(k)) r.append(++no).append(". PT ").append(x).append("\n");
      hasil.setText(no==0?"Tidak ada di daftar ini":r.toString().trim()); };
    b.setOnClickListener(l); l.onClick(b); }
  void provider(String pesan){ page("Provider Internet"); String isi=pesan.isEmpty()?"Halo, saya ingin melaporkan kabel/gangguan jaringan.":pesan;
    text("⚠️ Kabel terbakar atau berasap? Jauhi, jangan disentuh, telepon 112.").setOnClickListener(v->buka(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:112"))));
    btn("❓ Tidak tahu pemilik kabel? Lapor Pemprov",v->{ String[] a=agen(0); page("Kabel Tanpa Identitas"); text(isi); kontak(a,isi); });
    btn("📋 Data APJATEL (152 perusahaan)",v->apjatel());
    String grup="";
    for(String x:ISP){ String[] p=x.split("\\|",-1);
      if(!p[1].equals(grup)){ grup=p[1]; judul(grup.equals("R")?"🏠 Internet Rumah (FTTH)":"🏢 Backbone & Gedung"); }
      btn("📡  "+p[0]+(p[0].matches("(CBN|MyRepublic|MNC Play|Lintasarta|Fiberstar|Link Net|iForte).*")?"  ✔ APJATEL":"")+"   ›",v->kontakISP(p,isi)); } }
  void kontakISP(String[] p,String isi){ page("Provider: "+p[0]); text(isi);
    kontak(new String[]{p[0],"",p[2],p[3],p[4],"",p[5]},isi);
    if(!p[4].isEmpty()) btn("✉️ Email "+p[4],v->buka(new Intent(Intent.ACTION_SENDTO,Uri.parse("mailto:"+p[4]+"?subject=Gangguan&body="+Uri.encode(isi))))); }

  void direktori(){ page("Direktori Darurat"); btn("🚨 Telepon 112",v->buka(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:112")))); for(int i=0;i<AWAL.length;i++){ String[] a=agen(i); text(a[0]+(a[4].isEmpty()?"":"\n"+a[4])); kontak(a,"Halo, saya ingin melapor."); } }

  void login(){ page("Developer"); EditText p=input("PIN"); p.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
    btn("Masuk",v->{ if(p.getText().toString().equals("1234")) panel(); else toast("PIN salah"); }); }
  void panel(){ page("Panel Developer"); btn("Dashboard Laporan",v->riwayat(true));
    text("Konfigurasi instansi:"); for(int i=0;i<AWAL.length;i++){ int n=i; btn(agen(i)[0],v->edit(n)); } }
  void edit(int n){ page("Edit Instansi"); String[] a=agen(n), l={"Nama","Kata kunci","Telepon","WhatsApp (62...)","Email","Portal","Live chat (URL)"}; EditText[] e=new EditText[7];
    for(int i=0;i<7;i++){ text(l[i]); e[i]=input(l[i]); e[i].setText(a[i]); }
    btn("Simpan",v->{ StringBuilder s=new StringBuilder(); for(int i=0;i<7;i++) s.append(i>0?"|":"").append(e[i].getText().toString().replace("|",""));
      db.edit().putString("b"+n,s.toString()).apply(); panel(); }); }

  void cuaca(){ page("Cuaca BMKG"); EditText q=input("Nama kecamatan, contoh: Tebet"); Button cari=btn("Cari",null);
    TextView jalan=text("Memuat..."); jalan.setTextSize(22); TextView semua=text(""); text("Sumber data: BMKG");
    String[] w=WIL.split(",");
    text("🔔 Notifikasi 5 wilayah Jakarta aktif otomatis.");
    muat(w,0,jalan,semua,sesi); }

  void muat(String[] w,int i,TextView jalan,TextView semua,int s){ String[] x=w[i].split(":"); jalan.setText("Memuat "+x[1]+"...");
    new Thread(()->{ List<String> r=new ArrayList<>();
      try{ HttpURLConnection c=(HttpURLConnection)new URL("https://api.bmkg.go.id/publik/prakiraan-cuaca?adm4="+x[0]+".1001").openConnection();
        c.setConnectTimeout(10000); c.setReadTimeout(10000);
        Scanner sc=new Scanner(c.getInputStream(),"UTF-8").useDelimiter("\\A");
        JSONArray hari=new JSONObject(sc.next()).getJSONArray("data").getJSONObject(0).getJSONArray("cuaca"); sc.close();
        for(int d=0;d<hari.length();d++){ JSONArray j=hari.getJSONArray(d); for(int k=0;k<j.length();k++){ JSONObject o=j.getJSONObject(k);
          r.add(o.optString("local_datetime")+"\n"+o.optString("weather_desc")+", "+o.optString("t")+"°C, lembap "+o.optString("hu")+"%"); } }
      }catch(Exception e){ r.clear(); }
      runOnUiThread(()->{ if(s!=sesi) return;
        if(r.isEmpty()){ jalan.setText("Gagal memuat "+x[1]+". Cek internet."); return; }
        semua.setText(String.join("\n\n",r)); gulir(w,i,r,0,jalan,semua,s); }); }).start(); }

  void gulir(String[] w,int i,List<String> r,int n,TextView jalan,TextView semua,int s){ if(s!=sesi) return;
    if(n>=Math.min(r.size(),8)){ muat(w,(i+1)%w.length,jalan,semua,s); return; }
    jalan.setText(w[i].split(":")[1]+"\n"+r.get(n));
    h.postDelayed(()->gulir(w,i,r,n+1,jalan,semua,s),3000); }
}
