package com.iflytek.xiriopenplaformdemo;

import android.app.Application;

import com.iflytek.xiri3.open.XiriOPManager;
import com.iflytek.xiri3.open.callback.XiriOpCallback;

import org.greenrobot.eventbus.EventBus;

public class XiriHelper {
    private static final XiriHelper INSTANCE = new XiriHelper();
    private XiriHelper() {

    }

    public String getLastMsg() {
        return lastMsg;
    }

    private String lastMsg;
    private XiriOpCallback xiriOpCallback = new XiriOpCallback() {
        @Override
        public void onStatusChanged(int i) {
            String text = "";
            if (i == XiriOpCallback.AUTH_FAILED) {
                text = "授权失败";
            } else if (i == XiriOpCallback.STATUS_CONNECT) {
                text = "已连接";
            } else if (i == XiriOpCallback.STATUS_DISCONNECT) {
                text = "已断开";
            } else if (i == XiriOpCallback.INIT_FAILED) {
                text = "初始化失败";
            } else if (i == XiriOpCallback.AUTH_ING) {
                text = "授权中...";
            } else if (i == XiriOpCallback.AUTH_SUCCESS) {
                text = "授权成功";
            }
            lastMsg = text + ",code=" + i;
            XiriEvent xiriEvent = new XiriEvent();
            xiriEvent.headMsg = text + " apiLevel=" + XiriOPManager.getInstance().getApiLevel();
            EventBus.getDefault().post(xiriEvent);
        }
    };

    public static XiriHelper getInstance() {
        return INSTANCE;
    }


    public void init(Application app, int api) {
        // 替换appid
        if (api == 1) {
            XiriOPManager.getInstance().init(app, "appidone", xiriOpCallback);
        } else if (api == 2) {
            XiriOPManager.getInstance().init2(app, "appidtwo", xiriOpCallback);
        }
    }


}
