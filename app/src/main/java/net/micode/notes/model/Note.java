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
import android.content.ContentProviderOperation;
import android.content.ContentProviderResult;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.OperationApplicationException;
import android.net.Uri;
import android.os.RemoteException;
import android.util.Log;

import net.micode.notes.data.Notes;
import net.micode.notes.data.Notes.CallNote;
import net.micode.notes.data.Notes.DataColumns;
import net.micode.notes.data.Notes.NoteColumns;
import net.micode.notes.data.Notes.SketchNote;
import net.micode.notes.data.Notes.TextNote;

import java.util.ArrayList;


/**
 * Note 类表示一个便签对象，用于管理便签的数据和同步操作。
 * 它封装了便签的元数据（如创建时间、修改时间）和内容数据（文本和通话记录）。
 */
public class Note {
    // 便签差异值，记录被修改的元数据列
    private ContentValues mNoteDiffValues;
    // 便签的内部数据对象，管理文本和通话记录数据
    private NoteData mNoteData;
    private static final String TAG = "Note";
    /**
     * Create a new note id for adding a new note to databases
     */
    public static synchronized long getNewNoteId(Context context, long folderId) {
        // Create a new note in the database
        ContentValues values = new ContentValues();
        long createdTime = System.currentTimeMillis();
        values.put(NoteColumns.CREATED_DATE, createdTime);
        values.put(NoteColumns.MODIFIED_DATE, createdTime);
        values.put(NoteColumns.TYPE, Notes.TYPE_NOTE);
        values.put(NoteColumns.LOCAL_MODIFIED, 1);
        values.put(NoteColumns.PARENT_ID, folderId);
        Uri uri = context.getContentResolver().insert(Notes.CONTENT_NOTE_URI, values);

        long noteId = 0;
        try {
            noteId = Long.valueOf(uri.getPathSegments().get(1));
        } catch (NumberFormatException e) {
            Log.e(TAG, "Get note id error :" + e.toString());
            noteId = 0;
        }
        if (noteId == -1) {
            throw new IllegalStateException("Wrong note id:" + noteId);
        }
        return noteId;
    }

    /**
     * 构造函数，初始化便签的差异值容器和内部数据对象。
     */
    public Note() {
        mNoteDiffValues = new ContentValues();
        mNoteData = new NoteData();
    }

    /**
     * 设置便签的元数据值。
     * 
     * @param key 列名
     * @param value 列值
     */
    public void setNoteValue(String key, String value) {
        mNoteDiffValues.put(key, value);
        mNoteDiffValues.put(NoteColumns.LOCAL_MODIFIED, 1);
        mNoteDiffValues.put(NoteColumns.MODIFIED_DATE, System.currentTimeMillis());
    }

    /**
     * 设置便签的文本数据。
     * 
     * @param key 文本数据的列名
     * @param value 文本数据的列值
     */
    public void setTextData(String key, String value) {
        mNoteData.setTextData(key, value);
    }

    /**
     * 设置便签文本数据的 ID。
     * 
     * @param id 文本数据的 ID
     */
    public void setTextDataId(long id) {
        mNoteData.setTextDataId(id);
    }

    /**
     * 获取便签文本数据的 ID。
     * 
     * @return 文本数据的 ID
     */
    public long getTextDataId() {
        return mNoteData.mTextDataId;
    }

    /**
     * 设置便签通话记录数据的 ID。
     * 
     * @param id 通话记录数据的 ID
     */
    public void setCallDataId(long id) {
        mNoteData.setCallDataId(id);
    }

    /**
     * 设置便签的通话记录数据。
     * 
     * @param key 通话记录数据的列名
     * @param value 通话记录数据的列值
     */
    public void setCallData(String key, String value) {
        mNoteData.setCallData(key, value);
    }

    /**
     * 设置便签草图数据的 ID。
     * 
     * @param id 草图数据的 ID
     */
    public void setSketchDataId(long id) {
        mNoteData.setSketchDataId(id);
    }

    /**
     * 获取便签草图数据的 ID。
     * 
     * @return 草图数据的 ID
     */
    public long getSketchDataId() {
        return mNoteData.mSketchDataId;
    }

    /**
     * 设置便签的草图数据。
     * 
     * @param key 草图数据的列名
     * @param value 草图数据的列值
     */
    public void setSketchData(String key, String value) {
        mNoteData.setSketchData(key, value);
    }

