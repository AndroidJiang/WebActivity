package com.iflytek.xiriopenplaformdemo;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import com.iflytek.xiri3.open.XiriOPManager;
import com.iflytek.xiri3.open.constant.RetCode;
import com.iflytek.xiri3.open.constant.ServiceConstant;
import com.iflytek.xiri3.open.features.env.DeviceDim;
import com.iflytek.xiri3.open.features.env.IEnv;
import com.iflytek.xiri3.open.features.evaluation.EvaParamsHelper;
import com.iflytek.xiri3.open.features.evaluation.IEvaCallback;
import com.iflytek.xiri3.open.features.evaluation.IEvaluation;
import com.iflytek.xiri3.open.features.evaluation.anno.CategoryType;
import com.iflytek.xiri3.open.features.evaluation.anno.LanguageType;
import com.iflytek.xiri3.open.features.evaluation.anno.ResultLevel;
import com.iflytek.xiri3.open.features.input.IInput;
import com.iflytek.xiri3.open.features.semantic.ISemantic;
import com.iflytek.xiri3.open.features.semantic.ISemanticListener;
import com.iflytek.xiri3.open.features.semantic.SemanticEntity;
import com.iflytek.xiri3.open.features.text.IText;
import com.iflytek.xiri3.open.features.text.ITextListener;
import com.iflytek.xiri3.open.features.text.IatListener;
import com.iflytek.xiri3.open.features.text.TextEntity;
import com.iflytek.xiri3.open.features.tts.ITts;
import com.iflytek.xiri3.open.features.tts.ITtsCallback;
import com.iflytek.xiri3.open.features.ui.IFeedback;
import com.iflytek.xiri3.open.features.ui.IUiEvent;
import com.iflytek.xiri3.open.features.ui.IUiEventCallback;
import com.iflytek.xiri3.open.utils.LogX;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 开放平台测试页面(主进程)
 */
