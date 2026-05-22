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

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import net.micode.notes.R;
import net.micode.notes.data.Notes;
import net.micode.notes.tool.SketchUtils;

/**
 * 画板Activity
 * 提供手绘草图编辑功能，包括画笔、荧光笔、橡皮擦、颜色选择、粗细调节、撤销/重做等
 */
public class SketchActivity extends Activity implements View.OnClickListener {

    private static final String TAG = "SketchActivity";

    /** Intent Extra: 便签ID */
    public static final String EXTRA_NOTE_ID = "net.micode.notes.note_id";

    /** Intent Extra: 已有草图路径 */
    public static final String EXTRA_SKETCH_PATH = "net.micode.notes.sketch_path";

    /** 请求码：返回草图路径 */
    public static final int REQUEST_CODE_SKETCH = 1001;

    /** Result Extra: 草图文件路径 */
    public static final String RESULT_SKETCH_PATH = "net.micode.notes.result_sketch_path";

    private SketchView mSketchView;

    private ImageView mBtnPen;
    private ImageView mBtnHighlighter;
    private ImageView mBtnEraser;
    private ImageView mBtnColorPicker;
    private ImageView mBtnStrokeSize;
    private ImageView mBtnUndo;
    private ImageView mBtnRedo;
    private ImageView mBtnClear;
    private View mColorPanel;
    private View mSizePanel;
    private SeekBar mSeekBarSize;
    private TextView mTvSizeLabel;
    private TextView mTvSizeValue;

    private long mNoteId;
    private String mExistingSketchPath;

    /** 颜色数组 */
    private static final int[] COLORS = {
            Color.BLACK, Color.RED, 0xFFFF8800, Color.GREEN, Color.BLUE, 0xFF9900CC
    };

