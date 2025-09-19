package com.iflytek.xiriopenplaformdemo;

import static android.webkit.WebSettings.LOAD_DEFAULT;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.net.http.SslError;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 系统WebView演示Activity
 * 使用Android原生WebView，与X5 WebView进行对比
 */
public class SystemWebActivity extends Activity {

    private WebView mSystemWebView;
    private EditText mEtUrl;
    private Button mBtnBack;
    private Button mBtnRefresh;
    private Button mBtnGo;
    private TextView mTvTitle;
    private ProgressBar mProgressBar;

    private static final String DEFAULT_URL = "https://zp.jsitv.net:1443/medium/orderservice/productSelect?spID=20230004&content=xQGqyYNiQudKWGnEIFxsR%2BE6dfkN7Kwd%2BlMmiWPzpr6AwXPruptUrzc0HBADkioZpvk1TaFKt%2BUWFLebMUUTqXHHzp2Raef9ZqWiZytU9Woz503RCb0euZtoHv7zDGWYKvQveaBZj3fWW4hZgr7n57IEZxaG6Df1lnm75b17WSs%3D";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_system_web);
        
        initViews();
        setupWebView();
        setupListeners();
        
        // 加载默认URL
        loadUrl(DEFAULT_URL);
    }

    private void initViews() {
        mSystemWebView = findViewById(R.id.system_webview);
        mEtUrl = findViewById(R.id.et_url);
        mBtnBack = findViewById(R.id.btn_back);
        mBtnRefresh = findViewById(R.id.btn_refresh);
        mBtnGo = findViewById(R.id.btn_go);
        mTvTitle = findViewById(R.id.tv_title);
        mProgressBar = findViewById(R.id.progress_bar);
    }

    private void setupWebView() {
        WebSettings webSettings = mSystemWebView.getSettings();
        
        // 启用JavaScript
        webSettings.setJavaScriptEnabled(true);
        
        // 启用DOM storage API
        webSettings.setDomStorageEnabled(true);
        
        // 启用数据库
        webSettings.setDatabaseEnabled(true);
        
        // 启用Application Caches
//        webSettings.setCacheMode(LOAD_DEFAULT);
//
//        // 设置Application Caches缓存目录
//        webSettings.setAppCachePath(getCacheDir().getAbsolutePath());
        
        // 设置缓存模式
        webSettings.setCacheMode(LOAD_DEFAULT);
        
        // 支持缩放
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        
        // 设置UserAgent
        webSettings.setUserAgentString(webSettings.getUserAgentString() + " SystemWebView");
        
        // 允许加载混合内容 (API 21+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
        
        // 允许文件访问
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);
        
        // 设置编码
        webSettings.setDefaultTextEncodingName("utf-8");
        
        // 设置WebViewClient
        mSystemWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    String url = request.getUrl().toString();
                    return handleUrlLoading(view, url);
                }
                return false;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrlLoading(view, url);
            }

            private boolean handleUrlLoading(WebView view, String url) {
                // 处理特殊协议
                if (url.startsWith("tel:") || url.startsWith("mailto:") || url.startsWith("sms:")) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        startActivity(intent);
                        return true;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                
                // 在当前WebView中加载
                view.loadUrl(url);
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                mProgressBar.setVisibility(View.VISIBLE);
                mEtUrl.setText(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                mProgressBar.setVisibility(View.GONE);
                mTvTitle.setText(view.getTitle());
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                // Toast.makeText(SystemWebActivity.this, "页面加载出错", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                // Toast.makeText(SystemWebActivity.this, "页面加载出错: " + description, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                // 处理SSL错误，这里选择继续加载
                handler.proceed();
            }
        });
        
        // 设置WebChromeClient
        mSystemWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
                mProgressBar.setProgress(newProgress);
                if (newProgress == 100) {
                    mProgressBar.setVisibility(View.GONE);
                } else {
                    mProgressBar.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                super.onReceivedTitle(view, title);
                if (!TextUtils.isEmpty(title)) {
                    mTvTitle.setText(title);
                }
            }
        });
    }

    private void setupListeners() {
        // 返回按钮
        mBtnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mSystemWebView.canGoBack()) {
                    mSystemWebView.goBack();
                } else {
                    finish();
                }
            }
        });
        
        // 刷新按钮
        mBtnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mSystemWebView.reload();
            }
        });
        
        // 访问按钮
        mBtnGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = mEtUrl.getText().toString().trim();
                if (!TextUtils.isEmpty(url)) {
                    loadUrl(url);
                } else {
                    Toast.makeText(SystemWebActivity.this, "请输入有效的网址", Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        // URL输入框回车监听
        mEtUrl.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN) {
                    mBtnGo.performClick();
                    return true;
                }
                return false;
            }
        });
    }

    /**
     * 加载URL
     */
    private void loadUrl(String url) {
        if (TextUtils.isEmpty(url)) {
            return;
        }
        
        // 补全协议
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        
        mSystemWebView.loadUrl(url);
        mEtUrl.setText(url);
    }

    @Override
    public void onBackPressed() {
        if (mSystemWebView.canGoBack()) {
            mSystemWebView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mSystemWebView != null) {
            mSystemWebView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mSystemWebView != null) {
            mSystemWebView.onPause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mSystemWebView != null) {
            mSystemWebView.destroy();
        }
    }
}
