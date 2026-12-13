package id.ridho.laporkita;

import android.app.*;
import android.app.job.*;
import android.content.*;
import org.json.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class CuacaJob extends JobService {
  static void aktif(Context c){
    c.getSystemService(JobScheduler.class).schedule(new JobInfo.Builder(1,new ComponentName(c,CuacaJob.class))
      .setPeriodic(15*60*1000L).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).build());
    Context a=c.getApplicationContext(); new Thread(()->Berita.pantau(a,true)).start(); new Thread(()->kirim(a)).start(); }
  static void mati(Context c){ c.getSystemService(JobScheduler.class).cancel(1); c.getSystemService(NotificationManager.class).cancel(1); }

  static synchronized boolean kirim(Context c){
    String[][] w={{"Jakarta Pusat","31.71.03"},{"Jakarta Utara","31.72.02"},{"Jakarta Barat","31.73.05"},{"Jakarta Selatan","31.74.01"},{"Jakarta Timur","31.75.03"}};
    NotificationManager n=c.getSystemService(NotificationManager.class);
    n.createNotificationChannel(new NotificationChannel("cuaca2","Cuaca Jakarta",NotificationManager.IMPORTANCE_HIGH));
    SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US); f.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
    String semua="";
    for(String[] x:w){ try{ HttpURLConnection h=(HttpURLConnection)new URL("https://api.bmkg.go.id/publik/prakiraan-cuaca?adm4="+x[1]+".1001").openConnection();
        h.setConnectTimeout(8000); h.setReadTimeout(8000);
        Scanner sc=new Scanner(h.getInputStream(),"UTF-8").useDelimiter("\\A");
        JSONArray hari=new JSONObject(sc.next()).getJSONArray("data").getJSONObject(0).getJSONArray("cuaca"); sc.close();
        String now=f.format(new Date()); cari: for(int d=0;d<hari.length();d++){ JSONArray j=hari.getJSONArray(d); for(int k=0;k<j.length();k++){ JSONObject o=j.getJSONObject(k);
          if(o.optString("local_datetime").compareTo(now)<0) continue;
          String isi=o.optString("weather_desc")+" "+o.optString("t")+"°C ("+o.optString("local_datetime").substring(11,16)+")";
          semua+=x[0]+": "+isi+"\n"; tampil(c,n,x[0],isi); Thread.sleep(4000); break cari; } }
      }catch(Exception e){} }
    if(semua.isEmpty()) return false;
    tampil(c,n,"Cuaca Jakarta • BMKG",semua.trim()); return true; }
  static void tampil(Context c,NotificationManager n,String judul,String isi){
    n.notify(1,new Notification.Builder(c,"cuaca2").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(judul).setContentText(isi)
      .setStyle(new Notification.BigTextStyle().bigText(isi)).setOnlyAlertOnce(true)
      .setContentIntent(PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),0x04000000)).build()); }

  public boolean onStartJob(JobParameters p){ new Thread(()->{ SharedPreferences db=getSharedPreferences("db",0);
    if(System.currentTimeMillis()-db.getLong("wt",0)>55*60*1000L && kirim(this)) db.edit().putLong("wt",System.currentTimeMillis()).apply();
    Berita.pantau(this,false); jobFinished(p,false); }).start(); return true; }
  public boolean onStopJob(JobParameters p){ return true; }
}
