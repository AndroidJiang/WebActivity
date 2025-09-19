package com.iflytek.xiriopenplaformdemo;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.iflytek.xiri.app.Feedback;
import com.iflytek.xiri.scene.ISceneListener;
import com.iflytek.xiri.scene.Scene;
import com.iflytek.xiri.scene.SceneInfo;
import com.tencent.smtt.export.external.TbsCoreSettings;
import com.tencent.smtt.sdk.QbSdk;

import java.util.HashMap;

/**
 * 页面支持全程SDK测试
 *
 * @author chcai on 2019/12/27 17:20
 */
public class DemoActivity extends Activity implements ISceneListener {
    private Scene mScene;
    private Feedback mFeedback;
    private TextView tvQuery;
    private TextView tvExecute;
    private SceneInfo mSceneInfo;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demo);
        mScene = new Scene(this);
        mFeedback = new Feedback(this);
        tvQuery = findViewById(R.id.tv_query);
        tvExecute = findViewById(R.id.tv_execute);
        // 在调用TBS初始化、创建WebView之前进行如下配置
        HashMap map = new HashMap();
        map.put(TbsCoreSettings.TBS_SETTINGS_USE_SPEEDY_CLASSLOADER, true);
        map.put(TbsCoreSettings.TBS_SETTINGS_USE_DEXLOADER_SERVICE, true);
        QbSdk.initTbsSettings(map);
        findViewById(R.id.btn_sub_process).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent("com.iflytek.xiri3.sub");
                startActivity(intent);
            }
        });
        findViewById(R.id.btn_main_process).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DemoActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
//        findViewById(R.id.btn_tts_demo).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(DemoActivity.this, TtsActivity.class);
//                startActivity(intent);
//            }
//        });
        findViewById(R.id.btn_x5web_demo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent intent = new Intent(DemoActivity.this, X5WebActivity_Fixed.class);
//                startActivity(intent);
            }
        });
        findViewById(R.id.btn_system_web_demo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DemoActivity.this, SystemWebActivity.class);
                startActivity(intent);
            }
        });
        findViewById(R.id.btn_agent_web_demo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DemoActivity.this, AgentActivity.class);
                startActivity(intent);
            }
        });
        findViewById(R.id.btn_ax5new_demo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DemoActivity.this, X5NewActivity.class);
                startActivity(intent);
            }
        });


    }

    @Override
    protected void onResume() {
        super.onResume();
        mScene.init(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        mScene.release();
    }
    @Override
    public String onQuery() {
//        String json = "{\n" +
//                "    \"_scene\": \"com.iflytek.xiri2.MyScene\",\n" +
//                "    \"_commands\": {\n" +
//                "        \"close\": [\n" +
//                "            \"6-4\",\"6减4\",\"六减四\",\"6+4\",\"6加4\",\"六加四\"\n" +
//                "        ],\n" +
//                "        \"volCmd\": [\n" +
//                "            \"$P(_VOLUME)\"\n" +
//                "        ],\n" +
//                "        \"playCmd\": [\n" +
//                "            \"$P(_PLAY)\"\n" +
//                "        ],\n" +
//                "        \"episodeCmd\": [\n" +
//                "            \"$P(_EPISODE)\"\n" +
//                "        ],\n" +
//                "        \"3dGame\": [\n" +
//                "            \"^3D游戏\"\n" +
//                "        ],\n" +
//                "        \"game\": [\n" +
//                "            \"游戏\"\n" +
//                "        ],\n" +
//                "        \"openDetails\": [\n" +
//                "            \"^打开详情\"\n" +
//                "        ]\n" +
//                "    }\n" +
//                "}";
        String json = mSceneInfo.toQueryString();
        tvQuery.setText(json);
        return json;
    }

    @Override
    public void onExecute(Intent intent) {
        if (intent == null) {
            return;
        }
        // 场景是否匹配,结合业务定义值
        String sceneName = "com.iflytek.xiri2.MyScene";
        if (!sceneName.equals(intent.getStringExtra("_scene"))) {
            // 场景不匹配
            tvExecute.setText("场景不匹配!");
            return;
        }
        // 关联反馈功能上下文，不调用则反馈无效。
        mFeedback.begin(intent);
        // 获取命令id,注意key为：_command 而不是 _commands
        String commands = intent.getStringExtra("_command");
        if ("close".equals(commands)) {
            //close--> 模糊词（关闭，退出）
            // TODO 处理业务

            mFeedback.feedback("退出", Feedback.SILENCE);
        } else if ("playCmd".equals(commands)) {
            //playCmd--> 预定义命令 $P(_PLAY)
            String action = intent.getStringExtra("_action");
            // TODO 结合 action 判断处理
            if ("PLAY".equals(action)) {
                // TODO 播放指令处理
                // 反馈执行结果(按需)
                mFeedback.feedback("播放xxx", Feedback.SILENCE);
            } else {
                // TODO 继续判断其他指令处理。
            }
        }
        showResult(intent);
    }

    private void showResult(Intent intent) {
        Intent intent1 = new Intent(intent);
        tvExecute.setText(intent1.getAction() + " " + intent.getExtras());
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        System.exit(0);
    }
}
