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

/**
 * GTaskStringUtils 定义了与 GTask 同步相关的 JSON 字段名称和常量。
 * 用于构建和解析 GTask 服务器的请求和响应数据。
 */
public class GTaskStringUtils {

    // JSON 字段：操作 ID
    public final static String GTASK_JSON_ACTION_ID = "action_id";

    // JSON 字段：操作列表
    public final static String GTASK_JSON_ACTION_LIST = "action_list";

    // JSON 字段：操作类型
    public final static String GTASK_JSON_ACTION_TYPE = "action_type";

    // 操作类型：创建
    public final static String GTASK_JSON_ACTION_TYPE_CREATE = "create";

    // 操作类型：获取全部
    public final static String GTASK_JSON_ACTION_TYPE_GETALL = "get_all";

    // 操作类型：移动
    public final static String GTASK_JSON_ACTION_TYPE_MOVE = "move";

    // 操作类型：更新
    public final static String GTASK_JSON_ACTION_TYPE_UPDATE = "update";

    // JSON 字段：创建者 ID
    public final static String GTASK_JSON_CREATOR_ID = "creator_id";

    // JSON 字段：子实体
    public final static String GTASK_JSON_CHILD_ENTITY = "child_entity";

    // JSON 字段：客户端版本
    public final static String GTASK_JSON_CLIENT_VERSION = "client_version";

    // JSON 字段：完成状态
    public final static String GTASK_JSON_COMPLETED = "completed";

    // JSON 字段：当前列表 ID
    public final static String GTASK_JSON_CURRENT_LIST_ID = "current_list_id";

    // JSON 字段：默认列表 ID
    public final static String GTASK_JSON_DEFAULT_LIST_ID = "default_list_id";

    // JSON 字段：已删除标记
    public final static String GTASK_JSON_DELETED = "deleted";

    // JSON 字段：目标列表
    public final static String GTASK_JSON_DEST_LIST = "dest_list";

    // JSON 字段：目标父节点
    public final static String GTASK_JSON_DEST_PARENT = "dest_parent";

    // JSON 字段：目标父节点类型
    public final static String GTASK_JSON_DEST_PARENT_TYPE = "dest_parent_type";

    // JSON 字段：实体增量
    public final static String GTASK_JSON_ENTITY_DELTA = "entity_delta";

    // JSON 字段：实体类型
    public final static String GTASK_JSON_ENTITY_TYPE = "entity_type";

    // JSON 字段：获取已删除
    public final static String GTASK_JSON_GET_DELETED = "get_deleted";

    // JSON 字段：ID
    public final static String GTASK_JSON_ID = "id";

    // JSON 字段：索引
    public final static String GTASK_JSON_INDEX = "index";

    // JSON 字段：最后修改时间
    public final static String GTASK_JSON_LAST_MODIFIED = "last_modified";

    // JSON 字段：最新同步点
    public final static String GTASK_JSON_LATEST_SYNC_POINT = "latest_sync_point";

    // JSON 字段：列表 ID
    public final static String GTASK_JSON_LIST_ID = "list_id";

    // JSON 字段：列表数组
    public final static String GTASK_JSON_LISTS = "lists";

    // JSON 字段：名称
    public final static String GTASK_JSON_NAME = "name";

    // JSON 字段：新 ID
    public final static String GTASK_JSON_NEW_ID = "new_id";

    // JSON 字段：便签数组
    public final static String GTASK_JSON_NOTES = "notes";

    // JSON 字段：父节点 ID
    public final static String GTASK_JSON_PARENT_ID = "parent_id";

    // JSON 字段：前一个兄弟节点 ID
    public final static String GTASK_JSON_PRIOR_SIBLING_ID = "prior_sibling_id";

    // JSON 字段：结果
    public final static String GTASK_JSON_RESULTS = "results";

    // JSON 字段：源列表
    public final static String GTASK_JSON_SOURCE_LIST = "source_list";

    // JSON 字段：任务数组
    public final static String GTASK_JSON_TASKS = "tasks";

    // JSON 字段：类型
    public final static String GTASK_JSON_TYPE = "type";

    // 类型：组
    public final static String GTASK_JSON_TYPE_GROUP = "GROUP";

    // 类型：任务
    public final static String GTASK_JSON_TYPE_TASK = "TASK";

    // JSON 字段：用户
    public final static String GTASK_JSON_USER = "user";

    // MIUI 文件夹前缀
    public final static String MIUI_FOLDER_PREFFIX = "[MIUI_Notes]";

    // 默认文件夹名称
    public final static String FOLDER_DEFAULT = "Default";

    // 通话记录文件夹名称
    public final static String FOLDER_CALL_NOTE = "Call_Note";

    // 元数据文件夹名称
    public final static String FOLDER_META = "METADATA";

    // 元数据头：GTask ID
    public final static String META_HEAD_GTASK_ID = "meta_gid";

    // 元数据头：便签
    public final static String META_HEAD_NOTE = "meta_note";

    // 元数据头：数据
    public final static String META_HEAD_DATA = "meta_data";

    // 元数据便签名称，用户不应修改或删除
    public final static String META_NOTE_NAME = "[META INFO] DON'T UPDATE AND DELETE";

}