    /**
     * 检查便签是否在本地被修改过。
     * 
     * @return 如果便签的元数据或内容数据有修改，则返回 true
     */
    public boolean isLocalModified() {
        return mNoteDiffValues.size() > 0 || mNoteData.isLocalModified();
    }

    /**
     * 将便签数据同步到数据库。
     * 先更新便签元数据，再将文本数据和通话记录数据推送到 ContentProvider。
     *
     * @param context 上下文
     * @param noteId  便签 ID
     * @return 同步成功返回 true，失败返回 false
     */
    public boolean syncNote(Context context, long noteId) {
        if (noteId <= 0) {
            throw new IllegalArgumentException("Wrong note id:" + noteId);
        }

        if (!isLocalModified()) {
            return true;
        }

        /**
         * In theory, once data changed, the note should be updated on {@link NoteColumns#LOCAL_MODIFIED} and
         * {@link NoteColumns#MODIFIED_DATE}. For data safety, though update note fails, we also update the
         * note data info
         */
        if (context.getContentResolver().update(
                ContentUris.withAppendedId(Notes.CONTENT_NOTE_URI, noteId), mNoteDiffValues, null,
                null) == 0) {
            Log.e(TAG, "Update note error, should not happen");
            // Do not return, fall through
        }
        mNoteDiffValues.clear();

        if (mNoteData.isLocalModified()
                && (mNoteData.pushIntoContentResolver(context, noteId) == null)) {
            return false;
        }

        return true;
    }

    /**
     * NoteData 内部类，用于管理便签的具体数据（文本和通话记录）。
     * 它负责数据的存储和与 ContentProvider 的交互。
     */
    private class NoteData {
        // 文本数据在数据表中的 ID
        private long mTextDataId;

        // 文本数据的差异值，记录被修改的列
        private ContentValues mTextDataValues;

        // 通话记录数据在数据表中的 ID
        private long mCallDataId;

        // 通话记录数据的差异值，记录被修改的列
        private ContentValues mCallDataValues;

        // 草图数据在数据表中的 ID
        private long mSketchDataId;

        // 草图数据的差异值，记录被修改的列
        private ContentValues mSketchDataValues;

        private static final String TAG = "NoteData";

        /**
         * 构造函数，初始化文本数据和通话记录数据的容器。
         */
        public NoteData() {
            mTextDataValues = new ContentValues();
            mCallDataValues = new ContentValues();
            mSketchDataValues = new ContentValues();
            mTextDataId = 0;
            mCallDataId = 0;
            mSketchDataId = 0;
        }

        /**
         * 检查数据是否在本地被修改过。
         * 
         * @return 如果文本数据或通话记录数据有修改，则返回 true
         */
        boolean isLocalModified() {
            return mTextDataValues.size() > 0 || mCallDataValues.size() > 0 || mSketchDataValues.size() > 0;
        }

        /**
         * 设置文本数据的 ID。
         * 
         * @param id 文本数据的 ID，必须大于 0
         */
        void setTextDataId(long id) {
            if(id <= 0) {
                throw new IllegalArgumentException("Text data id should larger than 0");
            }
            mTextDataId = id;
        }

        /**
         * 设置通话记录数据的 ID。
         * 
         * @param id 通话记录数据的 ID，必须大于 0
         */
        void setCallDataId(long id) {
            if (id <= 0) {
                throw new IllegalArgumentException("Call data id should larger than 0");
            }
            mCallDataId = id;
        }

        /**
         * 设置通话记录数据。
         * 
         * @param key 通话记录数据的列名
         * @param value 通话记录数据的列值
         */
        void setCallData(String key, String value) {
            mCallDataValues.put(key, value);
            mNoteDiffValues.put(NoteColumns.LOCAL_MODIFIED, 1);
            mNoteDiffValues.put(NoteColumns.MODIFIED_DATE, System.currentTimeMillis());
        }

        /**
         * 设置草图数据的 ID。
         * 
         * @param id 草图数据的 ID，必须大于 0
         */
        void setSketchDataId(long id) {
            if (id <= 0) {
                throw new IllegalArgumentException("Sketch data id should larger than 0");
            }
            mSketchDataId = id;
        }

        /**
         * 设置草图数据。
         * 
         * @param key 草图数据的列名
         * @param value 草图数据的列值
         */
        void setSketchData(String key, String value) {
            mSketchDataValues.put(key, value);
            mNoteDiffValues.put(NoteColumns.LOCAL_MODIFIED, 1);
            mNoteDiffValues.put(NoteColumns.MODIFIED_DATE, System.currentTimeMillis());
        }

