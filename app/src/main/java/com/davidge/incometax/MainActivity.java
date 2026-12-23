package com.davidge.incometax;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.*;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import org.json.JSONObject;

public class MainActivity extends Activity {
  WebView w; String pending;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().setStatusBarColor(0xFF0036B0);
    w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.setWebChromeClient(new WebChromeClient());
    w.addJavascriptInterface(this, "Android");
    setContentView(w);
    w.loadUrl("file:///android_asset/index.html");
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
  }
  @JavascriptInterface public void sync(String json) { Rem.save(this, json); }
  @JavascriptInterface public void save(String name, String data) {
    pending = data;
    startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
      .setType(name.endsWith(".csv") ? "text/csv" : "application/json").putExtra(Intent.EXTRA_TITLE, name), 2);
  }
  @JavascriptInterface public void load() {
    startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), 3);
  }
  @Override protected void onActivityResult(int req, int res, Intent d) {
    if (res != RESULT_OK || d == null) return;
    Uri u = d.getData();
    try {
      if (req == 2) {
        try (OutputStream o = getContentResolver().openOutputStream(u, "wt")) { o.write(pending.getBytes("UTF-8")); }
        Toast.makeText(this, "Archivo guardado", Toast.LENGTH_SHORT).show();
      } else if (req == 3) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        try (InputStream in = getContentResolver().openInputStream(u)) { byte[] buf = new byte[8192]; int n; while ((n = in.read(buf)) > 0) o.write(buf, 0, n); }
        w.evaluateJavascript("imp(" + JSONObject.quote(o.toString("UTF-8")) + ")", null);
      }
    } catch (Exception e) { Toast.makeText(this, "No se pudo procesar el archivo", Toast.LENGTH_LONG).show(); }
  }
}
