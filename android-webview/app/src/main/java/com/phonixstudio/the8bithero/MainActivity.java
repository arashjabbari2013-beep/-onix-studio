package com.phonixstudio.the8bithero;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView webView;
    private boolean pageLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                pageLoaded = true;
                installLifecycleBridge();
                enterImmersiveMode();
            }
        });

        setContentView(webView);
        enterImmersiveMode();
        webView.loadUrl("file:///android_asset/index.html");
    }

    private void installLifecycleBridge() {
        String js = "(function(){if(window.__nativeLifecycleInstalled)return;" +
            "window.__nativeLifecycleInstalled=true;var nativeRaf=window.requestAnimationFrame.bind(window);" +
            "var paused=false,queued=[];window.requestAnimationFrame=function(cb){" +
            "if(paused){queued.push(cb);return 0;}return nativeRaf(function(t){" +
            "if(paused)queued.push(cb);else cb(t);});};" +
            "window.__nativePause=function(){paused=true;try{" +
            "if(window.__gameAudioContext&&window.__gameAudioContext.state==='running')" +
            "window.__gameAudioContext.suspend();}catch(e){}};" +
            "window.__nativeResume=function(){if(!paused)return;paused=false;" +
            "try{if(window.__gameAudioContext&&window.__gameAudioContext.state==='suspended')" +
            "window.__gameAudioContext.resume();}catch(e){}" +
            "var q=queued.splice(0);q.forEach(function(cb){nativeRaf(function(t){" +
            "if(paused)queued.push(cb);else cb(t);});});};})();";
        webView.evaluateJavascript(js, null);
    }

    private void enterImmersiveMode() {
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            w.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                View.SYSTEM_UI_FLAG_FULLSCREEN);
        }
    }

    @Override protected void onPause() {
        if (webView != null) {
            if (pageLoaded) webView.evaluateJavascript(
                "if(window.__nativePause)window.__nativePause();", null);
            webView.onPause();
        }
        WebView.pauseTimers();
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        WebView.resumeTimers();
        if (webView != null) {
            webView.onResume();
            if (pageLoaded) webView.evaluateJavascript(
                "if(window.__nativeResume)window.__nativeResume();", null);
        }
        enterImmersiveMode();
    }

    @Override public void onBackPressed() {
        // Ignore Back so a stray press does not close the game.
    }

    @Override protected void onDestroy() {
        if (webView != null) {
            webView.loadUrl("about:blank");
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
