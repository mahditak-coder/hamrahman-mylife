package com.hamrahman.mylife.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.hamrahman.mylife.core.VisualBridge;

/** موتور بصری محلی — WebView فقط محتوای داخل APK را بارگذاری میکند.
 *  در صورت شکست، جایگزین بومی ساده نشان داده میشود. */
public class VisualView extends WebView {
    private View fallback;

    public VisualView(Context c, String scene, int heightDp) {
        super(c);
        setLayoutParams(new android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, heightDp)));
        WebSettings ws = getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(false);
        ws.setAllowFileAccess(true);
        ws.setAllowContentAccess(false);
        ws.setMediaPlaybackRequiresUserGesture(true);
        setBackgroundColor(Color.TRANSPARENT);
        addJavascriptInterface(new VisualBridge(c, scene), "HamrahBridge");
        setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String url = r.getUrl().toString();
                return !url.startsWith("file:///android_asset/");
            }
            @Override public void onReceivedError(WebView v, int code, String desc, String failingUrl) {
                showFallback(c);
            }
        });
        setWebChromeClient(new android.webkit.WebChromeClient() {
            @Override public boolean onConsoleMessage(android.webkit.ConsoleMessage m) {
                if (m != null && String.valueOf(m.message()).contains("Uncaught")) showFallback(getContext());
                return true;
            }
        });
        loadUrl("file:///android_asset/visual/index.html?scene=" + scene);
    }

    private void showFallback(Context c) {
        if (fallback != null) return;
        fallback = Ui.text(c, "نمایش سادهٔ همراه من", 15, Ui.MUTED, false, android.view.Gravity.CENTER);
        fallback.setBackgroundColor(Ui.CARD);
        try { addView(fallback, new android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT)); } catch (Exception ignored) {}
    }

    public View getFallback() { return fallback; }

    /** بهجای ساخت WebView جدید، فقط داده و صحنه را به موتور فعال منتقل میکند. */
    public void refresh(String scene) {
        String js = "window.HamrahRefresh && window.HamrahRefresh('" + scene + "')";
        if (android.os.Build.VERSION.SDK_INT >= 19) evaluateJavascript(js, null);
        else loadUrl("javascript:" + js);
    }

    /** بدون توقف سراسری؛ فقط حلقهٔ صحنهٔ همین WebView متوقف میشود. */
    public void pause() {
        evaluateJavascript("window.HamrahPause && window.HamrahPause()", null);
    }
    public void resume() {
        evaluateJavascript("window.HamrahResume && window.HamrahResume()", null);
    }
    public void release() {
        try { destroy(); } catch (Exception ignored) {}
    }
}
