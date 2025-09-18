//package com.iflytek.xiriopenplaformdemo;
//
//import android.app.Activity;
//import android.content.Intent;
//import android.os.Bundle;
//import android.speech.tts.TextToSpeech;
//import android.speech.tts.UtteranceProgressListener;
//import android.support.annotation.Nullable;
//import android.view.View;
//import android.widget.AdapterView;
//import android.widget.ArrayAdapter;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.RadioGroup;
//import android.widget.SeekBar;
//import android.widget.Spinner;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Locale;
//
//
///**
// * TTS语音合成演示Activity
// * 实现Android原生TTS功能，支持各种参数配置
// */
//public class TtsActivity extends Activity implements TextToSpeech.OnInitListener {
//
//    private TextToSpeech mTts;
//    private EditText mEtTtsText;
//    private RadioGroup mRgGender;
//    private RadioGroup mRgAgeType;
//    private Spinner mSpinnerEngine;
//    private SeekBar mSbSpeechRate;
//    private SeekBar mSbPitch;
//    private SeekBar mSbVolume;
//    private TextView mTvSpeechRate;
//    private TextView mTvPitch;
//    private TextView mTvVolume;
//    private TextView mTvStatus;
//    private Button mBtnPlay;
//    private Button mBtnStop;
//    private Button mBtnPause;
//
//    private boolean mTtsInitialized = false;
//    private List<TextToSpeech.EngineInfo> mEngineList;
//    private String mCurrentEngine = null;
//
//    @Override
//    protected void onCreate(@Nullable Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_tts);
//
//        initViews();
//        initTts();
//        setupSeekBarListeners();
//        setupButtonListeners();
//    }
//
//    private void initViews() {
//        mEtTtsText = findViewById(R.id.et_tts_text);
//        mRgGender = findViewById(R.id.rg_gender);
//        mRgAgeType = findViewById(R.id.rg_age_type);
//        mSpinnerEngine = findViewById(R.id.spinner_engine);
//        mSbSpeechRate = findViewById(R.id.sb_speech_rate);
//        mSbPitch = findViewById(R.id.sb_pitch);
//        mSbVolume = findViewById(R.id.sb_volume);
//        mTvSpeechRate = findViewById(R.id.tv_speech_rate);
//        mTvPitch = findViewById(R.id.tv_pitch);
//        mTvVolume = findViewById(R.id.tv_volume);
//        mTvStatus = findViewById(R.id.tv_status);
//        mBtnPlay = findViewById(R.id.btn_play);
//        mBtnStop = findViewById(R.id.btn_stop);
//        mBtnPause = findViewById(R.id.btn_pause);
//    }
//
//    private void initTts() {
//        updateStatus("正在初始化TTS引擎...");
//        mTts = new TextToSpeech(this, this);
//    }
//
//    private void setupSeekBarListeners() {
//        // 语速调节
//        mSbSpeechRate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//                float rate = progress / 100.0f;
//                mTvSpeechRate.setText(String.format("%.1fx", rate));
//                if (mTtsInitialized && mTts != null) {
//                    mTts.setSpeechRate(rate);
//                }
//            }
//
//            @Override
//            public void onStartTrackingTouch(SeekBar seekBar) {}
//
//            @Override
//            public void onStopTrackingTouch(SeekBar seekBar) {}
//        });
//
//        // 音调调节
//        mSbPitch.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//                float pitch = progress / 100.0f;
//                mTvPitch.setText(String.format("%.1fx", pitch));
//                if (mTtsInitialized && mTts != null) {
//                    mTts.setPitch(pitch);
//                }
//            }
//
//            @Override
//            public void onStartTrackingTouch(SeekBar seekBar) {}
//
//            @Override
//            public void onStopTrackingTouch(SeekBar seekBar) {}
//        });
//
//        // 音量调节
//        mSbVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//                mTvVolume.setText(progress + "%");
//            }
//
//            @Override
//            public void onStartTrackingTouch(SeekBar seekBar) {}
//
//            @Override
//            public void onStopTrackingTouch(SeekBar seekBar) {}
//        });
//
//        // 初始化显示值
//        mTvSpeechRate.setText("1.0x");
//        mTvPitch.setText("1.0x");
//        mTvVolume.setText("80%");
//    }
//
//    private void setupButtonListeners() {
//        mBtnPlay.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                playTts();
//            }
//        });
//
//        mBtnStop.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                stopTts();
//            }
//        });
//
//        mBtnPause.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                pauseTts();
//            }
//        });
//
//        // 性别选择监听
//        mRgGender.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
//            @Override
//            public void onCheckedChanged(RadioGroup group, int checkedId) {
//                updateVoiceSettings();
//            }
//        });
//
//        // 年龄类型选择监听
//        mRgAgeType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
//            @Override
//            public void onCheckedChanged(RadioGroup group, int checkedId) {
//                updateVoiceSettings();
//            }
//        });
//    }
//
//    @Override
//    public void onInit(int status) {
//        if (status == TextToSpeech.SUCCESS) {
//            mTtsInitialized = true;
//            updateStatus("TTS引擎初始化成功");
//
//            // 设置语言为中文
//            int result = mTts.setLanguage(Locale.CHINESE);
//            if (result == TextToSpeech.LANG_MISSING_DATA ||
//                result == TextToSpeech.LANG_NOT_SUPPORTED) {
//                // 如果不支持中文，尝试英文
//                result = mTts.setLanguage(Locale.ENGLISH);
//                if (result == TextToSpeech.LANG_MISSING_DATA ||
//                    result == TextToSpeech.LANG_NOT_SUPPORTED) {
//                    updateStatus("当前设备不支持TTS功能");
//                    return;
//                } else {
//                    updateStatus("已设置为英文语音");
//                }
//            } else {
//                updateStatus("已设置为中文语音");
//            }
//
//            // 初始化引擎列表
//            initEngineList();
//
//            // 设置初始参数
//            mTts.setSpeechRate(1.0f);
//            mTts.setPitch(1.0f);
//
//            // 设置播放监听
//            mTts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
//                @Override
//                public void onStart(String utteranceId) {
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            updateStatus("正在播放...");
//                            mBtnPlay.setEnabled(false);
//                            mBtnStop.setEnabled(true);
//                            mBtnPause.setEnabled(true);
//                        }
//                    });
//                }
//
//                @Override
//                public void onDone(String utteranceId) {
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            updateStatus("播放完成");
//                            mBtnPlay.setEnabled(true);
//                            mBtnStop.setEnabled(false);
//                            mBtnPause.setEnabled(false);
//                        }
//                    });
//                }
//
//                @Override
//                public void onError(String utteranceId) {
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            updateStatus("播放出错");
//                            mBtnPlay.setEnabled(true);
//                            mBtnStop.setEnabled(false);
//                            mBtnPause.setEnabled(false);
//                        }
//                    });
//                }
//            });
//
//        } else {
//            updateStatus("TTS引擎初始化失败");
//            Toast.makeText(this, "TTS初始化失败，请检查设备TTS设置", Toast.LENGTH_LONG).show();
//        }
//    }
//
//    private void initEngineList() {
//        mEngineList = mTts.getEngines();
//        List<String> engineNames = new ArrayList<>();
//
//        for (TextToSpeech.EngineInfo engine : mEngineList) {
//            engineNames.add(engine.label + " (" + engine.name + ")");
//        }
//
//        if (engineNames.isEmpty()) {
//            engineNames.add("默认引擎");
//        }
//
//        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
//            android.R.layout.simple_spinner_item, engineNames);
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        mSpinnerEngine.setAdapter(adapter);
//
//        mSpinnerEngine.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                if (position < mEngineList.size()) {
//                    switchEngine(mEngineList.get(position).name);
//                }
//            }
//
//            @Override
//            public void onNothingSelected(AdapterView<?> parent) {}
//        });
//    }
//
//    private void switchEngine(String engineName) {
//        if (mCurrentEngine != null && mCurrentEngine.equals(engineName)) {
//            return;
//        }
//
//        mCurrentEngine = engineName;
//        updateStatus("正在切换引擎...");
//
//        if (mTts != null) {
//            mTts.stop();
//            mTts.shutdown();
//        }
//
//        // 重新初始化TTS引擎
//        mTts = new TextToSpeech(this, this, engineName);
//    }
//
//    private void updateVoiceSettings() {
//        if (!mTtsInitialized || mTts == null) {
//            return;
//        }
//
//        boolean isFemale = mRgGender.getCheckedRadioButtonId() == R.id.rb_female;
//        boolean isChild = mRgAgeType.getCheckedRadioButtonId() == R.id.rb_child;
//
//        // 由于API兼容性问题，这里只显示状态更新
//        String voiceType = (isFemale ? "女" : "男") + "声" + (isChild ? "儿童" : "成人") + "语音";
//        updateStatus("已选择: " + voiceType + " (系统将尝试使用最匹配的语音)");
//
//        // 在支持的设备上，系统会自动选择合适的语音
//        // 对于API 19-20，主要依赖系统默认语音设置
//    }
//
//    private void playTts() {
//        if (!mTtsInitialized || mTts == null) {
//            Toast.makeText(this, "TTS引擎未初始化", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        String text = mEtTtsText.getText().toString().trim();
//        if (text.isEmpty()) {
//            Toast.makeText(this, "请输入要朗读的文本", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // 设置音量（通过参数传递）
//        HashMap<String, String> params = new HashMap<>();
//        params.put(TextToSpeech.Engine.KEY_PARAM_VOLUME,
//                  String.valueOf(mSbVolume.getProgress() / 100.0f));
//        params.put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "tts_demo");
//
//        int result = mTts.speak(text, TextToSpeech.QUEUE_FLUSH, params);
//
//        if (result == TextToSpeech.ERROR) {
//            updateStatus("播放失败");
//            Toast.makeText(this, "播放失败", Toast.LENGTH_SHORT).show();
//        }
//    }
//
//    private void stopTts() {
//        if (mTts != null) {
//            mTts.stop();
//            updateStatus("已停止播放");
//            mBtnPlay.setEnabled(true);
//            mBtnStop.setEnabled(false);
//            mBtnPause.setEnabled(false);
//        }
//    }
//
//    private void pauseTts() {
//        // Android TTS没有直接的暂停功能，这里实现停止
//        stopTts();
//        updateStatus("已暂停播放");
//    }
//
//    private void updateStatus(String status) {
//        mTvStatus.setText(status);
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        if (mTts != null) {
//            mTts.stop();
//            mTts.shutdown();
//        }
//    }
//
//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//    }
//}
