package app.ekhtebarati;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
public class MainActivity extends Activity {
  WebView w; ValueCallback<Uri[]> cb;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.setWebViewClient(new WebViewClient());
    w.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> c, FileChooserParams p) {
        if (cb != null) cb.onReceiveValue(null);
        cb = c;
        startActivityForResult(p.createIntent(), 1);
        return true;
      }
    });
    setContentView(w);
    w.loadUrl("file:///android_asset/index.html");
  }
  @Override protected void onActivityResult(int q, int r, Intent d) {
    if (cb != null) cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r, d));
    cb = null;
  }
  @Override public void onBackPressed() {
    w.evaluateJavascript("!!(window.ekBack&&ekBack())", new ValueCallback<String>() {
      public void onReceiveValue(String v) { if (!"true".equals(v)) finish(); }
    });
  }
}
