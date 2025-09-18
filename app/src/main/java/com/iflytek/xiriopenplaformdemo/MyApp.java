package com.iflytek.xiriopenplaformdemo;

import android.app.Application;
import android.util.Log;

import com.iflytek.xiri3.open.utils.Utils;
import com.tencent.smtt.export.external.TbsCoreSettings;
import com.tencent.smtt.sdk.QbSdk;

import java.util.HashMap;

public class MyApp extends Application {

    private static final String TAG = "MyApp";

    @Override
    public void onCreate() {
        super.onCreate();
        Utils.init(this);
        
        // 初始化X5内核
        initX5WebView();
    }

    /**
     * 初始化X5 WebView
     */
    private void initX5WebView() {
        // 在调用TBS初始化、创建WebView之前进行如下配置
        HashMap<String, Object> map = new HashMap<>();
        
        // 在WiFi和非WiFi情况下都允许下载内核
        map.put(TbsCoreSettings.TBS_SETTINGS_USE_SPEEDY_CLASSLOADER, true);
        map.put(TbsCoreSettings.TBS_SETTINGS_USE_DEXLOADER_SERVICE, true);
        QbSdk.initTbsSettings(map);

        // 搜集本地tbs内核信息并上报服务器，服务器返回结果决定使用哪个内核
        QbSdk.PreInitCallback cb = new QbSdk.PreInitCallback() {
            @Override
            public void onViewInitFinished(boolean isSuccess) {
                // x5内核初始化完成的回调，为true表示x5内核加载成功
                Log.d(TAG, "X5内核初始化完成: " + (isSuccess ? "成功" : "失败"));
                if (!isSuccess) {
                    Log.w(TAG, "X5内核加载失败，将使用系统内核");
                }
            }

            @Override
            public void onCoreInitFinished() {
                Log.d(TAG, "X5内核初始化结束");
            }
        };

        // 非WiFi情况下，主动下载x5内核
        QbSdk.setDownloadWithoutWifi(true);
        
        // 在较老版本的X5 SDK中可能不支持TbsListener
        // 这里注释掉以避免编译错误
        // QbSdk.setTbsListener(...); 
        
        // x5内核初始化接口
        QbSdk.initX5Environment(getApplicationContext(), cb);
    }
}
