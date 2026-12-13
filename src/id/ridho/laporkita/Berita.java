package id.ridho.laporkita;

import android.app.*;
import android.content.*;
import android.net.Uri;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.*;

public class Berita {
  static final String JKT="kebakaran OR banjir OR kecelakaan OR tawuran OR demo Jakarta";
  // hasil: judul, link, waktu (terbaru dulu)
  static List<String[]> ambil(String q,boolean khususJakarta){
    List<String[]> r=new ArrayList<>(); List<Object[]> t=new ArrayList<>();
    try{ HttpURLConnection h=(HttpURLConnection)new URL("https://news.google.com/rss/search?hl=id&gl=ID&ceid=ID:id&q="+URLEncoder.encode("("+q+") when:1d","UTF-8")).openConnection();
      h.setConnectTimeout(10000); h.setReadTimeout(10000);
      Scanner sc=new Scanner(h.getInputStream(),"UTF-8").useDelimiter("\\A"); String xml=sc.next(); sc.close();
      Matcher m=Pattern.compile("(?s)<item><title>(.*?)</title><link>(.*?)</link>.*?<pubDate>(.*?)</pubDate>").matcher(xml);
      SimpleDateFormat in=new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z",Locale.US), out=new SimpleDateFormat("dd MMM HH:mm",new Locale("id"));
      out.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
      while(m.find()){ String judul=android.text.Html.fromHtml(m.group(1),0).toString();
        if(khususJakarta && !judul.toLowerCase().matches(".*(jakarta|jaksel|jakbar|jaktim|jakut|jakpus).*")) continue;
        Date d=in.parse(m.group(3)); t.add(new Object[]{d.getTime(),new String[]{judul,m.group(2),out.format(d)+" WIB"}}); }
    }catch(Exception e){}
    Collections.sort(t,(a,b)->Long.compare((Long)b[0],(Long)a[0]));
    for(Object[] o:t) r.add((String[])o[1]);
    return r; }

  static synchronized void pantau(Context c,boolean paksa){
    List<String[]> r=ambil(JKT,true); if(r.isEmpty()) return;
    String[] x=r.get(0); SharedPreferences db=c.getSharedPreferences("db",0);
    if(!paksa && x[1].equals(db.getString("berita",""))) return;
    db.edit().putString("berita",x[1]).apply();
    NotificationManager n=c.getSystemService(NotificationManager.class);
    n.createNotificationChannel(new NotificationChannel("kejadian2","Kejadian Jakarta",NotificationManager.IMPORTANCE_HIGH));
    n.cancel(2); n.notify(2,new Notification.Builder(c,"kejadian2").setSmallIcon(android.R.drawable.ic_dialog_alert)
      .setContentTitle("🚨 Kejadian Jakarta • "+x[2]).setContentText(x[0]).setStyle(new Notification.BigTextStyle().bigText(x[0])).setAutoCancel(true)
      .setContentIntent(PendingIntent.getActivity(c,2,new Intent(Intent.ACTION_VIEW,Uri.parse(x[1])),0x04000000|0x08000000)).build()); }
}
