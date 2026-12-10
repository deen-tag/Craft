package com.rhalisscraft.game;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    private WebView web;
    private ControllerServer server;

    /** Pont appelé par le jeu (JavaScript) pour obtenir l'adresse de la manette-téléphone. */
    public class Bridge {
        @JavascriptInterface
        public String getControllerUrl() {
            ControllerServer s = server;
            String u = (s == null) ? null : s.getUrl();
            return u == null ? "" : u;
        }

        /** Dit aux manettes-téléphones dans quel jeu on est ("car" ou "build"). */
        @JavascriptInterface
        public void padMode(final String mode) {
            final ControllerServer s = server;
            if (s == null || mode == null) return;
            new Thread(new Runnable() {
                @Override public void run() { s.broadcast("mode:" + mode); }
            }).start();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient());
        web.setBackgroundColor(Color.rgb(112, 190, 255));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setHapticFeedbackEnabled(false);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        setContentView(web);
        hideSystemUi();
        web.loadUrl("file:///android_asset/index.html");
    }

    private byte[] readAsset(String name) {
        try {
            InputStream in = getAssets().open(name);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            return out.toByteArray();
        } catch (Exception e) {
            return "<h1>Manette indisponible</h1>".getBytes();
        }
    }

    private void js(final String code) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                if (web != null) web.evaluateJavascript(code, null);
            }
        });
    }

    private void startController() {
        if (server != null) return;
        server = new ControllerServer(readAsset("controller.html"), 8765, new ControllerServer.Listener() {
            @Override public void onMask(int mask) { js("window.padInput&&window.padInput(" + mask + ")"); }
            @Override public void onClients(int count) { js("window.padStatus&&window.padStatus(" + count + ")"); }
        });
        server.start();
    }

    private void stopController() {
        if (server != null) {
            server.stop();
            server = null;
        }
    }

    private void hideSystemUi() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
        startController();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopController();
        if (web != null) {
            web.evaluateJavascript("window.padInput&&window.padInput(0);window.padStatus&&window.padStatus(0);window.pauseGame&&window.pauseGame()", null);
            web.onPause();
        }
    }

    // Bouton retour : pause / menu dans le jeu, quitte seulement depuis l'écran des jeux.
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (web == null) { super.onBackPressed(); return; }
        web.evaluateJavascript("window.onBack?window.onBack():'exit'", new ValueCallback<String>() {
            @Override
            public void onReceiveValue(String value) {
                if (value != null && value.contains("exit")) finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        stopController();
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }
}
