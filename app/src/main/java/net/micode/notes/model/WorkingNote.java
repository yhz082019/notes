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

package net.micode.notes.model;

import android.appwidget.AppWidgetManager;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.text.TextUtils;
import android.util.Log;

import net.micode.notes.data.Notes;
import net.micode.notes.data.Notes.CallNote;
import net.micode.notes.data.Notes.DataColumns;
import net.micode.notes.data.Notes.DataConstants;
import net.micode.notes.data.Notes.NoteColumns;
import net.micode.notes.data.Notes.SketchNote;
import net.micode.notes.data.Notes.TextNote;
import net.micode.notes.tool.ResourceParser.NoteBgResources;


/**
 * WorkingNote 类表示一个正在编辑的便签，提供了便签的创建、加载、保存和属性设置功能。
 * 它封装了便签的业务逻辑，包括与数据库的交互和 UI 状态的更新。
 */
public class WorkingNote {
    // Note for the working note
    private Note mNote;
    // Note Id
    private long mNoteId;
    // Note content
    private String mContent;
    // Note mode
    private int mMode;

    // 提醒日期
    private long mAlertDate;

    // 最后修改日期
    private long mModifiedDate;

    // 背景颜色 ID
    private int mBgColorId;

    // 桌面小部件 ID
    private int mWidgetId;

    // 桌面小部件类型
    private int mWidgetType;

    // 所属文件夹 ID
    private long mFolderId;

    // 上下文对象
    private Context mContext;

    private static final String TAG = "WorkingNote";

    // 标记是否已删除
    private boolean mIsDeleted;

    // 草图文件路径
    private String mSketchPath;

    // 便签设置变更监听器
    private NoteSettingChangedListener mNoteSettingStatusListener;

    // 查询便签数据表时使用的列投影
    public static final String[] DATA_PROJECTION = new String[] {
            DataColumns.ID,
            DataColumns.CONTENT,
            DataColumns.MIME_TYPE,
            DataColumns.DATA1,
            DataColumns.DATA2,
            DataColumns.DATA3,
            DataColumns.DATA4,
    };

    // 查询便签表时使用的列投影
    public static final String[] NOTE_PROJECTION = new String[] {
            NoteColumns.PARENT_ID,
            NoteColumns.ALERTED_DATE,
            NoteColumns.BG_COLOR_ID,
            NoteColumns.WIDGET_ID,
            NoteColumns.WIDGET_TYPE,
            NoteColumns.MODIFIED_DATE
    };

    // 数据表列索引：ID
    private static final int DATA_ID_COLUMN = 0;

    // 数据表列索引：内容
    private static final int DATA_CONTENT_COLUMN = 1;

    // 数据表列索引：MIME 类型
    private static final int DATA_MIME_TYPE_COLUMN = 2;

    // 数据表列索引：模式（清单模式）
    private static final int DATA_MODE_COLUMN = 3;

    // 便签表列索引：父文件夹 ID
    private static final int NOTE_PARENT_ID_COLUMN = 0;

    // 便签表列索引：提醒日期
    private static final int NOTE_ALERTED_DATE_COLUMN = 1;

    // 便签表列索引：背景颜色 ID
    private static final int NOTE_BG_COLOR_ID_COLUMN = 2;

    // 便签表列索引：小部件 ID
    private static final int NOTE_WIDGET_ID_COLUMN = 3;

    // 便签表列索引：小部件类型
    private static final int NOTE_WIDGET_TYPE_COLUMN = 4;

    // 便签表列索引：修改日期
    private static final int NOTE_MODIFIED_DATE_COLUMN = 5;

    /**
     * 新建便签的构造函数，创建一个空白的便签对象。
     *
     * @param context  上下文
     * @param folderId 便签所属的文件夹 ID
     */
    private WorkingNote(Context context, long folderId) {
        mContext = context;
        mAlertDate = 0;
        mModifiedDate = System.currentTimeMillis();
        mFolderId = folderId;
        mNote = new Note();
        mNoteId = 0;
        mIsDeleted = false;
        mMode = 0;
        mWidgetType = Notes.TYPE_WIDGET_INVALIDE;
    }

