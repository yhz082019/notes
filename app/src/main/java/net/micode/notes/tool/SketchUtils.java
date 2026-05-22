/*
 * Copyright (c) 2010-2011, The MiCode Open Source Community (www.micode.net)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.micode.notes.tool;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * 草图文件管理工具类
 * 负责草图的保存、读取、删除以及缩略图生成
 */
public class SketchUtils {

    private static final String TAG = "SketchUtils";

    /** 草图存储子目录名 */
    private static final String SKETCH_DIR = "sketches";

    /** PNG压缩质量（0-100） */
    private static final int PNG_QUALITY = 85;

    /** 缩略图最大宽度 */
    private static final int THUMBNAIL_MAX_WIDTH = 480;

    /** 缩略图最大高度 */
    private static final int THUMBNAIL_MAX_HEIGHT = 400;

    /**
     * 获取草图存储目录
     */
    public static File getSketchDir(Context context) {
        File dir = new File(context.getFilesDir(), SKETCH_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * 生成草图文件路径
     * 格式：/data/data/net.micode.notes/files/sketches/{noteId}_{timestamp}.png
     *
     * @param context 上下文
     * @param noteId  便签ID
     * @return 草图文件路径字符串
     */
    public static String generateSketchPath(Context context, long noteId) {
        File dir = getSketchDir(context);
        String fileName = noteId + "_" + System.currentTimeMillis() + ".png";
        return new File(dir, fileName).getAbsolutePath();
    }

    /**
     * 保存Bitmap为PNG文件
     *
     * @param bitmap   要保存的Bitmap
     * @param filePath 文件路径
     * @return 保存成功返回true
     */
    public static boolean saveBitmap(Bitmap bitmap, String filePath) {
        if (bitmap == null || filePath == null) {
            return false;
        }

        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, fos);
            fos.flush();
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Save bitmap failed: " + e.getMessage());
            return false;
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    // ignore
                }
            }
        }
    }

    /**
     * 从文件路径加载Bitmap
     *
     * @param filePath 文件路径
     * @return 加载的Bitmap，失败返回null
     */
    public static Bitmap loadBitmap(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return null;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            Log.w(TAG, "Sketch file not found: " + filePath);
            return null;
        }

        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            return BitmapFactory.decodeStream(fis);
        } catch (IOException e) {
            Log.e(TAG, "Load bitmap failed: " + e.getMessage());
            return null;
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    // ignore
                }
            }
        }
    }

    /**
     * 加载缩略图（降低分辨率以节省内存）
     *
     * @param filePath 文件路径
     * @return 缩略图Bitmap，失败返回null
     */
    public static Bitmap loadThumbnail(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return null;
        }

        // 先获取图片尺寸
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(filePath, options);

        if (options.outWidth <= 0 || options.outHeight <= 0) {
            return null;
        }

        // 计算采样率
        options.inSampleSize = calculateInSampleSize(options, THUMBNAIL_MAX_WIDTH, THUMBNAIL_MAX_HEIGHT);
        options.inJustDecodeBounds = false;
        options.inPreferredConfig = Bitmap.Config.RGB_565;

        return BitmapFactory.decodeFile(filePath, options);
    }

    /**
     * 计算Bitmap采样率
     */
    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    /**
     * 删除草图文件
     *
     * @param filePath 文件路径
     * @return 删除成功返回true
     */
    public static boolean deleteSketch(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }

        File file = new File(filePath);
        if (file.exists()) {
            return file.delete();
        }
        return false;
    }

    /**
     * 检查草图文件是否存在
     *
     * @param filePath 文件路径
     * @return 文件存在返回true
     */
    public static boolean sketchExists(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        return new File(filePath).exists();
    }
}
