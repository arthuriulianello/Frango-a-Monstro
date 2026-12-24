package app.meuplanner;

import android.content.*;

public class Alarme extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    Avisos.show(c, i.getIntExtra("id", 0), i.getStringExtra("title"), i.getStringExtra("text"));
  }
}
