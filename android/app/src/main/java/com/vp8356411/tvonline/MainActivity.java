package com.vp8356411.tvonline;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {
    private static final int FILE_CHOOSER_REQUEST = 1;
    private static final String ASSET_ORIGIN = "https://appassets.androidplatform.net/assets/";
    private static final Map<String, String> ASSET_TYPES = new HashMap<>();

    static {
        ASSET_TYPES.put("index.html", "text/html");
        ASSET_TYPES.put("manifest.webmanifest", "application/manifest+json");
        ASSET_TYPES.put("sw.js", "application/javascript");
        ASSET_TYPES.put("icon-192.png", "image/png");
        ASSET_TYPES.put("icon-512.png", "image/png");
        ASSET_TYPES.put("icon-maskable-512.png", "image/png");
        ASSET_TYPES.put("apple-touch-icon.png", "image/png");
    }

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(
                    WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (!url.startsWith(ASSET_ORIGIN)) {
                    return super.shouldInterceptRequest(view, request);
                }

                String name = url.substring(ASSET_ORIGIN.length());
                String mimeType = ASSET_TYPES.get(name);
                if (mimeType == null) {
                    return new WebResourceResponse(
                            "text/plain", "UTF-8", 404, "Not Found",
                            Collections.emptyMap(), null);
                }
                try {
                    return new WebResourceResponse(
                            mimeType, null, getAssets().open(name));
                } catch (IOException exception) {
                    return new WebResourceResponse(
                            "text/plain", "UTF-8", 404, "Not Found",
                            Collections.emptyMap(), null);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(
                    WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                Intent intent = params.createIntent();
                try {
                    startActivityForResult(intent, FILE_CHOOSER_REQUEST);
                } catch (ActivityNotFoundException exception) {
                    filePathCallback = null;
                    callback.onReceiveValue(null);
                    return false;
                }
                return true;
            }
        });

        setContentView(webView);
        webView.loadUrl(ASSET_ORIGIN + "index.html");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != FILE_CHOOSER_REQUEST || filePathCallback == null) {
            return;
        }
        Uri[] results = resultCode == RESULT_OK && data != null && data.getData() != null
                ? new Uri[]{data.getData()} : null;
        filePathCallback.onReceiveValue(results);
        filePathCallback = null;
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (filePathCallback != null) {
            filePathCallback.onReceiveValue(null);
            filePathCallback = null;
        }
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
