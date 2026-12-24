package app.meuplanner;

import android.app.*;
import android.content.*;
import android.os.Build;
import org.json.*;

/** Agenda os avisos no sistema. A lista fica guardada pra refazer tudo quando o celular reinicia. */
class Avisos {
  static final int MAX = 150, TIMER = 9000;

  static SharedPreferences sp(Context c) { return c.getSharedPreferences("avisos", Context.MODE_PRIVATE); }

  static PendingIntent pi(Context c, int id, String title, String text) {
    Intent i = new Intent(c, Alarme.class).putExtra("id", id).putExtra("title", title).putExtra("text", text);
    return PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
  }

  static void put(Context c, int id, long at, String title, String text) {
    AlarmManager m = c.getSystemService(AlarmManager.class);
    PendingIntent p = pi(c, id, title, text);
    if (Build.VERSION.SDK_INT < 31 || m.canScheduleExactAlarms()) m.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
    else m.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p);
  }

  static void cancel(Context c, int id) { c.getSystemService(AlarmManager.class).cancel(pi(c, id, "", "")); }

  static synchronized void setAll(Context c, String json) {
    JSONArray a;
    try { a = new JSONArray(json); } catch (JSONException e) { return; }
    sp(c).edit().putString("lista", json).apply();
    long now = System.currentTimeMillis();
    for (int i = 0; i < MAX; i++) {
      JSONObject o = a.optJSONObject(i);
      if (o != null && o.optLong("at") > now) put(c, i, o.optLong("at"), o.optString("title"), o.optString("text"));
      else cancel(c, i);
    }
  }

  static void redo(Context c) {
    setAll(c, sp(c).getString("lista", "[]"));
    long t = sp(c).getLong("timer", 0);
    if (t > System.currentTimeMillis()) put(c, TIMER, t, sp(c).getString("timerT", ""), "O tempo de foco acabou");
  }

  static void show(Context c, int id, String title, String text) {
    NotificationManager n = c.getSystemService(NotificationManager.class);
    NotificationChannel ch = new NotificationChannel("avisos", "Avisos do planner", NotificationManager.IMPORTANCE_HIGH);
    ch.enableVibration(true);
    n.createNotificationChannel(ch);
    PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, Main.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE);
    n.notify(title + text, id, new Notification.Builder(c, "avisos").setSmallIcon(R.drawable.aviso).setColor(0xff2456d6)
      .setContentTitle(title).setContentText(text).setContentIntent(open).setAutoCancel(true).setCategory(Notification.CATEGORY_REMINDER).build());
  }
}
