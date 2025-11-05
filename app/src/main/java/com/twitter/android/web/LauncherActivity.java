package com.twitter.android.web;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.OnBackPressedDispatcher;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebResourceRequest;

public class LauncherActivity extends AppCompatActivity {

    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. 移除 ActionBar（应用栏）
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // 2. 加载在 activity_main.xml 中定义的布局
        setContentView(R.layout.activity_main);

        // 3. 配置 WebView
        webView = findViewById(R.id.webview);

        WebSettings webSettings = webView.getSettings();
        // 启用 JavaScript
        webSettings.setJavaScriptEnabled(true);
        // 启用 DOM 存储 (用于存储登录信息等)
        webSettings.setDomStorageEnabled(true);
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);

        // 自定义 WebViewClient 以处理外部链接
        webView.setWebViewClient(new WebViewClient() {

             // 检查 host 是否属于 x.com 或 twitter.com
            private boolean isInternalHost(String host) {
                if (host == null) return false;
                // 使用 endsWith 来兼容 www.x.com, mobile.twitter.com 等子域名
                return host.endsWith("x.com") || host.endsWith("twitter.com");
            }

             // 针对 API 24 (Nougat) 及更高版本的 URL 加载拦截方法
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost();

                if (isInternalHost(host)) {
                    // 如果是内部链接，让 WebView 自己加载，返回 false
                    return false;
                } else {
                    // 如果是外部链接，则调用默认浏览器打开
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(intent);
                    // 告诉 WebView 已经处理了该请求，返回 true
                    return true;
                }
            }

            // 针对较旧 API 版本的 URL 加载拦截方法 (保留兼容性)
            @SuppressWarnings("deprecation")
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Uri uri = Uri.parse(url);
                String host = uri.getHost();

                if (isInternalHost(host)) {
                    // 如果是内部链接，让 WebView 自己加载，返回 false
                    return false;
                } else {
                    // 如果是外部链接，则调用默认浏览器打开
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(intent);
                    // 告诉 WebView 已经处理了该请求，返回 true
                    return true;
                }
            }
        });

        // 4. 加载网页
        webView.loadUrl("https://x.com");

        // 5. 处理后退按钮事件，实现网页回退功能
        OnBackPressedDispatcher dispatcher = getOnBackPressedDispatcher();
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // 在这里处理后退事件
                if (webView != null && webView.canGoBack()) {
                    // 如果 WebView 可以后退，则执行后退操作
                    webView.goBack();
                } else {
                    // 如果 WebView 不能后退（即在首页），需要执行默认的后退操作（即退出 Activity）
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        };

        // 将回调添加到 Dispatcher，并使其与 Activity 的生命周期绑定
        dispatcher.addCallback(this, callback);
    }
}