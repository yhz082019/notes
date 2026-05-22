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

package net.micode.notes.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义绘图View，支持手绘、橡皮擦、荧光笔、撤销/重做等功能。
 * 使用Bitmap离屏缓冲和Path笔画记录实现绘图引擎。
 */
public class SketchView extends View {

    /** 工具类型常量 */
    public static final int TOOL_PEN = 0;
    public static final int TOOL_HIGHLIGHTER = 1;
    public static final int TOOL_ERASER = 2;

    /** 笔触粗细范围（单位：px） */
    private static final float STROKE_MIN = 2f;
    private static final float STROKE_MAX = 60f;
    /** 默认笔触大小 */
    private static final float STROKE_DEFAULT = 8f;
    /** 橡皮擦粗细范围 */
    private static final float ERASER_MIN = 4f;
    private static final float ERASER_MAX = 80f;
    /** 默认橡皮擦大小 */
    private static final float ERASER_DEFAULT = 20f;

    /** 最大撤销步数 */
    private static final int MAX_UNDO_STEPS = 50;

    /** 当前工具 */
    private int mCurrentTool = TOOL_PEN;

    /** 当前颜色 */
    private int mCurrentColor = Color.BLACK;

    /** 当前画笔大小 (px) */
    private float mPenSize = STROKE_DEFAULT;
    /** 当前橡皮擦大小 (px) */
    private float mEraserSize = ERASER_DEFAULT;

    /** 离屏缓冲Bitmap */
    private Bitmap mBufferBitmap;

    /** 缓冲Canvas */
    private Canvas mBufferCanvas;

    /** 笔画历史记录 */
    private List<StrokeRecord> mStrokes = new ArrayList<StrokeRecord>();

    /** 撤销栈 */
    private List<StrokeRecord> mUndoStack = new ArrayList<StrokeRecord>();

    /** 当前正在绘制的Path */
    private Path mCurrentPath;

    /** 当前笔画的Paint */
    private Paint mCurrentPaint;

    /** 上一次触摸的坐标 */
    private float mLastX, mLastY;

    /** 画布背景色 */
    private int mCanvasBgColor = Color.WHITE;

    /** 是否有未保存的修改 */
    private boolean mModified = false;

    /**
     * 笔画记录，保存一次完整笔画的信息
     */
    public static class StrokeRecord {
        public Path path;
        public int color;
        public float strokeWidth;
        public int toolType;
        public int alpha;

        public StrokeRecord(Path path, int color, float strokeWidth, int toolType, int alpha) {
            this.path = path;
            this.color = color;
            this.strokeWidth = strokeWidth;
            this.toolType = toolType;
            this.alpha = alpha;
        }
    }

    public SketchView(Context context) {
        super(context);
        init();
    }