public class MainActivity extends Activity implements View.OnClickListener {
    /**
     * 头部显示文本
     */
    private TextView mTvHead;
    /**
     * 头部显示提示信息
     */
    private TextView mTvHeadTip;
    /**
     * 输入参数
     */
    private EditText mEtInput;
    /**
     * 输出结果
     */
    private TextView mTvShow;
    /**
     * 开流式
     */
    private CheckBox mCbIat;

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initView();

    }

    @Override
    protected void onResume() {
        super.onResume();
        EventBus.getDefault().register(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        EventBus.getDefault().unregister(this);
    }

    private void initSdk(int api) {
        //初始化开放平台SDK
        XiriHelper.getInstance().init(this.getApplication(), api);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onXiriEvent(XiriEvent event) {
        if (event.clear) {
            mTvShow.setText("");
        }
        if (!TextUtils.isEmpty(event.headMsg)) {
            mTvHead.setText(event.headMsg);
        }

        if (!TextUtils.isEmpty(event.headTip)) {
            mTvHeadTip.setText(event.headTip);
        }

        if (!TextUtils.isEmpty(event.msg)) {
            mTvShow.append(" " + event.msg);
        }
    }


    private String[] mServiceArray = new String[]{ServiceConstant.SERVICE_VIDEO
            , ISemantic.ALL_SERVICE
            , ServiceConstant.SERVICE_JOKE + "`" + ServiceConstant.SERVICE_MUSICX + "`" +ServiceConstant.SERVICE_WEATHER
            , ServiceConstant.SERVICE_VIDEO + "`" + ServiceConstant.SERVICE_JOKE};
    private String mCurrSelcetService = mServiceArray[0];

    private String[] mLanArr = new String[]{LanguageType.CHINESE_CH, LanguageType.ENGLISH_US};
    private String[] mCateArr = new String[]{CategoryType.READ_CHAPTER, CategoryType.READ_SENTENCE, CategoryType.READ_SYLLABLE, CategoryType.READ_WORD};
    private String[] mRetArr = new String[]{ResultLevel.COMPLETE, ResultLevel.PLAIN};
    private String mCurrLan = mLanArr[0];
    private String mCurrCate = mCateArr[0];
    private String mCurrRet = mRetArr[0];

    String[] asrArr = new String[]{"未处理500ms", "未处理1500ms", "处理500ms", "处理1500ms"};
    int mAsrMode = 0;

    String[] sceneIds = new String[]{"", "gd"};
    String mSceneId = sceneIds[0];

    String[] evaExtArr = new String[]{"", ",ent=see_ch,group=pupil",",ent=see,group=pupil"};
    /**
     * 评测额外参数
     */
    private String mEvaExt = evaExtArr[0];


    private void initView() {
        findViewById(R.id.btn_init).setOnClickListener(this);
        findViewById(R.id.btn_init2).setOnClickListener(this);
        findViewById(R.id.btn_connect).setOnClickListener(this);
        findViewById(R.id.btn_disconnect).setOnClickListener(this);
        findViewById(R.id.btn_un_int).setOnClickListener(this);
        findViewById(R.id.btn_active_text).setOnClickListener(this);
        findViewById(R.id.btn_invalid_text).setOnClickListener(this);
        findViewById(R.id.btn_active_service).setOnClickListener(this);
        findViewById(R.id.btn_invalid_service).setOnClickListener(this);
        findViewById(R.id.btn_eva_create).setOnClickListener(this);
        findViewById(R.id.btn_eva_destroy).setOnClickListener(this);
        findViewById(R.id.btn_tts_start).setOnClickListener(this);
        findViewById(R.id.btn_tts_cancel).setOnClickListener(this);
        findViewById(R.id.btn_eva_close).setOnClickListener(this);
        findViewById(R.id.btn_eva_set).setOnClickListener(this);
        findViewById(R.id.btn_eva_start).setOnClickListener(this);
        findViewById(R.id.btn_eva_txt_update).setOnClickListener(this);
        findViewById(R.id.btn_tts_set_txt).setOnClickListener(this);
        findViewById(R.id.btn_go_trans).setOnClickListener(this);
        findViewById(R.id.btn_go_test).setOnClickListener(this);
        findViewById(R.id.btn_ui_active).setOnClickListener(this);
        findViewById(R.id.btn_tts_params).setOnClickListener(this);
        findViewById(R.id.btn_ui_close).setOnClickListener(this);
        findViewById(R.id.btn_env).setOnClickListener(this);
        findViewById(R.id.btn_env2).setOnClickListener(this);
        findViewById(R.id.btn_env3).setOnClickListener(this);
        findViewById(R.id.btn_env4).setOnClickListener(this);
        findViewById(R.id.btn_feedback_ui).setOnClickListener(this);
        findViewById(R.id.btn_set_parsms).setOnClickListener(this);
        findViewById(R.id.btn_digital_only).setOnClickListener(this);
        findViewById(R.id.btn_all_text).setOnClickListener(this);

        findViewById(R.id.btn_input_text).setOnClickListener(this);

        mTvShow = findViewById(R.id.tv_show);
        mTvHead = findViewById(R.id.text_head);
        mTvHeadTip = findViewById(R.id.text_head_tip);
        mEtInput = findViewById(R.id.et_input);
        mCbIat = findViewById(R.id.cb_iat);

        String lastMsg = XiriHelper.getInstance().getLastMsg();
        if (!TextUtils.isEmpty(lastMsg)) {
            mTvHead.setText(lastMsg);
        }

        //语义服务
        Spinner spinner = findViewById(R.id.spinner_service);
        //将可选内容与ArrayAdapter连接起来
        ArrayAdapter<String> mAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                mServiceArray);
        mAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(mAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                mCurrSelcetService = mServiceArray[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        spinner.setSelection(0);
        // 测评语言
        spinner = findViewById(R.id.spinner_eva1);
        mAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                mLanArr);
        spinner.setAdapter(mAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                mCurrLan = mLanArr[i];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
        spinner.setSelection(0);
        // 测评cate
        spinner = findViewById(R.id.spinner_eva2);
        mAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                mCateArr);
        spinner.setAdapter(mAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                mCurrCate = mCateArr[i];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }

        });
        spinner.setSelection(0);

        spinner = findViewById(R.id.spinner_eva3);
        mAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                mRetArr);
        spinner.setAdapter(mAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                mCurrRet = mRetArr[i];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }

        });

        spinner.setSelection(0);

        spinner = findViewById(R.id.spinner_asr);
        mAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                asrArr);
        spinner.setAdapter(mAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                mAsrMode = i;
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }

        });
        spinner.setSelection(0);

        spinner = findViewById(R.id.spinner_sceneid);
        mAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                sceneIds);
        spinner.setAdapter(mAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                mSceneId = sceneIds[i];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }

        });
        spinner.setSelection(0);

        spinner = findViewById(R.id.spinner_eva4);
        mAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item,
                evaExtArr);
        spinner.setAdapter(mAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                mEvaExt = evaExtArr[i];
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }

        });
        spinner.setSelection(0);
    }

    @Override
    public void onBackPressed() {
        if (TextUtils.isEmpty(mTvShow.getText())) {
            super.onBackPressed();
        } else {
            mTvShow.setText("");
        }
        //断开开放平台SDK
//        XiriOPManager.getInstance().unInit();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onClick(final View v) {
        switch (v.getId()) {
            case R.id.btn_init:
                initSdk(1);
                break;
            case R.id.btn_init2:
                initSdk(2);
                break;
            case R.id.btn_connect:
                XiriOPManager.getInstance().doConnect();
                break;
            case R.id.btn_disconnect:
                //断开开放平台SDK
                XiriOPManager.getInstance().doDisconnect();
                break;
            case R.id.btn_un_int:
                XiriOPManager.getInstance().unInit();
                break;
            case R.id.btn_active_text:
                text(true);
                break;
            case R.id.btn_invalid_text:
                //取消开放识别文本
                text(false);
                break;
            case R.id.btn_digital_only:
                digitalOnly(true);
                break;
            case R.id.btn_all_text:
                digitalOnly(false);
                break;
            case R.id.btn_active_service:
                // 笑话技能
                semantic(true);
                break;
            case R.id.btn_invalid_service:
                semantic(false);
                break;
            case R.id.btn_ui_active:
                IUiEvent uiEvent = XiriOPManager.getInstance().getUiEventMgr();
                if (uiEvent != null) {
                    CheckBox checkBox = findViewById(R.id.cb_ui_intercept);
                    uiEvent.active(checkBox.isChecked(), new IUiEventCallback() {

                        @Override
                        public void onRecordStart() {
                            showResult("onRecordStart");
                        }

                        @Override
                        public void onRecordEnd() {
                            showResult("onRecordEnd");
                        }

                        @Override
                        public void onRecognizeStart() {
                            showResult("onRecognizeStart");
                        }

                        @Override
                        public void onRecognizeEnd() {
                            showResult("onRecognizeEnd");
                        }

                        @Override
                        public void onVolume(int volume) {
                            showResult("onVolume " + volume);
                        }
                    });
                }
                break;
            case R.id.btn_ui_close:
                IUiEvent uiEvent2 = XiriOPManager.getInstance().getUiEventMgr();
                if (uiEvent2 != null) {
                    uiEvent2.invalid();
                }
                break;
            case R.id.btn_tts_cancel:
                ITts tts2 = XiriOPManager.getInstance().getTtsMgr();
                if (tts2 != null) {
                    tts2.cancelSpeak();
                }
                break;
            case R.id.btn_tts_set_txt:
                mEtInput.setText(R.string.eva_test_zh);
                break;
            case R.id.btn_tts_params:
                Map<String, Object> map = new HashMap<>();
                Random r = new Random();
                // 1-100
                map.put("speed", r.nextInt(20) + 40);
                map.put("pitch", r.nextInt(20) + 40);
                map.put("volume", r.nextInt(50) + 50);
                map.put("vcn", "yezi");// 发音人
                map.put("ent", "x2");// 引擎
                map.put("appId", "5ae40fbf");
                JSONObject jsonObject = new JSONObject(map);
                String jsont = jsonObject.toString();
                EditText ett = findViewById(R.id.et_tts_params);
                ett.setText(jsont);
                break;
            case R.id.btn_tts_start:
                ITts tts = XiriOPManager.getInstance().getTtsMgr();
                if (tts == null) {
                    return;
                }
                EditText ett2 = findViewById(R.id.et_tts_params);
                tts.doSpeak("123456", "654321", new ITtsCallback() {
                    @Override
                    public void onSpeakEnd() {
                        showResult("播报完成");
                    }

                    @Override
                    public void onSpeakCancel() {
                        showResult("播报被取消");
                    }

                    @Override
                    public void onSpeakBegin() {
                        showResult("播报开始");
                    }

                    @Override
                    public void onSpeakPaused() {
                        showResult("播报暂停");
                    }

                    @Override
                    public void onSpeakResumed() {
                        showResult("播报恢复");
                    }

                    @Override
                    public void onSpeakProgress(final int i) {
                        showResult("播报进度:" + i);
                    }
                });
                break;

            case R.id.btn_eva_start:
                // 测评
                IEvaluation eva = XiriOPManager.getInstance().getEvaMgr();
                if (eva == null) {
                    return;
                }
                String params = EvaParamsHelper.createParams(mCurrLan, mCurrCate, mCurrRet);
                if (!TextUtils.isEmpty(mEvaExt)) {
                    params += mEvaExt;
                }
                boolean xmlResult = ((CheckBox)findViewById(R.id.cb_xml_result)).isChecked();
                eva.active(mEtInput.getText().toString(), params,xmlResult, new IEvaCallback() {
                    @Override
                    public void onStart() {
                        showResult("测评onStart:");
                    }

                    @Override
                    public void onWrite(int volume) {
//                        showResult("测评onWrite:" + volume);
                        LogX.d("test", "测评onWrite:" + volume);
                    }

                    @Override
                    public void onStop() {
                        showResult("测评onStop:");
                    }

                    @Override
                    public void onEvaluationResult(String json, String xml) {
                        showResult(true,"测评结果json:" + json);
                        showResult("\n测评结果xml:" + xml);
                    }

                    @Override
                    public void onError(int errorCode, String errorMsg) {
                        showHeadTip("测评出错 " + errorCode + "," + errorMsg);
                    }
                });
                break;
            case R.id.btn_eva_txt_update:
                // 测评
                IEvaluation eva2 = XiriOPManager.getInstance().getEvaMgr();
                if (eva2 == null) {
                    return;
                }
                eva2.update(mEtInput.getText().toString());
                break;
            case R.id.btn_eva_set:
                mEtInput.setText(R.string.eva_test);
                break;
            case R.id.btn_eva_close:
                IEvaluation eva3 = XiriOPManager.getInstance().getEvaMgr();
                if (eva3 == null) {
                    return;
                }
                eva3.invalid();
                break;
            case R.id.btn_eva_create:
                 if (XiriOPManager.getInstance().getApiLevel() < 1) {
                     XiriEvent xe = new XiriEvent();
                     xe.headTip = "api不支持创建评测";
                     EventBus.getDefault().post(xe);
                     return;
                 }
                // 创建评测引擎
                IEvaluation eva4 = XiriOPManager.getInstance().getEvaMgr();
                if (eva4 != null) {
                    eva4.create("http://ise-edu.xf-yun.com/msp.do", "");
                }
                break;
            case R.id.btn_eva_destroy:
                if (XiriOPManager.getInstance().getApiLevel() < 1) {
                    XiriEvent xe = new XiriEvent();
                    xe.headTip = "api不支持销毁评测";
                    EventBus.getDefault().post(xe);
                    return;
                }
                // 销毁评测引擎
                IEvaluation eva5 = XiriOPManager.getInstance().getEvaMgr();
                if (eva5 != null) {
                    eva5.destroy();
                }
                break;

            case R.id.btn_go_trans:
                Intent intent = getPackageManager().getLaunchIntentForPackage("com.iflytek.demo2");
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                } else {
                    showHeadTip("please install demo2 app");
                }
                break;
            case R.id.btn_go_test:
                Intent tIntent = new Intent(MainActivity.this, TestActivity.class);
                startActivity(tIntent);
                break;
            case R.id.btn_env:
                // 获取参数 单个
                EditText et = findViewById(R.id.et_env);
                String envParam = et.getText().toString();
                IEnv env = XiriOPManager.getInstance().getEnvMgr();
                if (env != null) {
                    String json = env.obtainEnv(envParam);
                    showResult("input:" + envParam + "\noutput:" + json);
                }
                break;
            case R.id.btn_env2:
                // 获取语音用户
                IEnv env2 = XiriOPManager.getInstance().getEnvMgr();
                if (env2 != null) {
                    boolean json = env2.isRemoteVoiceUser();
                    showResult("\nisRemoteVoiceUser " + json);
                }
                break;
            case R.id.btn_env3:
                // 条件检查
                String envJson = "{\"A\":1}";
                IEnv env3 = XiriOPManager.getInstance().getEnvMgr();
                if (env3 != null) {
                    boolean json = env3.checkUserCondition(envJson);
                    showResult("input:" + envJson + "\noutput:" + json);
                }
                break;
            case R.id.btn_env4:
                // 语音按键一次
                IEnv env4 = XiriOPManager.getInstance().getEnvMgr();
                if (env4 != null) {
                    int input = DeviceDim.RC_OPEN_TYPE;
                    int dim = env4.getDeviceStatus(input);
                    showResult("input:" + input + "\noutput:" + dim);
                }
                break;
            case R.id.btn_feedback_ui:
                IFeedback feedbackMgr = XiriOPManager.getInstance().getFeedbackMgr();
                if (feedbackMgr != null) {
                    CheckBox cb = findViewById(R.id.cb_show);
                    boolean needText = cb.isChecked();
                    cb = findViewById(R.id.cb_tts);
                    boolean needTts = cb.isChecked();
                    feedbackMgr.feedbackUI(mEtInput.getText().toString(), needText, needTts);
                }
                break;
            case R.id.btn_set_parsms:
                CheckBox cbNlp = findViewById(R.id.cb_nlp);
                if (cbNlp.isChecked()) {
                    ISemantic semantic1 = XiriOPManager.getInstance().getSemanticMgr();
                    if (semantic1 != null) {
                        semantic1.updateParams(mSceneId);
                    }
                } else {
                    IText text = XiriOPManager.getInstance().getTextMgr();
                    if (text != null) {
                        text.updateParams(mSceneId);
                    }
                }
                break;
            case R.id.btn_input_text:
                // 文本输入能力
                IInput input = XiriOPManager.getInstance().getInput();
                if (input != null) {
                    input.inputText(mEtInput.getText().toString(), IInput.ACTION_TYPE_DEFAULT);
                }
                break;
            default:
                break;
        }
    }
    private Handler mHandler = new Handler(Looper.getMainLooper());

    private void digitalOnly(boolean only) {
        final IText iText = XiriOPManager.getInstance().getTextMgr();
        //激活开放识别文本
        if (iText != null) {
            iText.updateDigitalOnly(only);
        }
    }


    /**
     * 开放文本
     *
     * @param isActive 是否激活
     */
    public void text(boolean isActive) {
        final IText iText = XiriOPManager.getInstance().getTextMgr();
        //激活开放识别文本
        if (iText != null) {
            if (isActive) {
                IatListener iatListener = null;
                if (mCbIat.isChecked()) {
                    iatListener = new IatListener() {
                        @Override
                        public void onIat(String text) {
                            XiriEvent xiriEvent = new XiriEvent();
                            xiriEvent.msg = "iat:" + text;
                            EventBus.getDefault().post(xiriEvent);
                        }
                    };
                }
                iText.active(new ITextListener() {
                    @Override
                    public void onText(TextEntity entity) {
                        onInterceptText(entity.getText(), entity.getToken(), entity.getVoicePrint());
                    }

                    private void onInterceptText(String text, String token, String voicePrint) {
                        int delay = (mAsrMode % 2 == 0) ? 500 : 1500;
                        Log.d("XiriOPManager", "active:" + text + " delay:" + delay);
                        try {
                            Thread.sleep(delay);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        boolean handle = mAsrMode > 1;

                        if (handle) {
                            IFeedback feedbackMgr = XiriOPManager.getInstance().getFeedbackMgr();
                            if (feedbackMgr != null) {
                                feedbackMgr.feedbackUI("Demo已处理，正在处理业务：" + delay,
                                        true, true);
                            }
                        }
                        // 此处handle 表示是否已处理，若已处理，则语音助手就不处理了
                        iText.feedbackResult(token, handle);

                        XiriEvent xiriEvent = new XiriEvent();
                        xiriEvent.msg = text + "\n声纹：" + voicePrint;
                        EventBus.getDefault().post(xiriEvent);
                    }
                }, iatListener);
            } else {
                iText.invalid();
            }
        }
    }

    private void semantic(boolean isAtive) {
        final ISemantic semantic = XiriOPManager.getInstance().getSemanticMgr();
        if (semantic != null) {
            if (isAtive) {
                IatListener iatListener = null;
                if (mCbIat.isChecked()) {
                    iatListener = new IatListener() {
                        @Override
                        public void onIat(String text) {
                            XiriEvent xiriEvent = new XiriEvent();
                            xiriEvent.msg = "iat:" + text;
                            EventBus.getDefault().post(xiriEvent);
                        }
                    };
                }
                int retCode = semantic.active(mCurrSelcetService, new ISemanticListener() {
                    @Override
                    public void onSemantic(SemanticEntity entity) {
                        onInterceptSemantic(entity.getService(), entity.getResult(), entity.getToken(), entity.getVoicePrint());
                    }

                    private void onInterceptSemantic(String service, String result, String token, String voicePrint) {
                        showResult("service is : " + service + "\n" + "result is : " + result
                                + "\n声纹信息:" + voicePrint);
                        int delay = (mAsrMode % 2 == 0) ? 500 : 1500;
                        Log.d("XiriOPManager", "active:" + service + " delay:" + delay);
                        try {
                            Thread.sleep(delay);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        boolean handle = mAsrMode > 1;
                        if (handle) {
                            IFeedback feedbackMgr = XiriOPManager.getInstance().getFeedbackMgr();
                            if (feedbackMgr != null) {
                                feedbackMgr.feedbackUI("Demo已处理语义:" + service + delay,
                                        true, true);
                            }
                        }
                        semantic.feedbackResult(token, handle);
                    }

                }, iatListener);
                if (retCode != RetCode.SUCCESS) {
                    showHeadTip("激活语义出错：" + retCode);
                }
            } else {
                semantic.invalid();
            }
        }
    }

    private void showResult(final String msg) {
        XiriEvent xiriEvent = new XiriEvent();
        xiriEvent.msg = msg;
        EventBus.getDefault().post(xiriEvent);
    }
    private void showResult(boolean clear, final String msg) {
        XiriEvent xiriEvent = new XiriEvent();
        xiriEvent.msg = msg;
        xiriEvent.clear = clear;
        EventBus.getDefault().post(xiriEvent);
    }

    private void showHeadTip(final String tip) {
        XiriEvent xiriEvent = new XiriEvent();
        xiriEvent.headTip = tip;
        EventBus.getDefault().post(xiriEvent);
    }


}
