package com.iflytek.xiriopenplaformdemo;

import android.os.Environment;
import android.os.SystemClock;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 保存音频
 *
 * @author chcai on 2020/6/28 11:14
 */
class SaveAudio {
    private final String mPrefix;
    SaveAudio(String prefix) {
        mPrefix = prefix;
    }
    /**
     * for test mode
     */
    private List<byte[]> mWriteList = new ArrayList<>();

    void put(byte[] bytes) {
        mWriteList.add(Arrays.copyOf(bytes, bytes.length));
    }

    void clear() {
        mWriteList.clear();
    }

    void save() {
        if (!mWriteList.isEmpty()) {
            File file = new File(Environment.getExternalStorageDirectory(), "test");
            file = new File(file, mPrefix + SystemClock.elapsedRealtime() + ".pcm");
            FileOutputStream fos = null;
            try {
                createFileByDeleteOldFile(file);
                fos = new FileOutputStream(file);
                for (byte[] bytes: mWriteList) {
                    fos.write(bytes);

                }
                fos.flush();
                mWriteList.clear();
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

        }
    }

    /**
     * Create a file if it doesn't exist, otherwise delete old file before creating.
     *
     * @param file The file.
     * @return {@code true}: success<br>{@code false}: fail
     */
    public static boolean createFileByDeleteOldFile(final File file) {
        if (file == null) {
            return false;
        }
        // file exists and unsuccessfully delete then return false
        if (file.exists() && !file.delete()) {
            return false;
        }
        if (!createOrExistsDir(file.getParentFile())) {
            return false;
        }
        try {
            return file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Create a directory if it doesn't exist, otherwise do nothing.
     *
     * @param file The file.
     * @return {@code true}: exists or creates successfully<br>{@code false}: otherwise
     */
    public static boolean createOrExistsDir(final File file) {
        return file != null && (file.exists() ? file.isDirectory() : file.mkdirs());
    }
}