        /**
         * 设置文本数据。
         * 
         * @param key 文本数据的列名
         * @param value 文本数据的列值
         */
        void setTextData(String key, String value) {
            mTextDataValues.put(key, value);
            mNoteDiffValues.put(NoteColumns.LOCAL_MODIFIED, 1);
            mNoteDiffValues.put(NoteColumns.MODIFIED_DATE, System.currentTimeMillis());
        }

        /**
         * 将文本数据和通话记录数据推送到 ContentProvider。
         * 如果数据不存在，则插入新记录；如果已存在，则更新现有记录。
         * 
         * @param context 上下文
         * @param noteId 便签的 ID
         * @return 如果操作成功，返回便签的 URI；否则返回 null
         */
        Uri pushIntoContentResolver(Context context, long noteId) {
            /**
             * Check for safety
             */
            if (noteId <= 0) {
                throw new IllegalArgumentException("Wrong note id:" + noteId);
            }

            ArrayList<ContentProviderOperation> operationList = new ArrayList<ContentProviderOperation>();
            ContentProviderOperation.Builder builder = null;

            if(mTextDataValues.size() > 0) {
                mTextDataValues.put(DataColumns.NOTE_ID, noteId);
                if (mTextDataId == 0) {
                    mTextDataValues.put(DataColumns.MIME_TYPE, TextNote.CONTENT_ITEM_TYPE);
                    Uri uri = context.getContentResolver().insert(Notes.CONTENT_DATA_URI,
                            mTextDataValues);
                    try {
                        setTextDataId(Long.valueOf(uri.getPathSegments().get(1)));
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "Insert new text data fail with noteId" + noteId);
                        mTextDataValues.clear();
                        return null;
                    }
                } else {
                    builder = ContentProviderOperation.newUpdate(ContentUris.withAppendedId(
                            Notes.CONTENT_DATA_URI, mTextDataId));
                    builder.withValues(mTextDataValues);
                    operationList.add(builder.build());
                }
                mTextDataValues.clear();
            }

            if(mCallDataValues.size() > 0) {
                mCallDataValues.put(DataColumns.NOTE_ID, noteId);
                if (mCallDataId == 0) {
                    mCallDataValues.put(DataColumns.MIME_TYPE, CallNote.CONTENT_ITEM_TYPE);
                    Uri uri = context.getContentResolver().insert(Notes.CONTENT_DATA_URI,
                            mCallDataValues);
                    try {
                        setCallDataId(Long.valueOf(uri.getPathSegments().get(1)));
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "Insert new call data fail with noteId" + noteId);
                        mCallDataValues.clear();
                        return null;
                    }
                } else {
                    builder = ContentProviderOperation.newUpdate(ContentUris.withAppendedId(
                            Notes.CONTENT_DATA_URI, mCallDataId));
                    builder.withValues(mCallDataValues);
                    operationList.add(builder.build());
                }
                mCallDataValues.clear();
            }

            if(mSketchDataValues.size() > 0) {
                mSketchDataValues.put(DataColumns.NOTE_ID, noteId);
                if (mSketchDataId == 0) {
                    mSketchDataValues.put(DataColumns.MIME_TYPE, SketchNote.CONTENT_ITEM_TYPE);
                    Uri uri = context.getContentResolver().insert(Notes.CONTENT_DATA_URI,
                            mSketchDataValues);
                    try {
                        setSketchDataId(Long.valueOf(uri.getPathSegments().get(1)));
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "Insert new sketch data fail with noteId" + noteId);
                        mSketchDataValues.clear();
                        return null;
                    }
                } else {
                    builder = ContentProviderOperation.newUpdate(ContentUris.withAppendedId(
                            Notes.CONTENT_DATA_URI, mSketchDataId));
                    builder.withValues(mSketchDataValues);
                    operationList.add(builder.build());
                }
                mSketchDataValues.clear();
            }

            if (operationList.size() > 0) {
                try {
                    ContentProviderResult[] results = context.getContentResolver().applyBatch(
                            Notes.AUTHORITY, operationList);
                    return (results == null || results.length == 0 || results[0] == null) ? null
                            : ContentUris.withAppendedId(Notes.CONTENT_NOTE_URI, noteId);
                } catch (RemoteException e) {
                    Log.e(TAG, String.format("%s: %s", e.toString(), e.getMessage()));
                    return null;
                } catch (OperationApplicationException e) {
                    Log.e(TAG, String.format("%s: %s", e.toString(), e.getMessage()));
                    return null;
                }
            }
            return null;
        }
    }
}
