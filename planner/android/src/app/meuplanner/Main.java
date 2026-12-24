package app.meuplanner;

import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;

/** Abre o planner publicado no GitHub Pages: quando a página é atualizada, o app se atualiza junto. */
public class Main extends Activity {
  static final String URL = "https://arthuriulianello.github.io/Frango-a-Monstro/planner/";
  WebView w;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    w.setBackgroundColor(0xff0f1440);
    setContentView(w);
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(false);
    s.setTextZoom(100);
    w.addJavascriptInterface(new Ponte(), "AndroidApp");
    w.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        if (r.getUrl().toString().startsWith(URL)) return false;
        if ("https".equals(r.getUrl().getScheme())) try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (ActivityNotFoundException e) { }
        return true;
      }
      @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
        if (r.isForMainFrame()) v.loadDataWithBaseURL(null, "<meta name=viewport content='width=device-width'><body style='margin:0;background:#0f1440;color:#fff;font:20px sans-serif;padding:25vh 24px;text-align:center'>"
          + "<p>Sem internet pra abrir o planner pela primeira vez.</p><a style='display:inline-block;background:#fff;color:#0f1440;padding:16px 28px;border-radius:14px;text-decoration:none' href='" + URL + "'>Tentar de novo</a>", "text/html", "utf-8", null);
      }
    });
    if (b == null) w.loadUrl(URL); else w.restoreState(b);
  }

  @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); w.saveState(b); }
  @Override protected void onPause() { super.onPause(); CookieManager.getInstance().flush(); w.onPause(); }
  @Override protected void onResume() { super.onResume(); w.onResume(); }
  @Override public void onBackPressed() { if (w.canGoBack()) w.goBack(); else super.onBackPressed(); }

  void toast(String t) { runOnUiThread(() -> Toast.makeText(this, t, Toast.LENGTH_LONG).show()); }

  boolean pode() { return Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED; }

  @Override public void onRequestPermissionsResult(int q, String[] p, int[] g) {
    if (q == 2) { if (pode()) teste(); else toast("Avisos bloqueados. Libere nas configurações do Android, em Apps > Planner > Notificações."); }
  }

  void teste() { Avisos.put(this, 9001, System.currentTimeMillis() + 10000, "Teste do planner", "Se você viu isto, os avisos funcionam."); toast("Feche o app agora. O aviso chega em uns 10 segundos."); }

  class Ponte {
    @JavascriptInterface public void setAlarms(String json) { Avisos.setAll(Main.this, json); }
    @JavascriptInterface public void timer(double at, String t) {
      Avisos.sp(Main.this).edit().putLong("timer", (long) at).putString("timerT", t).apply();
      Avisos.put(Main.this, Avisos.TIMER, (long) at, t, "O tempo de foco acabou");
      runOnUiThread(() -> getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON));
    }
    @JavascriptInterface public void cancelTimer() {
      Avisos.sp(Main.this).edit().remove("timer").apply();
      Avisos.cancel(Main.this, Avisos.TIMER);
      runOnUiThread(() -> getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON));
    }
    @JavascriptInterface public void askNotify() { if (!pode()) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1); }
    @JavascriptInterface public void testAlarm() { if (pode()) teste(); else requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2); }
    @JavascriptInterface public void copy(String t) { runOnUiThread(() -> getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Planner", t))); }
    @JavascriptInterface public void saveImage(String b64, String name) {
      try {
        ContentValues v = new ContentValues();
        v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
        v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        Uri u = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
        try (OutputStream o = getContentResolver().openOutputStream(u)) { o.write(Base64.decode(b64, Base64.DEFAULT)); }
        toast("Imagem salva na galeria");
      } catch (Exception e) { toast("Não deu pra salvar a imagem"); }
    }
  }
}
