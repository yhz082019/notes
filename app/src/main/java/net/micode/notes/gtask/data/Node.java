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

package net.micode.notes.gtask.data;

import android.database.Cursor;

import org.json.JSONObject;

/**
 * Node 是一个抽象基类，表示与 GTask 同步相关的数据节点。
 * 它定义了同步操作的基本属性和方法，用于管理 GTask 任务与本地数据之间的同步状态。
 */
public abstract class Node {
    // 不需要同步操作
    public static final int SYNC_ACTION_NONE = 0;

    // 需要在远程服务器上添加数据
    public static final int SYNC_ACTION_ADD_REMOTE = 1;

    // 需要在本地数据库中添加数据
    public static final int SYNC_ACTION_ADD_LOCAL = 2;

    // 需要在远程服务器上删除数据
    public static final int SYNC_ACTION_DEL_REMOTE = 3;

    // 需要在本地数据库中删除数据
    public static final int SYNC_ACTION_DEL_LOCAL = 4;

    // 需要更新远程服务器上的数据
    public static final int SYNC_ACTION_UPDATE_REMOTE = 5;

    // 需要更新本地数据库中的数据
    public static final int SYNC_ACTION_UPDATE_LOCAL = 6;

    // 同步冲突，需要用户解决
    public static final int SYNC_ACTION_UPDATE_CONFLICT = 7;

    // 同步过程中发生错误
    public static final int SYNC_ACTION_ERROR = 8;

    // GTask 的全局 ID
    private String mGid;

    // 节点名称
    private String mName;

    // 最后修改时间
    private long mLastModified;

    // 是否已被删除
    private boolean mDeleted;

    /**
     * 构造函数，初始化节点的属性为默认值。
     */
    public Node() {
        mGid = null;
        mName = "";
        mLastModified = 0;
        mDeleted = false;
    }

    /**
     * 生成创建操作的 JSON 对象。
     *
     * @param actionId 操作类型 ID
     * @return 包含创建操作的 JSON 对象
     */
    public abstract JSONObject getCreateAction(int actionId);

    /**
     * 生成更新操作的 JSON 对象。
     *
     * @param actionId 操作类型 ID
     * @return 包含更新操作的 JSON 对象
     */
    public abstract JSONObject getUpdateAction(int actionId);

    /**
     * 根据远程服务器返回的 JSON 数据设置节点内容。
     *
     * @param js 远程服务器返回的 JSON 对象
     */
    public abstract void setContentByRemoteJSON(JSONObject js);

    /**
     * 根据本地数据库的 JSON 数据设置节点内容。
     *
     * @param js 本地数据库的 JSON 对象
     */
    public abstract void setContentByLocalJSON(JSONObject js);

    /**
     * 将节点内容转换为本地数据库格式的 JSON 对象。
     *
     * @return 本地数据库格式的 JSON 对象
     */
    public abstract JSONObject getLocalJSONFromContent();

    /**
     * 根据数据库游标获取需要执行的同步操作类型。
     *
     * @param c 数据库游标
     * @return 同步操作类型
     */
    public abstract int getSyncAction(Cursor c);

    /** 设置 GTask 的全局 ID */
    public void setGid(String gid) {
        this.mGid = gid;
    }

    /** 设置节点名称 */
    public void setName(String name) {
        this.mName = name;
    }

    /** 设置最后修改时间 */
    public void setLastModified(long lastModified) {
        this.mLastModified = lastModified;
    }

    /** 设置节点是否已被删除 */
    public void setDeleted(boolean deleted) {
        this.mDeleted = deleted;
    }

    /** 获取 GTask 的全局 ID */
    public String getGid() {
        return this.mGid;
    }

    /** 获取节点名称 */
    public String getName() {
        return this.mName;
    }

    /** 获取最后修改时间 */
    public long getLastModified() {
        return this.mLastModified;
    }

    /** 获取节点是否已被删除 */
    public boolean getDeleted() {
        return this.mDeleted;
    }

}
