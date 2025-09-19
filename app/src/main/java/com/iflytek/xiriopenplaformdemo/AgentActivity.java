package com.iflytek.xiriopenplaformdemo;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.just.agentweb.AgentWeb;
import com.just.agentweb.DefaultWebClient;
import com.just.agentweb.WebChromeClient;
import com.just.agentweb.WebViewClient;

/**
 * AgentWeb演示Activity
 * 展示AgentWeb的强大功能，包括进度条、文件下载、JS交互等
 */
public class AgentActivity extends Activity {

    private static final String TAG = "AgentActivity";
    private AgentWeb mAgentWeb;
    private TextView mTvStatus;

    // 使用与其他WebView相同的URL进行对比测试
    private static final String DEFAULT_URL = "https://zp.jsitv.net:1443/medium/orderservice/productSelect?spID=20230004&content=xQGqyYNiQudKWGnEIFxsR%2BE6dfkN7Kwd%2BlMmiWPzpr6AwXPruptUrzc0HBADkioZpvk1TaFKt%2BUWFLebMUUTqXHHzp2Raef9ZqWiZytU9Woz503RCb0euZtoHv7zDGWYKvQveaBZj3fWW4hZgr7n57IEZxaG6Df1lnm75b17WSs%3D";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agent);

        initViews();
        initAgentWeb();
        loadUrl(DEFAULT_URL);
    }

    private void initViews() {
        mTvStatus = findViewById(R.id.tv_status);
        updateStatus("AgentWeb初始化中...");
    }

    private void initAgentWeb() {
        Log.d(TAG, "开始初始化AgentWeb");

        LinearLayout webContainer = findViewById(R.id.web_container);

        mAgentWeb = AgentWeb.with(this)
                .setAgentWebParent(webContainer, new LinearLayout.LayoutParams(-1, -1))
                .useDefaultIndicator() // 使用默认进度条
                .setWebChromeClient(new WebChromeClient() {
                    @Override
                    public void onReceivedTitle(android.webkit.WebView view, String title) {
                        super.onReceivedTitle(view, title);
                        Log.d(TAG, "页面标题: " + title);
                        updateStatus("AgentWeb运行正常 - " + title);
                    }

                    @Override
                    public void onProgressChanged(android.webkit.WebView view, int newProgress) {
                        super.onProgressChanged(view, newProgress);
                        Log.d(TAG, "加载进度: " + newProgress + "%");
                        if (newProgress < 100) {
                            updateStatus("AgentWeb加载中... " + newProgress + "%");
                        }
                    }
                })
                .setWebViewClient(new WebViewClient() {
                    @Override
                    public void onPageStarted(android.webkit.WebView view, String url, android.graphics.Bitmap favicon) {
                        super.onPageStarted(view, url, favicon);
                        Log.d(TAG, "开始加载页面: " + url);
                        updateStatus("AgentWeb开始加载: " + url);
                    }

                    @Override
                    public void onPageFinished(android.webkit.WebView view, String url) {
                        super.onPageFinished(view, url);
                        Log.d(TAG, "页面加载完成: " + url);
                        updateStatus("AgentWeb加载完成");
                    }

                    @Override
                    public void onReceivedError(android.webkit.WebView view, int errorCode, String description, String failingUrl) {
                        super.onReceivedError(view, errorCode, description, failingUrl);
                        Log.e(TAG, "页面加载错误: " + description);
                        updateStatus("AgentWeb加载错误: " + description);
                    }
                })
                .setMainFrameErrorView(R.layout.agentweb_error_page, -1)
                .setSecurityType(AgentWeb.SecurityType.STRICT_CHECK)
                .setOpenOtherPageWays(DefaultWebClient.OpenOtherPageWays.ASK)
                .interceptUnkownUrl() // 拦截找不到相关页面的Scheme
                .createAgentWeb()
                .ready()
                .go(null);

        // 启用调试模式
        android.webkit.WebView.setWebContentsDebuggingEnabled(true);

        Log.d(TAG, "AgentWeb初始化完成");
        updateStatus("AgentWeb初始化完成，等待加载页面...");
    }

    private void updateStatus(String status) {
        if (mTvStatus != null) {
            mTvStatus.setText(status);
        }
        Log.i(TAG, "状态更新: " + status);
    }

    private void loadUrl(String url) {
        if (mAgentWeb != null) {
            Log.d(TAG, "加载URL: " + url);
            mAgentWeb.getUrlLoader().loadUrl(url);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (mAgentWeb != null && mAgentWeb.handleKeyEvent(keyCode, event)) {
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onPause() {
        if (mAgentWeb != null) {
            mAgentWeb.getWebLifeCycle().onPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        if (mAgentWeb != null) {
            mAgentWeb.getWebLifeCycle().onResume();
        }
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        if (mAgentWeb != null) {
            mAgentWeb.getWebLifeCycle().onDestroy();
        }
        super.onDestroy();
    }

    /**
     * AgentWeb的优势功能展示
     */
    private void showAgentWebFeatures() {
        Log.i(TAG, "=== AgentWeb功能特性 ===");
        Log.i(TAG, "✅ 自动处理权限申请");
        Log.i(TAG, "✅ 内置文件下载功能");
        Log.i(TAG, "✅ 自动处理文件上传");
        Log.i(TAG, "✅ 支持全屏视频播放");
        Log.i(TAG, "✅ 智能拦截电话、短信、邮件");
        Log.i(TAG, "✅ 支持自定义错误页面");
        Log.i(TAG, "✅ 内置进度条指示器");
        Log.i(TAG, "✅ 支持JS安全检查");
        Log.i(TAG, "✅ 自动处理SSL错误");
        Log.i(TAG, "✅ 智能UserAgent管理");
    }
}

