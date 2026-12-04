package com.tasbih.zahra;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class MainActivity extends Activity {

    private WebView webView;

    public class Bridge {
        private final Vibrator vibrator;

        Bridge(Context c) {
            vibrator = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        }

        @JavascriptInterface
        public void vibrate(String spec) {
            try {
                if (vibrator == null || !vibrator.hasVibrator()) return;
                String[] p = spec.split(",");
                if (p.length == 1) {
                    vibrator.vibrate(VibrationEffect.createOneShot(
                            Long.parseLong(p[0].trim()), VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    long[] pattern = new long[p.length + 1];
                    pattern[0] = 0;
                    for (int i = 0; i < p.length; i++) pattern[i + 1] = Long.parseLong(p[i].trim());
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
                }
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Color.parseColor("#04342C"));
        w.setNavigationBarColor(Color.parseColor("#04342C"));

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#04342C"));
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        webView.addJavascriptInterface(new Bridge(this), "AndroidBridge");
        setContentView(webView);

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl("file:///android_asset/index.html");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }
}
