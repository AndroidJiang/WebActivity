//package com.iflytek.xiriopenplaformdemo;
//
//import android.app.Activity;
//import android.content.Intent;
//import android.graphics.Bitmap;
//import android.net.Uri;
//import android.os.Bundle;
//import android.text.TextUtils;
//import android.util.Log;
//import android.view.KeyEvent;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.FrameLayout;
//import android.widget.ProgressBar;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.Nullable;
//
//import com.tencent.smtt.export.external.interfaces.SslError;
//import com.tencent.smtt.export.external.interfaces.SslErrorHandler;
//import com.tencent.smtt.export.external.interfaces.WebResourceError;
//import com.tencent.smtt.export.external.interfaces.WebResourceRequest;
//import com.tencent.smtt.sdk.QbSdk;
//import com.tencent.smtt.sdk.WebChromeClient;
//import com.tencent.smtt.sdk.WebSettings;
//import com.tencent.smtt.sdk.WebView;
//import com.tencent.smtt.sdk.WebViewClient;
//
///**
// * 修复版X5 WebView演示Activity
// * 完整的X5 WebView实现，包含内核检查和错误处理
// */
//public class X5WebActivity_Fixed extends Activity {
//
//    private static final String TAG = "X5WebActivity_Fixed";
//    private WebView mX5WebView;
//    private EditText mEtUrl;
//    private Button mBtnBack;
//    private Button mBtnRefresh;
//    private Button mBtnGo;
//    private TextView mTvTitle;
//    private ProgressBar mProgressBar;
//    private FrameLayout mWebViewContainer;
//    private TextView mTvStatus;
//
//    private static final String DEFAULT_URL = "https://h5.play.cn";
//
//    @Override
//    protected void onCreate(@Nullable Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_x5web_fixed);
//
//        initViews();
//        checkX5Status();
//    }
//
//    private void initViews() {
//        mEtUrl = findViewById(R.id.et_url);
//        mBtnBack = findViewById(R.id.btn_back);
//        mBtnRefresh = findViewById(R.id.btn_refresh);
//        mBtnGo = findViewById(R.id.btn_go);
//        mTvTitle = findViewById(R.id.tv_title);
//        mProgressBar = findViewById(R.id.progress_bar);
//        mWebViewContainer = findViewById(R.id.webview_container);
//        mTvStatus = findViewById(R.id.tv_status);
//    }
//
//    private void checkX5Status() {
//        // 检查X5内核状态
//        boolean canLoadX5 = QbSdk.canLoadX5(getApplicationContext());
//        int x5Version = QbSdk.getTbsVersion(this);
//
//        String statusText = String.format(
//            "X5内核状态: %s\nX5版本: %s\n是否支持X5: %s",
//            canLoadX5 ? "已加载" : "未加载",
//            x5Version > 0 ? String.valueOf(x5Version) : "未安装",
//            QbSdk.isTbsCoreInited() ? "是" : "否"
//        );
//
//        mTvStatus.setText(statusText);
//        Log.d(TAG, statusText);
//
//        if (canLoadX5) {
//            Log.d(TAG, "X5内核可用，使用X5 WebView");
//            setupX5WebView();
//            setupListeners();
//            loadUrl(DEFAULT_URL);
//        } else {
//            Log.w(TAG, "X5内核不可用，显示状态信息");
//            showX5InitDialog();
//        }
//    }
//
//    private void showX5InitDialog() {
//        String message = "X5内核未加载成功！\n\n可能原因：\n" +
//                "1. 首次运行，内核正在下载\n" +
//                "2. 网络连接问题\n" +
//                "3. 设备不支持X5内核\n\n" +
//                "建议：\n" +
//                "1. 确保网络连接正常\n" +
//                "2. 重启应用尝试\n" +
//                "3. 使用系统WebView作为备选";
//
//        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
//
//        // 5秒后自动跳转到系统WebView
//        mTvStatus.postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                Intent intent = new Intent(X5WebActivity_Fixed.this, SystemWebActivity.class);
//                startActivity(intent);
//                finish();
//            }
//        }, 5000);
//    }
//
//    private void setupX5WebView() {
//        mX5WebView = new WebView(this);
//        mWebViewContainer.addView(mX5WebView);
//
//        WebSettings webSettings = mX5WebView.getSettings();
//
//        // 启用JavaScript
//        webSettings.setJavaScriptEnabled(true);
//
//        // 启用DOM storage API
//        webSettings.setDomStorageEnabled(true);
//
//        // 启用数据库
//        webSettings.setDatabaseEnabled(true);
//
//        // 设置缓存模式
//        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
//
//        // 支持缩放
//        webSettings.setSupportZoom(true);
//        webSettings.setBuiltInZoomControls(true);
//        webSettings.setDisplayZoomControls(false);
//
//        // 设置UserAgent
//        String originalUA = webSettings.getUserAgentString();
//        webSettings.setUserAgentString(originalUA + " X5WebView/" + QbSdk.getTbsVersion(this));
//
//        // 允许加载混合内容 (API 21+)
//        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
//            webSettings.setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
//        }
//
//        // 允许文件访问
//        webSettings.setAllowFileAccess(true);
//        webSettings.setAllowContentAccess(true);
//
//        // 设置编码
//        webSettings.setDefaultTextEncodingName("utf-8");
//
//        // 设置WebViewClient
//        mX5WebView.setWebViewClient(new WebViewClient() {
//            @Override
//            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
//                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
//                    String url = request.getUrl().toString();
//                    return handleUrlLoading(view, url);
//                }
//                return false;
//            }
//
//            @Override
//            public boolean shouldOverrideUrlLoading(WebView view, String url) {
//                return handleUrlLoading(view, url);
//            }
//
//            private boolean handleUrlLoading(WebView view, String url) {
//                Log.d(TAG, "Loading URL: " + url);
//
//                // 处理特殊协议
//                if (url.startsWith("tel:") || url.startsWith("mailto:") || url.startsWith("sms:")) {
//                    try {
//                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
//                        startActivity(intent);
//                        return true;
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//
//                // 在当前WebView中加载
//                view.loadUrl(url);
//                return true;
//            }
//
//            @Override
//            public void onPageStarted(WebView view, String url, Bitmap favicon) {
//                super.onPageStarted(view, url, favicon);
//                Log.d(TAG, "Page started: " + url);
//                mProgressBar.setVisibility(View.VISIBLE);
//                mEtUrl.setText(url);
//            }
//
//            @Override
//            public void onPageFinished(WebView view, String url) {
//                super.onPageFinished(view, url);
//                Log.d(TAG, "Page finished: " + url);
//                mProgressBar.setVisibility(View.GONE);
//                mTvTitle.setText(view.getTitle());
//            }
//
//            @Override
//            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
//                super.onReceivedError(view, request, error);
//                Log.e(TAG, "Page error: " + error.toString());
//                Toast.makeText(X5WebActivity_Fixed.this, "页面加载出错: " + error.getDescription(), Toast.LENGTH_SHORT).show();
//            }
//
//            @Override
//            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
//                Log.w(TAG, "SSL Error: " + error.toString());
//                // 处理SSL错误，这里选择继续加载
//                handler.proceed();
//            }
//        });
//
//        // 设置WebChromeClient
//        mX5WebView.setWebChromeClient(new WebChromeClient() {
//            @Override
//            public void onProgressChanged(WebView view, int newProgress) {
//                super.onProgressChanged(view, newProgress);
//                mProgressBar.setProgress(newProgress);
//                if (newProgress == 100) {
//                    mProgressBar.setVisibility(View.GONE);
//                } else {
//                    mProgressBar.setVisibility(View.VISIBLE);
//                }
//            }
//
//            @Override
//            public void onReceivedTitle(WebView view, String title) {
//                super.onReceivedTitle(view, title);
//                if (!TextUtils.isEmpty(title)) {
//                    mTvTitle.setText(title);
//                }
//            }
//        });
//    }
//
//    private void setupListeners() {
//        // 返回按钮
//        mBtnBack.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (mX5WebView != null && mX5WebView.canGoBack()) {
//                    mX5WebView.goBack();
//                } else {
//                    finish();
//                }
//            }
//        });
//
//        // 刷新按钮
//        mBtnRefresh.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (mX5WebView != null) {
//                    mX5WebView.reload();
//                }
//            }
//        });
//
//        // 访问按钮
//        mBtnGo.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                String url = mEtUrl.getText().toString().trim();
//                if (!TextUtils.isEmpty(url)) {
//                    loadUrl(url);
//                } else {
//                    Toast.makeText(X5WebActivity_Fixed.this, "请输入有效的网址", Toast.LENGTH_SHORT).show();
//                }
//            }
//        });
//
//        // URL输入框回车监听
//        mEtUrl.setOnKeyListener(new View.OnKeyListener() {
//            @Override
//            public boolean onKey(View v, int keyCode, KeyEvent event) {
//                if (keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN) {
//                    mBtnGo.performClick();
//                    return true;
//                }
//                return false;
//            }
//        });
//    }
//
//    /**
//     * 加载URL
//     */
//    private void loadUrl(String url) {
//        if (TextUtils.isEmpty(url) || mX5WebView == null) {
//            return;
//        }
//
//        // 补全协议
//        if (!url.startsWith("http://") && !url.startsWith("https://")) {
//            url = "https://" + url;
//        }
//
//        Log.d(TAG, "Loading URL: " + url);
//        mX5WebView.loadUrl(url);
//        mEtUrl.setText(url);
//    }
//
//    @Override
//    public void onBackPressed() {
//        if (mX5WebView != null && mX5WebView.canGoBack()) {
//            mX5WebView.goBack();
//        } else {
//            super.onBackPressed();
//        }
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        if (mX5WebView != null) {
//            mX5WebView.onResume();
//        }
//    }
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//        if (mX5WebView != null) {
//            mX5WebView.onPause();
//        }
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        if (mX5WebView != null) {
//            mX5WebView.destroy();
//            mWebViewContainer.removeView(mX5WebView);
//        }
//    }
//}
