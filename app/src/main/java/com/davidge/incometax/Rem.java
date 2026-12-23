package com.davidge.incometax;
import android.app.*;
import android.content.*;
import java.util.Calendar;
import org.json.*;

public class Rem extends BroadcastReceiver {
  static JSONArray list(Context c) {
    try { return new JSONArray(c.getSharedPreferences("r", 0).getString("l", "[]")); } catch (Exception e) { return new JSONArray(); }
  }
  static PendingIntent pi(Context c, JSONObject r) {
    Intent i = new Intent(c, Rem.class).setData(android.net.Uri.parse("rem:" + r.optLong("id"))).putExtra("j", r.toString());
    return PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
  }
  static void save(Context c, String json) {
    AlarmManager am = c.getSystemService(AlarmManager.class);
    JSONArray old = list(c);
    for (int i = 0; i < old.length(); i++) am.cancel(pi(c, old.optJSONObject(i)));
    c.getSharedPreferences("r", 0).edit().putString("l", json).apply();
    schedule(c);
  }
  static void schedule(Context c) {
    JSONArray a = list(c);
    for (int i = 0; i < a.length(); i++) set(c, a.optJSONObject(i));
  }
  // rep: 0 una vez, 1 diario, 2 semanal, 3 mensual, 4 anual
  static void set(Context c, JSONObject r) {
    long now = System.currentTimeMillis() + 1000, base = r.optLong("when"), t = base;
    int rep = r.optInt("rep");
    int[] f = {0, Calendar.DATE, Calendar.WEEK_OF_YEAR, Calendar.MONTH, Calendar.YEAR};
    for (int n = 1; rep > 0 && t <= now; n++) { Calendar k = Calendar.getInstance(); k.setTimeInMillis(base); k.add(f[rep], n); t = k.getTimeInMillis(); }
    if (t > now) c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi(c, r));
  }
  @Override public void onReceive(Context c, Intent i) {
    try {
      JSONObject r = new JSONObject(i.getStringExtra("j"));
      NotificationManager nm = c.getSystemService(NotificationManager.class);
      nm.createNotificationChannel(new NotificationChannel("r", "Recordatorios", NotificationManager.IMPORTANCE_HIGH));
      PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
      nm.notify((int) r.optLong("id"), new Notification.Builder(c, "r").setSmallIcon(R.drawable.icon)
        .setContentTitle("IncomeTax Pro").setContentText(r.optString("title")).setContentIntent(open).setAutoCancel(true).build());
      set(c, r);
    } catch (Exception ignored) {}
  }
}