    /**
     * 加载已有便签的构造函数，从数据库中读取便签数据。
     *
     * @param context 上下文
     * @param noteId  便签 ID
     * @param folderId 所属文件夹 ID（加载时未使用）
     */
    private WorkingNote(Context context, long noteId, long folderId) {
        mContext = context;
        mNoteId = noteId;
        mFolderId = folderId;
        mIsDeleted = false;
        mNote = new Note();
        loadNote();
    }

    /**
     * 从数据库中加载便签的基本信息（文件夹、背景色、小部件等）。
     */
    private void loadNote() {
        Cursor cursor = mContext.getContentResolver().query(
                ContentUris.withAppendedId(Notes.CONTENT_NOTE_URI, mNoteId), NOTE_PROJECTION, null,
                null, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                mFolderId = cursor.getLong(NOTE_PARENT_ID_COLUMN);
                mBgColorId = cursor.getInt(NOTE_BG_COLOR_ID_COLUMN);
                mWidgetId = cursor.getInt(NOTE_WIDGET_ID_COLUMN);
                mWidgetType = cursor.getInt(NOTE_WIDGET_TYPE_COLUMN);
                mAlertDate = cursor.getLong(NOTE_ALERTED_DATE_COLUMN);
                mModifiedDate = cursor.getLong(NOTE_MODIFIED_DATE_COLUMN);
            }
            cursor.close();
        } else {
            Log.e(TAG, "No note with id:" + mNoteId);
            throw new IllegalArgumentException("Unable to find note with id " + mNoteId);
        }
        loadNoteData();
    }

    /**
     * 从数据库中加载便签的详细数据（文本内容和通话记录）。
     */
    private void loadNoteData() {
        Cursor cursor = mContext.getContentResolver().query(Notes.CONTENT_DATA_URI, DATA_PROJECTION,
                DataColumns.NOTE_ID + "=?", new String[] {
                    String.valueOf(mNoteId)
                }, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    String type = cursor.getString(DATA_MIME_TYPE_COLUMN);
                    if (DataConstants.NOTE.equals(type)) {
                        mContent = cursor.getString(DATA_CONTENT_COLUMN);
                        mMode = cursor.getInt(DATA_MODE_COLUMN);
                        mNote.setTextDataId(cursor.getLong(DATA_ID_COLUMN));
                    } else if (DataConstants.CALL_NOTE.equals(type)) {
                        mNote.setCallDataId(cursor.getLong(DATA_ID_COLUMN));
                    } else if (DataConstants.SKETCH_NOTE.equals(type)) {
                        mSketchPath = cursor.getString(DATA_CONTENT_COLUMN);
                        mNote.setSketchDataId(cursor.getLong(DATA_ID_COLUMN));
                    } else {
                        Log.d(TAG, "Wrong note type with type:" + type);
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
        } else {
            Log.e(TAG, "No data with id:" + mNoteId);
            throw new IllegalArgumentException("Unable to find note's data with id " + mNoteId);
        }
    }

    /**
     * 创建一个空白便签的工厂方法。
     *
     * @param context         上下文
     * @param folderId        所属文件夹 ID
     * @param widgetId        关联的小部件 ID
     * @param widgetType      关联的小部件类型
     * @param defaultBgColorId 默认背景颜色 ID
     * @return 新创建的 WorkingNote 对象
     */
    public static WorkingNote createEmptyNote(Context context, long folderId, int widgetId,
            int widgetType, int defaultBgColorId) {
        WorkingNote note = new WorkingNote(context, folderId);
        note.setBgColorId(defaultBgColorId);
        note.setWidgetId(widgetId);
        note.setWidgetType(widgetType);
        return note;
    }

    /**
     * 从数据库中加载指定 ID 的便签。
     *
     * @param context 上下文
     * @param id      便签 ID
     * @return 加载的 WorkingNote 对象
     */
    public static WorkingNote load(Context context, long id) {
        return new WorkingNote(context, id, 0);
    }

    /**
     * 保存便签到数据库。如果便签不在数据库中，则新建一条记录；否则更新已有记录。
     *
     * @return 保存成功返回 true，否则返回 false
     */
    public synchronized boolean saveNote() {
        if (isWorthSaving()) {
            if (!existInDatabase()) {
                if ((mNoteId = Note.getNewNoteId(mContext, mFolderId)) == 0) {
                    Log.e(TAG, "Create new note fail with id:" + mNoteId);
                    return false;
                }
            }

            mNote.syncNote(mContext, mNoteId);

            /**
             * Update widget content if there exist any widget of this note
             */
            if (mWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID
                    && mWidgetType != Notes.TYPE_WIDGET_INVALIDE
                    && mNoteSettingStatusListener != null) {
                mNoteSettingStatusListener.onWidgetChanged();
            }
            return true;
        } else {
            return false;
        }
    }

    /**
     * 检查便签是否已存在于数据库中。
     *
     * @return 如果便签 ID 大于 0 则返回 true
     */
    public boolean existInDatabase() {
        return mNoteId > 0;
    }

    /**
     * 判断便签是否值得保存。
     * 如果已删除、新建但内容为空、或未修改，则不需要保存。
     *
     * @return 值得保存返回 true，否则返回 false
     */
    private boolean isWorthSaving() {
        if (mIsDeleted) {
            return false;
        }
        // 新便签：有文本内容或有草图时值得保存
        if (!existInDatabase()) {
            return !TextUtils.isEmpty(mContent) || !TextUtils.isEmpty(mSketchPath);
        }
        // 已有便签：有本地修改时值得保存
        return mNote.isLocalModified();
    }

    /**
     * 设置便签设置变更的监听器。
     *
     * @param l 监听器对象
     */
    public void setOnSettingStatusChangedListener(NoteSettingChangedListener l) {
        mNoteSettingStatusListener = l;
    }

    /**
     * 设置便签的提醒日期。
     *
     * @param date 提醒日期的时间戳
     * @param set  是否设置提醒
     */
    public void setAlertDate(long date, boolean set) {
        if (date != mAlertDate) {
            mAlertDate = date;
            mNote.setNoteValue(NoteColumns.ALERTED_DATE, String.valueOf(mAlertDate));
        }
        if (mNoteSettingStatusListener != null) {
            mNoteSettingStatusListener.onClockAlertChanged(date, set);
        }
    }

    /**
     * 标记便签为已删除状态。
     *
     * @param mark true 表示标记为删除，false 表示取消删除
     */
    public void markDeleted(boolean mark) {
        mIsDeleted = mark;
        if (mWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID
                && mWidgetType != Notes.TYPE_WIDGET_INVALIDE && mNoteSettingStatusListener != null) {
                mNoteSettingStatusListener.onWidgetChanged();
        }
    }

    /**
     * 设置便签的背景颜色 ID。
     *
     * @param id 背景颜色 ID
     */
    public void setBgColorId(int id) {
        if (id != mBgColorId) {
            mBgColorId = id;
            if (mNoteSettingStatusListener != null) {
                mNoteSettingStatusListener.onBackgroundColorChanged();
            }
            mNote.setNoteValue(NoteColumns.BG_COLOR_ID, String.valueOf(id));
        }
    }

    /**
     * 设置便签的清单模式。
     *
     * @param mode 清单模式值
     */
    public void setCheckListMode(int mode) {
        if (mMode != mode) {
            if (mNoteSettingStatusListener != null) {
                mNoteSettingStatusListener.onCheckListModeChanged(mMode, mode);
            }
            mMode = mode;
            mNote.setTextData(TextNote.MODE, String.valueOf(mMode));
        }
    }

    /**
     * 设置便签关联的小部件类型。
     *
     * @param type 小部件类型
     */
    public void setWidgetType(int type) {
        if (type != mWidgetType) {
            mWidgetType = type;
            mNote.setNoteValue(NoteColumns.WIDGET_TYPE, String.valueOf(mWidgetType));
        }
    }

    /**
     * 设置便签关联的小部件 ID。
     *
     * @param id 小部件 ID
     */
    public void setWidgetId(int id) {
        if (id != mWidgetId) {
            mWidgetId = id;
            mNote.setNoteValue(NoteColumns.WIDGET_ID, String.valueOf(mWidgetId));
        }
    }

    /**
     * 设置便签的文本内容。
     *
     * @param text 便签的文本内容
     */
    public void setWorkingText(String text) {
        if (!TextUtils.equals(mContent, text)) {
            mContent = text;
            mNote.setTextData(DataColumns.CONTENT, mContent);
        }
    }

    /**
     * 将当前便签转换为通话记录便签。
     *
     * @param phoneNumber 电话号码
     * @param callDate    通话日期时间戳
     */
    public void convertToCallNote(String phoneNumber, long callDate) {
        mNote.setCallData(CallNote.CALL_DATE, String.valueOf(callDate));
        mNote.setCallData(CallNote.PHONE_NUMBER, phoneNumber);
        mNote.setNoteValue(NoteColumns.PARENT_ID, String.valueOf(Notes.ID_CALL_RECORD_FOLDER));
    }

    /**
     * 检查便签是否设置了闹钟提醒。
     *
     * @return 如果设置了提醒则返回 true
     */
    public boolean hasClockAlert() {
        return (mAlertDate > 0 ? true : false);
    }

    /** 获取便签的文本内容 */
    public String getContent() {
        return mContent;
    }

    /** 获取便签的提醒日期 */
    public long getAlertDate() {
        return mAlertDate;
    }

    /** 获取便签的最后修改日期 */
    public long getModifiedDate() {
        return mModifiedDate;
    }

    /** 获取便签背景颜色的资源 ID */
    public int getBgColorResId() {
        return NoteBgResources.getNoteBgResource(mBgColorId);
    }

    /** 获取便签背景颜色的 ID */
    public int getBgColorId() {
        return mBgColorId;
    }

    /** 获取便签标题栏背景颜色的资源 ID */
    public int getTitleBgResId() {
        return NoteBgResources.getNoteTitleBgResource(mBgColorId);
    }

    /** 获取便签的清单模式 */
    public int getCheckListMode() {
        return mMode;
    }

    /** 获取便签的 ID */
    public long getNoteId() {
        return mNoteId;
    }

    /** 获取便签所属的文件夹 ID */
    public long getFolderId() {
        return mFolderId;
    }

    /** 获取便签关联的小部件 ID */
    public int getWidgetId() {
        return mWidgetId;
    }

    /** 获取便签关联的小部件类型 */
    public int getWidgetType() {
        return mWidgetType;
    }

    /** 获取便签的草图文件路径 */
    public String getSketchPath() {
        return mSketchPath;
    }

    /**
     * 设置便签的草图文件路径
     *
     * @param path 草图文件路径
     */
    public void setSketchPath(String path) {
        if (!TextUtils.equals(mSketchPath, path)) {
            mSketchPath = path;
            mNote.setSketchData(DataColumns.CONTENT, mSketchPath);
            mNote.setNoteValue(NoteColumns.HAS_ATTACHMENT, String.valueOf(
                    TextUtils.isEmpty(mSketchPath) ? 0 : 1));
        }
    }

    /** 检查便签是否含有草图附件 */
    public boolean hasSketchAttachment() {
        return !TextUtils.isEmpty(mSketchPath);
    }

    public interface NoteSettingChangedListener {
        /**
         * Called when the background color of current note has just changed
         */
        void onBackgroundColorChanged();

        /**
         * Called when user set clock
         */
        void onClockAlertChanged(long date, boolean set);

        /**
         * Call when user create note from widget
         */
        void onWidgetChanged();

        /**
         * Call when switch between check list mode and normal mode
         * @param oldMode is previous mode before change
         * @param newMode is new mode
         */
        void onCheckListModeChanged(int oldMode, int newMode);
    }
}
