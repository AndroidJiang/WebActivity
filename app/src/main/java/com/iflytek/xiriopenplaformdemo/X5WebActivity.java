package com.iflytek.xiriopenplaformdemo;
//
//import android.app.Activity;
//import android.content.Intent;
//import android.graphics.PixelFormat;
//import android.net.Uri;
//import android.os.Bundle;
//import android.support.annotation.Nullable;
//import android.text.TextUtils;
//import android.view.KeyEvent;
//import android.view.View;
//import android.view.WindowManager;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ProgressBar;
//import android.widget.TextView;
//import android.widget.Toast;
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
// * 腾讯X5 WebView演示Activity
// * 集成腾讯X5内核，提供更好的网页兼容性和性能
// */
//public class X5WebActivity extends Activity {
//
//    private WebView mX5WebView;
//    private EditText mEtUrl;
//    private Button mBtnBack;
//    private Button mBtnRefresh;
//    private Button mBtnGo;
//    private Button mBtnDownloadX5;
//    private TextView mTvTitle;
//    private TextView mTvX5Status;
//    private ProgressBar mProgressBar;
//
//    private static final String DEFAULT_URL = "https://h5.play.cn";
//
//    @Override
//    protected void onCreate(@Nullable Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//
//        // 设置硬件加速和像素格式
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
//                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);
//        getWindow().setFormat(PixelFormat.TRANSLUCENT);
//
//        setContentView(R.layout.activity_x5web);
//
//        initViews();
//        initX5Environment();
//        setupWebView();
//        setupListeners();
//
//        // 加载默认URL
//        loadUrl(DEFAULT_URL);
//    }
//
//    /**
//     * 初始化X5环境
//     */
//    private void initX5Environment() {
//        // 检查X5内核状态
//        boolean canUseX5 = QbSdk.canLoadX5(getApplicationContext());
//        int tbsVersionCode = QbSdk.getTbsVersion(getApplicationContext());
//        String tbsVersion = String.valueOf(tbsVersionCode);
//        boolean isTbsCoreInited = QbSdk.isTbsCoreInited();
//
//        // 显示详细的X5内核信息
//        StringBuilder info = new StringBuilder();
//        info.append("X5内核 - ");
//        if (canUseX5) {
//            String versionText = (tbsVersionCode == 0) ? "系统内核" : "版本: " + tbsVersion;
//            info.append("✓ 可用 | ").append(versionText);
//        } else {
//            info.append("✗ 不可用，使用系统内核");
//        }
//
//        if (mTvX5Status != null) {
//            mTvX5Status.setText(info.toString());
//        }
//
//        // 如果X5内核不可用，显示下载按钮
//        if (mBtnDownloadX5 != null) {
//            if (!canUseX5) {
//                mBtnDownloadX5.setVisibility(View.VISIBLE);
//                Toast.makeText(this, "提示：首次使用需要下载X5内核", Toast.LENGTH_SHORT).show();
//            } else {
//                mBtnDownloadX5.setVisibility(View.GONE);
//            }
//        }
//    }
//
//    private void initViews() {
//        mX5WebView = findViewById(R.id.x5_webview);
//        mEtUrl = findViewById(R.id.et_url);
//        mBtnBack = findViewById(R.id.btn_back);
//        mBtnRefresh = findViewById(R.id.btn_refresh);
//        mBtnGo = findViewById(R.id.btn_go);
//        mBtnDownloadX5 = findViewById(R.id.btn_download_x5);
//        mTvTitle = findViewById(R.id.tv_title);
//        mTvX5Status = findViewById(R.id.tv_x5_status);
//        mProgressBar = findViewById(R.id.progress_bar);
//    }
//
//    private void setupWebView() {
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
//        // 启用Application Caches
//        webSettings.setAppCacheEnabled(true);
//
//        // 设置Application Caches缓存目录
//        webSettings.setAppCachePath(getCacheDir().getAbsolutePath());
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
//        webSettings.setUserAgentString(webSettings.getUserAgentString() + " X5WebView");
//
//        // X5 WebView默认允许混合内容，无需额外设置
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
//            public boolean shouldOverrideUrlLoading(WebView view, String url) {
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
//            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
//                super.onPageStarted(view, url, favicon);
//                mProgressBar.setVisibility(View.VISIBLE);
//                mEtUrl.setText(url);
//            }
//
//            @Override
//            public void onPageFinished(WebView view, String url) {
//                super.onPageFinished(view, url);
//                mProgressBar.setVisibility(View.GONE);
//                mTvTitle.setText(view.getTitle());
//            }
//
//            @Override
//            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
//                super.onReceivedError(view, request, error);
////                Toast.makeText(X5WebActivity.this, "页面加载出错", Toast.LENGTH_SHORT).show();
//            }
//
//            @Override
//            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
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
//                if (mX5WebView.canGoBack()) {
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
//                mX5WebView.reload();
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
//                    Toast.makeText(X5WebActivity.this, "请输入有效的网址", Toast.LENGTH_SHORT).show();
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
//
//        // X5内核下载按钮
//        mBtnDownloadX5.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                downloadX5Kernel();
//            }
//        });
//    }
//
//    /**
//     * 手动下载X5内核
//     */
//    private void downloadX5Kernel() {
//        Toast.makeText(this, "开始下载X5内核，请稍候...", Toast.LENGTH_SHORT).show();
//        mBtnDownloadX5.setEnabled(false);
//        mBtnDownloadX5.setText("下载中...");
//
//        // 重新初始化X5 (某些版本可能不支持reset方法)
//        try {
//            QbSdk.reset(getApplicationContext());
//        } catch (Exception e) {
//            // 如果reset方法不存在，忽略此调用
//        }
//        QbSdk.setDownloadWithoutWifi(true);
//
//        QbSdk.PreInitCallback cb = new QbSdk.PreInitCallback() {
//            @Override
//            public void onViewInitFinished(final boolean isSuccess) {
//                runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        mBtnDownloadX5.setEnabled(true);
//                        mBtnDownloadX5.setText("下载内核");
//
//                        if (isSuccess) {
//                            Toast.makeText(X5WebActivity.this, "X5内核下载成功！", Toast.LENGTH_SHORT).show();
//                            // 重新检查状态
//                            initX5Environment();
//                        } else {
//                            Toast.makeText(X5WebActivity.this, "X5内核下载失败，将使用系统内核", Toast.LENGTH_SHORT).show();
//                        }
//                    }
//                });
//            }
//
//            @Override
//            public void onCoreInitFinished() {
//                // 内核初始化完成
//            }
//        };
//
//        QbSdk.initX5Environment(getApplicationContext(), cb);
//    }
//
//    /**
//     * 加载URL
//     */
//    private void loadUrl(String url) {
//        if (TextUtils.isEmpty(url)) {
//            return;
//        }
//
//        // 补全协议
//        if (!url.startsWith("http://") && !url.startsWith("https://")) {
//            url = "https://" + url;
//        }
//
//        mX5WebView.loadUrl(url);
//        mEtUrl.setText(url);
//    }
//
//    @Override
//    public void onBackPressed() {
//        if (mX5WebView.canGoBack()) {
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
//        }
//    }
//}