    /** 当前颜色索引 */
    private int mCurrentColorIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sketch_activity);

        Intent intent = getIntent();
        mNoteId = intent.getLongExtra(EXTRA_NOTE_ID, 0);
        mExistingSketchPath = intent.getStringExtra(EXTRA_SKETCH_PATH);

        initViews();
        loadExistingSketch();
        updateToolSelection();
    }

    private void initViews() {
        mSketchView = (SketchView) findViewById(R.id.sketch_view);

        // 顶部按钮
        findViewById(R.id.btn_sketch_back).setOnClickListener(this);
        findViewById(R.id.btn_sketch_save).setOnClickListener(this);

        // 工具按钮
        mBtnPen = (ImageView) findViewById(R.id.btn_tool_pen);
        mBtnHighlighter = (ImageView) findViewById(R.id.btn_tool_highlighter);
        mBtnEraser = (ImageView) findViewById(R.id.btn_tool_eraser);
        mBtnColorPicker = (ImageView) findViewById(R.id.btn_color_picker);
        mBtnStrokeSize = (ImageView) findViewById(R.id.btn_stroke_size);
        mBtnUndo = (ImageView) findViewById(R.id.btn_undo);
        mBtnRedo = (ImageView) findViewById(R.id.btn_redo);
        mBtnClear = (ImageView) findViewById(R.id.btn_clear);

        mBtnPen.setOnClickListener(this);
        mBtnHighlighter.setOnClickListener(this);
        mBtnEraser.setOnClickListener(this);
        mBtnColorPicker.setOnClickListener(this);
        mBtnStrokeSize.setOnClickListener(this);
        mBtnUndo.setOnClickListener(this);
        mBtnRedo.setOnClickListener(this);
        mBtnClear.setOnClickListener(this);

        // 颜色面板
        mColorPanel = findViewById(R.id.color_panel);
        findViewById(R.id.color_black).setOnClickListener(this);
        findViewById(R.id.color_red).setOnClickListener(this);
        findViewById(R.id.color_orange).setOnClickListener(this);
        findViewById(R.id.color_green).setOnClickListener(this);
        findViewById(R.id.color_blue).setOnClickListener(this);
        findViewById(R.id.color_purple).setOnClickListener(this);

        // 笔触大小面板
        mSizePanel = findViewById(R.id.size_panel);
        mTvSizeLabel = (TextView) findViewById(R.id.tv_size_label);
        mTvSizeValue = (TextView) findViewById(R.id.tv_size_value);
        mSeekBarSize = (SeekBar) findViewById(R.id.seekbar_size);
        mSeekBarSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                updateSizeFromProgress(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    /**
     * 根据SeekBar进度更新笔触大小
     */
    private void updateSizeFromProgress(int progress) {
        int tool = mSketchView.getTool();
        if (tool == SketchView.TOOL_ERASER) {
            float min = mSketchView.getEraserSizeMin();
            float max = mSketchView.getEraserSizeMax();
            float size = min + (max - min) * progress / 100f;
            mSketchView.setEraserSize(size);
            mTvSizeValue.setText(String.valueOf((int) size));
        } else {
            float min = mSketchView.getPenSizeMin();
            float max = mSketchView.getPenSizeMax();
            float size = min + (max - min) * progress / 100f;
            mSketchView.setPenSize(size);
            mTvSizeValue.setText(String.valueOf((int) size));
        }
    }

    /**
     * 同步SeekBar显示到当前工具的大小
     */
    private void syncSizePanel() {
        int tool = mSketchView.getTool();
        if (tool == SketchView.TOOL_ERASER) {
            mTvSizeLabel.setText(R.string.sketch_eraser);
            float size = mSketchView.getEraserSize();
            float min = mSketchView.getEraserSizeMin();
            float max = mSketchView.getEraserSizeMax();
            int progress = (int) ((size - min) / (max - min) * 100);
            mSeekBarSize.setProgress(progress);
            mTvSizeValue.setText(String.valueOf((int) size));
        } else {
            mTvSizeLabel.setText(R.string.sketch_pen);
            float size = mSketchView.getPenSize();
            float min = mSketchView.getPenSizeMin();
            float max = mSketchView.getPenSizeMax();
            int progress = (int) ((size - min) / (max - min) * 100);
            mSeekBarSize.setProgress(progress);
            mTvSizeValue.setText(String.valueOf((int) size));
        }
    }

    /**
     * 加载已有草图
     */
    private void loadExistingSketch() {
        if (mExistingSketchPath != null && !mExistingSketchPath.isEmpty()) {
            Bitmap bitmap = SketchUtils.loadBitmap(mExistingSketchPath);
            if (bitmap != null) {
                mSketchView.loadFromBitmap(bitmap);
                // 注意：loadFromBitmap 内部保存了引用，这里不能 recycle
            }
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btn_sketch_back) {
            onBackPressed();
        } else if (id == R.id.btn_sketch_save) {
            saveAndReturn();
        } else if (id == R.id.btn_tool_pen) {
            mSketchView.setTool(SketchView.TOOL_PEN);
            updateToolSelection();
        } else if (id == R.id.btn_tool_highlighter) {
            mSketchView.setTool(SketchView.TOOL_HIGHLIGHTER);
            updateToolSelection();
        } else if (id == R.id.btn_tool_eraser) {
            mSketchView.setTool(SketchView.TOOL_ERASER);
            updateToolSelection();
        } else if (id == R.id.btn_color_picker) {
            toggleColorPanel();
        } else if (id == R.id.btn_stroke_size) {
            toggleSizePanel();
        } else if (id == R.id.btn_undo) {
            mSketchView.undo();
        } else if (id == R.id.btn_redo) {
            mSketchView.redo();
        } else if (id == R.id.btn_clear) {
            showClearConfirmDialog();
        } else if (id == R.id.color_black) {
            selectColor(0);
        } else if (id == R.id.color_red) {
            selectColor(1);
        } else if (id == R.id.color_orange) {
            selectColor(2);
        } else if (id == R.id.color_green) {
            selectColor(3);
        } else if (id == R.id.color_blue) {
            selectColor(4);
        } else if (id == R.id.color_purple) {
            selectColor(5);
        }
    }

    /**
     * 更新工具选中状态的视觉反馈
     */
    private void updateToolSelection() {
        int tool = mSketchView.getTool();
        mBtnPen.setSelected(tool == SketchView.TOOL_PEN);
        mBtnHighlighter.setSelected(tool == SketchView.TOOL_HIGHLIGHTER);
        mBtnEraser.setSelected(tool == SketchView.TOOL_ERASER);

        // 撤销/重做按钮灰化
        mBtnUndo.setAlpha(mSketchView.canUndo() ? 1.0f : 0.3f);
        mBtnRedo.setAlpha(mSketchView.canRedo() ? 1.0f : 0.3f);

        // 切换工具时同步大小面板
        if (mSizePanel.getVisibility() == View.VISIBLE) {
            syncSizePanel();
        }
    }

    /**
     * 切换颜色面板显示
     */
    private void toggleColorPanel() {
        if (mColorPanel.getVisibility() == View.VISIBLE) {
            mColorPanel.setVisibility(View.GONE);
        } else {
            mColorPanel.setVisibility(View.VISIBLE);
            mSizePanel.setVisibility(View.GONE);
        }
    }

    /**
     * 选择颜色
     */
    private void selectColor(int colorIndex) {
        mCurrentColorIndex = colorIndex;
        mSketchView.setColor(COLORS[colorIndex]);
        // 如果当前是橡皮擦，切换回画笔
        if (mSketchView.getTool() == SketchView.TOOL_ERASER) {
            mSketchView.setTool(SketchView.TOOL_PEN);
            updateToolSelection();
        }
        // 更新颜色按钮指示
        mBtnColorPicker.getDrawable().setTint(COLORS[colorIndex]);
        mColorPanel.setVisibility(View.GONE);
    }

    /**
     * 切换笔触大小面板显示
     */
    private void toggleSizePanel() {
        if (mSizePanel.getVisibility() == View.VISIBLE) {
            mSizePanel.setVisibility(View.GONE);
        } else {
            mSizePanel.setVisibility(View.VISIBLE);
            syncSizePanel();
        }
    }

    /**
     * 显示清空确认对话框
     */
    private void showClearConfirmDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.sketch_clear)
                .setMessage(R.string.sketch_clear_confirm)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        mSketchView.clearCanvas();
                        updateToolSelection();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /**
     * 保存草图并返回
     */
    private void saveAndReturn() {
        Bitmap bitmap = mSketchView.getBitmap();
        if (bitmap == null) {
            Toast.makeText(this, R.string.sketch_save_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        // 生成保存路径
        String sketchPath = SketchUtils.generateSketchPath(this, mNoteId);
        boolean saved = SketchUtils.saveBitmap(bitmap, sketchPath);

        if (saved) {
            // 删除旧草图文件
            if (mExistingSketchPath != null && !mExistingSketchPath.isEmpty()
                    && !mExistingSketchPath.equals(sketchPath)) {
                SketchUtils.deleteSketch(mExistingSketchPath);
            }

            Intent result = new Intent();
            result.putExtra(RESULT_SKETCH_PATH, sketchPath);
            setResult(RESULT_OK, result);
            finish();
        } else {
            Toast.makeText(this, R.string.sketch_save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (mSketchView.isModified()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.sketch_discard_title)
                    .setMessage(R.string.sketch_discard_message)
                    .setPositiveButton(R.string.sketch_save, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            saveAndReturn();
                        }
                    })
                    .setNeutralButton(R.string.sketch_discard, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            setResult(RESULT_CANCELED);
                            finish();
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } else {
            setResult(RESULT_CANCELED);
            super.onBackPressed();
        }
    }
}