    public SketchView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SketchView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        mCurrentPaint = createPaint(mCurrentColor, getStrokeWidth(), mCurrentTool);
        mCurrentPath = new Path();
    }

    /**
     * 根据工具类型创建Paint
     */
    private Paint createPaint(int color, float strokeWidth, int toolType) {
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);

        switch (toolType) {
            case TOOL_PEN:
                paint.setColor(color);
                paint.setStrokeWidth(strokeWidth);
                paint.setAlpha(255);
                paint.setXfermode(null);
                break;
            case TOOL_HIGHLIGHTER:
                paint.setColor(color);
                paint.setStrokeWidth(strokeWidth * 3);
                paint.setAlpha(80);
                paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_OVER));
                break;
            case TOOL_ERASER:
                paint.setColor(mCanvasBgColor);
                paint.setStrokeWidth(strokeWidth);
                paint.setAlpha(255);
                paint.setXfermode(null);
                break;
        }
        return paint;
    }

    /**
     * 获取当前工具的线宽
     */
    private float getStrokeWidth() {
        if (mCurrentTool == TOOL_ERASER) {
            return mEraserSize;
        }
        return mPenSize;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        createBuffer(w, h);
        // 如果有待加载的草图，在缓冲创建完成后绘制
        if (mPendingLoad && mLoadedBackground != null && !mLoadedBackground.isRecycled()) {
            mPendingLoad = false;
            drawBackgroundToBuffer();
        }
    }

    /**
     * 创建离屏缓冲
     */
    private void createBuffer(int w, int h) {
        if (w <= 0 || h <= 0) return;
        mBufferBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        mBufferCanvas = new Canvas(mBufferBitmap);
        mBufferCanvas.drawColor(mCanvasBgColor);
        // 恢复已加载的背景图（按比例缩放适配当前画布尺寸）
        if (mLoadedBackground != null && !mLoadedBackground.isRecycled()) {
            float scaleX = (float) w / mLoadedBackground.getWidth();
            float scaleY = (float) h / mLoadedBackground.getHeight();
            float scale = Math.min(scaleX, scaleY);
            float dx = (w - mLoadedBackground.getWidth() * scale) / 2f;
            float dy = (h - mLoadedBackground.getHeight() * scale) / 2f;
            android.graphics.Matrix matrix = new android.graphics.Matrix();
            matrix.setScale(scale, scale);
            matrix.postTranslate(dx, dy);
            mBufferCanvas.drawBitmap(mLoadedBackground, matrix, null);
        }
        // 重绘所有已有笔画
        redrawAllStrokes();
    }

    /**
     * 重绘所有笔画到缓冲（包含背景图的完整重绘）
     * 当撤销/重做或笔画数超出上限时，需要完整重建缓冲区内容
     */
    private void redrawAllStrokes() {
        if (mBufferCanvas == null) return;
        // 1. 先用背景色清空画布
        mBufferCanvas.drawColor(mCanvasBgColor);
        // 2. 恢复已加载的草图背景图（关键修复：之前缺少此步骤导致背景图丢失）
        if (mLoadedBackground != null && !mLoadedBackground.isRecycled()) {
            int w = mBufferBitmap.getWidth();
            int h = mBufferBitmap.getHeight();
            float scaleX = (float) w / mLoadedBackground.getWidth();
            float scaleY = (float) h / mLoadedBackground.getHeight();
            float scale = Math.min(scaleX, scaleY);
            float dx = (w - mLoadedBackground.getWidth() * scale) / 2f;
            float dy = (h - mLoadedBackground.getHeight() * scale) / 2f;
            android.graphics.Matrix matrix = new android.graphics.Matrix();
            matrix.setScale(scale, scale);
            matrix.postTranslate(dx, dy);
            mBufferCanvas.drawBitmap(mLoadedBackground, matrix, null);
        }
        // 3. 重绘所有已有笔画
        for (StrokeRecord record : mStrokes) {
            Paint p = createPaint(record.color, record.strokeWidth, record.toolType);
            p.setAlpha(record.alpha);
            mBufferCanvas.drawPath(record.path, p);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mBufferBitmap != null) {
            canvas.drawBitmap(mBufferBitmap, 0, 0, null);
        }
        // 绘制当前正在进行的笔画
        if (mCurrentPath != null && !mCurrentPath.isEmpty()) {
            canvas.drawPath(mCurrentPath, mCurrentPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                touchStart(x, y);
                break;
            case MotionEvent.ACTION_MOVE:
                touchMove(x, y);
                break;
            case MotionEvent.ACTION_UP:
                touchUp();
                break;
        }
        invalidate();
        return true;
    }

    private void touchStart(float x, float y) {
        mCurrentPath = new Path();
        mCurrentPath.moveTo(x, y);
        mLastX = x;
        mLastY = y;

        // 根据当前工具和参数创建Paint
        mCurrentPaint = createPaint(mCurrentColor, getStrokeWidth(), mCurrentTool);
    }

    private void touchMove(float x, float y) {
        if (mCurrentPath == null) return;
        // 使用贝塞尔曲线平滑
        float midX = (mLastX + x) / 2;
        float midY = (mLastY + y) / 2;
        mCurrentPath.quadTo(mLastX, mLastY, midX, midY);
        mLastX = x;
        mLastY = y;
    }

    private void touchUp() {
        if (mCurrentPath == null) return;
        mCurrentPath.lineTo(mLastX, mLastY);

        // 保存笔画记录
        StrokeRecord record = new StrokeRecord(
                mCurrentPath, mCurrentColor, getStrokeWidth(), mCurrentTool,
                mCurrentPaint.getAlpha());
        mStrokes.add(record);

        // 渲染到缓冲
        if (mBufferCanvas != null) {
            mBufferCanvas.drawPath(mCurrentPath, mCurrentPaint);
        }

        // 清空重做栈
        mUndoStack.clear();

        // 限制撤销栈大小
        if (mStrokes.size() > MAX_UNDO_STEPS) {
            mStrokes.remove(0);
            redrawAllStrokes();
        }

        mCurrentPath = new Path();
        mModified = true;
    }

    /**
     * 撤销上一步
     * @return 是否成功撤销
     */
    public boolean undo() {
        if (mStrokes.isEmpty()) return false;
        StrokeRecord record = mStrokes.remove(mStrokes.size() - 1);
        mUndoStack.add(record);
        redrawAllStrokes();
        invalidate();
        mModified = true;
        return true;
    }

    /**
     * 重做上一步
     * @return 是否成功重做
     */
    public boolean redo() {
        if (mUndoStack.isEmpty()) return false;
        StrokeRecord record = mUndoStack.remove(mUndoStack.size() - 1);
        mStrokes.add(record);
        redrawAllStrokes();
        invalidate();
        mModified = true;
        return true;
    }

    /**
     * 清空画布
     */
    public void clearCanvas() {
        mStrokes.clear();
        mUndoStack.clear();
        mLoadedBackground = null;
        if (mBufferCanvas != null) {
            mBufferCanvas.drawColor(mCanvasBgColor);
        }
        mCurrentPath = new Path();
        invalidate();
        mModified = true;
    }

    /**
     * 设置当前工具
     */
    public void setTool(int tool) {
        mCurrentTool = tool;
    }

    public int getTool() {
        return mCurrentTool;
    }

    /**
     * 设置当前颜色
     */
    public void setColor(int color) {
        mCurrentColor = color;
    }

    public int getColor() {
        return mCurrentColor;
    }

    /**
     * 设置画笔大小（2~60 px）
     */
    public void setPenSize(float size) {
        mPenSize = Math.max(STROKE_MIN, Math.min(STROKE_MAX, size));
    }

    public float getPenSize() {
        return mPenSize;
    }

    public float getPenSizeMin() { return STROKE_MIN; }
    public float getPenSizeMax() { return STROKE_MAX; }

    /**
     * 设置橡皮擦大小（4~80 px）
     */
    public void setEraserSize(float size) {
        mEraserSize = Math.max(ERASER_MIN, Math.min(ERASER_MAX, size));
    }

    public float getEraserSize() {
        return mEraserSize;
    }

    public float getEraserSizeMin() { return ERASER_MIN; }
    public float getEraserSizeMax() { return ERASER_MAX; }

    /** @deprecated 兼容旧接口 */
    public void setStrokeLevel(int level) {
        switch (level % 3) {
            case 0: mPenSize = STROKE_MIN; break;
            case 1: mPenSize = STROKE_DEFAULT; break;
            case 2: mPenSize = STROKE_MAX; break;
        }
    }

    /** @deprecated 兼容旧接口 */
    public int getStrokeLevel() {
        if (mPenSize <= STROKE_MIN + 2) return 0;
        if (mPenSize >= STROKE_MAX - 5) return 2;
        return 1;
    }

    /**
     * 是否可以撤销
     */
    public boolean canUndo() {
        return !mStrokes.isEmpty();
    }

    /**
     * 是否可以重做
     */
    public boolean canRedo() {
        return !mUndoStack.isEmpty();
    }

    /**
     * 是否有未保存的修改
     */
    public boolean isModified() {
        return mModified;
    }

    /**
     * 获取画布内容为Bitmap（返回副本，防止外部修改或回收影响内部缓冲）
     * 如果加载过背景图，按背景图原始尺寸输出，保证保存尺寸一致
     */
    public Bitmap getBitmap() {
        if (mBufferBitmap == null) {
            return null;
        }
        // 没有背景图时直接返回当前缓冲
        if (mLoadedBackground == null || mLoadedBackground.isRecycled()) {
            return Bitmap.createBitmap(mBufferBitmap);
        }
        // 有背景图时按原始尺寸输出，将当前缓冲内容缩放绘制到原始尺寸Bitmap
        int origW = mLoadedBackground.getWidth();
        int origH = mLoadedBackground.getHeight();
        Bitmap result = Bitmap.createBitmap(origW, origH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        canvas.drawColor(mCanvasBgColor);
        float scaleX = (float) origW / mBufferBitmap.getWidth();
        float scaleY = (float) origH / mBufferBitmap.getHeight();
        float scale = Math.min(scaleX, scaleY);
        float dx = (origW - mBufferBitmap.getWidth() * scale) / 2f;
        float dy = (origH - mBufferBitmap.getHeight() * scale) / 2f;
        android.graphics.Matrix matrix = new android.graphics.Matrix();
        matrix.setScale(scale, scale);
        matrix.postTranslate(dx, dy);
        canvas.drawBitmap(mBufferBitmap, matrix, null);
        return result;
    }

    /** 已有草图的背景Bitmap（加载时保存，用于resize时恢复） */
    private Bitmap mLoadedBackground;

    /** 标记是否有待加载的草图（在onSizeChanged后处理） */
    private boolean mPendingLoad = false;

    /**
     * 从Bitmap加载已有草图
     */
    public void loadFromBitmap(Bitmap bitmap) {
        if (bitmap == null) return;
        // 先清空
        mStrokes.clear();
        mUndoStack.clear();

        // 保存背景图引用，供createBuffer时恢复
        mLoadedBackground = bitmap;

        if (mBufferBitmap != null) {
            // 缓冲已就绪，直接绘制
            drawBackgroundToBuffer();
        } else {
            // 缓冲尚未创建（View还未完成布局），标记待处理
            mPendingLoad = true;
        }
        mModified = false;
        invalidate();
    }

    /**
     * 将已加载的背景图绘制到当前缓冲
     */
    private void drawBackgroundToBuffer() {
        if (mBufferBitmap == null || mLoadedBackground == null || mLoadedBackground.isRecycled()) {
            return;
        }
        int w = mBufferBitmap.getWidth();
        int h = mBufferBitmap.getHeight();
        mBufferCanvas.drawColor(mCanvasBgColor);
        float scaleX = (float) w / mLoadedBackground.getWidth();
        float scaleY = (float) h / mLoadedBackground.getHeight();
        float scale = Math.min(scaleX, scaleY);
        float dx = (w - mLoadedBackground.getWidth() * scale) / 2f;
        float dy = (h - mLoadedBackground.getHeight() * scale) / 2f;
        android.graphics.Matrix matrix = new android.graphics.Matrix();
        matrix.setScale(scale, scale);
        matrix.postTranslate(dx, dy);
        mBufferCanvas.drawBitmap(mLoadedBackground, matrix, null);
    }

    /**
     * 设置画布背景色
     */
    public void setCanvasBgColor(int color) {
        mCanvasBgColor = color;
    }
}
