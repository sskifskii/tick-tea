package com.sskifskii.ticktea;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.MimeTypeMap;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collections;

public final class MainActivity extends Activity {
    private static final String ASSET_HOST = "appassets.androidplatform.net";
    private static final String START_URL = "https://" + ASSET_HOST + "/index.html";
    private static final String SESSION_KEY = "tick-tea:v2";
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(23, 24, 22));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                return !isAppUrl(url) || !"/index.html".equals(url.getPath());
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                String path = url.getPath();
                if (isAppUrl(url) && path != null && path.startsWith("/") && !path.contains("..")) {
                    String extension = path.substring(path.lastIndexOf('.') + 1);
                    String mimeType;
                    switch (extension) {
                        case "js": mimeType = "text/javascript"; break;
                        case "woff2": mimeType = "font/woff2"; break;
                        default: mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
                    }
                    if (mimeType != null) {
                        try {
                            return new WebResourceResponse(mimeType, null, getAssets().open("www" + path));
                        } catch (IOException ignored) {
                            // Fall through to the local 404 response.
                        }
                    }
                }
                return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found",
                        Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
            }
        });
        webView.addJavascriptInterface(new AndroidBridge(), "TickTeaAndroid");
        setContentView(webView);
        webView.loadUrl(START_URL);
    }

    @Override
    protected void onDestroy() {
        if (webView.getParent() instanceof ViewGroup) {
            ((ViewGroup) webView.getParent()).removeView(webView);
        }
        webView.destroy();
        super.onDestroy();
    }

    private static boolean isAppUrl(Uri url) {
        return "https".equals(url.getScheme()) && ASSET_HOST.equals(url.getEncodedAuthority());
    }

    public final class AndroidBridge {
        private final SharedPreferences preferences = getSharedPreferences("tea-session", MODE_PRIVATE);

        @JavascriptInterface
        public String loadState() {
            return preferences.getString(SESSION_KEY, null);
        }

        @JavascriptInterface
        public boolean saveState(String state) {
            // Commit before returning so an interrupted WebView cannot lose the latest action.
            return preferences.edit().putString(SESSION_KEY, state).commit();
        }

        @JavascriptInterface
        public void vibrate() {
            Vibrator vibrator = getSystemService(Vibrator.class);
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createWaveform(new long[] {0, 80, 80, 120}, -1));
            }
        }
    }
}
