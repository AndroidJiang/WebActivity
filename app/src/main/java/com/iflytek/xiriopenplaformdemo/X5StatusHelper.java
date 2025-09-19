package com.iflytek.xiriopenplaformdemo;

import android.content.Context;
import android.util.Log;

import com.tencent.smtt.sdk.QbSdk;

/**
 * X5 WebView状态检查工具类
 * 用于诊断X5内核加载状态和问题
 */
public class X5StatusHelper {
    
    private static final String TAG = "X5StatusHelper";
    
    /**
     * 获取X5状态详细信息
     */
    public static String getX5StatusInfo(Context context) {
        StringBuilder sb = new StringBuilder();
        
        try {
            // 基本状态
            boolean canLoadX5 = QbSdk.canLoadX5(context);
            int tbsVersion = QbSdk.getTbsVersion(context);
            boolean isTbsCoreInited = QbSdk.isTbsCoreInited();
            
            sb.append("=== X5 WebView状态 ===\n");
            sb.append("内核是否可用: ").append(canLoadX5 ? "是" : "否").append("\n");
            sb.append("TBS版本: ").append(tbsVersion > 0 ? String.valueOf(tbsVersion) : "未安装").append("\n");
            sb.append("内核是否初始化: ").append(isTbsCoreInited ? "是" : "否").append("\n");
            
            // 详细诊断
            if (!canLoadX5) {
                sb.append("\n=== 问题诊断 ===\n");
                
                if (tbsVersion <= 0) {
                    sb.append("❌ X5内核未下载\n");
                    sb.append("   可能原因：\n");
                    sb.append("   - 首次安装，内核正在下载\n");
                    sb.append("   - 网络连接问题\n");
                    sb.append("   - 下载被中断\n");
                } else if (!isTbsCoreInited) {
                    sb.append("❌ X5内核初始化失败\n");
                    sb.append("   可能原因：\n");
                    sb.append("   - 内核文件损坏\n");
                    sb.append("   - 设备兼容性问题\n");
                    sb.append("   - 应用权限不足\n");
                }
                
                sb.append("\n=== 解决建议 ===\n");
                sb.append("1. 确保网络连接正常\n");
                sb.append("2. 重启应用尝试\n");
                sb.append("3. 清除应用数据后重新安装\n");
                sb.append("4. 检查设备存储空间\n");
                sb.append("5. 考虑使用系统WebView作为备选\n");
            } else {
                sb.append("\n✅ X5内核运行正常\n");
            }
            
        } catch (Exception e) {
            sb.append("获取X5状态失败: ").append(e.getMessage());
            Log.e(TAG, "获取X5状态失败", e);
        }
        
        return sb.toString();
    }
    
    /**
     * 记录X5状态到日志
     */
    public static void logX5Status(Context context) {
        String statusInfo = getX5StatusInfo(context);
        Log.i(TAG, statusInfo);
    }
    
    /**
     * 检查X5是否可用，不可用时返回原因
     */
    public static String checkX5Availability(Context context) {
        if (QbSdk.canLoadX5(context)) {
            return null; // X5可用
        }
        
        int tbsVersion = QbSdk.getTbsVersion(context);
        boolean isTbsCoreInited = QbSdk.isTbsCoreInited();
        
        if (tbsVersion <= 0) {
            return "X5内核未下载，请检查网络连接后重启应用";
        } else if (!isTbsCoreInited) {
            return "X5内核初始化失败，将使用系统WebView";
        } else {
            return "X5内核状态异常，建议重启应用";
        }
    }
}
