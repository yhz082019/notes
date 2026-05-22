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

package net.micode.notes.gtask.remote;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

/**
 * GTaskSyncService 是一个后台服务，用于管理与 GTask 服务器的同步操作。
 * 它使用 GTaskASyncTask 异步执行同步任务，并通过广播通知 UI 更新进度。
 */
public class GTaskSyncService extends Service {
    // Intent 中用于标识同步操作类型的键名
    public final static String ACTION_STRING_NAME = "sync_action_type";

    // 开始同步操作
    public final static int ACTION_START_SYNC = 0;

    // 取消同步操作
    public final static int ACTION_CANCEL_SYNC = 1;

    // 无效的操作
    public final static int ACTION_INVALID = 2;

    // 广播名称，用于通知 UI 同步状态变化
    public final static String GTASK_SERVICE_BROADCAST_NAME = "net.micode.notes.gtask.remote.gtask_sync_service";

    // 广播中用于标识是否正在同步的键名
    public final static String GTASK_SERVICE_BROADCAST_IS_SYNCING = "isSyncing";

    // 广播中用于传递同步进度消息的键名
    public final static String GTASK_SERVICE_BROADCAST_PROGRESS_MSG = "progressMsg";

    // 当前正在执行的同步任务
    private static GTaskASyncTask mSyncTask = null;

    // 当前同步进度消息
    private static String mSyncProgress = "";

    /**
     * 开始同步操作。如果当前没有正在执行的同步任务，则创建新的异步任务并启动。
     */
    private void startSync() {
        if (mSyncTask == null) {
            mSyncTask = new GTaskASyncTask(this, new GTaskASyncTask.OnCompleteListener() {
                public void onComplete() {
                    mSyncTask = null;
                    sendBroadcast("");
                    stopSelf();
                }
            });
            sendBroadcast("");
            mSyncTask.execute();
        }
    }

    /**
     * 取消当前正在执行的同步操作。
     */
    private void cancelSync() {
        if (mSyncTask != null) {
            mSyncTask.cancelSync();
        }
    }

    /**
     * Service 创建时的回调，初始化同步任务为 null。
     */
    @Override
    public void onCreate() {
        mSyncTask = null;
    }

    /**
     * Service 启动时的回调，根据 Intent 中的操作类型执行相应的同步操作。
     *
     * @param intent  包含操作类型的 Intent
     * @param flags   启动标志
     * @param startId 启动 ID
     * @return START_STICKY 使服务在内存不足时自动重启
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Bundle bundle = intent.getExtras();
        if (bundle != null && bundle.containsKey(ACTION_STRING_NAME)) {
            switch (bundle.getInt(ACTION_STRING_NAME, ACTION_INVALID)) {
                case ACTION_START_SYNC:
                    startSync();
                    break;
                case ACTION_CANCEL_SYNC:
                    cancelSync();
                    break;
                default:
                    break;
            }
            return START_STICKY;
        }
        return super.onStartCommand(intent, flags, startId);
    }

    /**
     * 系统内存不足时的回调，取消正在执行的同步操作以释放资源。
     */
    @Override
    public void onLowMemory() {
        if (mSyncTask != null) {
            mSyncTask.cancelSync();
        }
    }

    /**
     * 绑定 Service 时的回调，此 Service 不支持绑定，返回 null。
     *
     * @param intent 绑定 Intent
     * @return null，因为此服务不支持绑定
     */
    public IBinder onBind(Intent intent) {
        return null;
    }

    /**
     * 发送广播通知 UI 同步状态和进度。
     *
     * @param msg 进度消息
     */
    public void sendBroadcast(String msg) {
        mSyncProgress = msg;
        Intent intent = new Intent(GTASK_SERVICE_BROADCAST_NAME);
        intent.putExtra(GTASK_SERVICE_BROADCAST_IS_SYNCING, mSyncTask != null);
        intent.putExtra(GTASK_SERVICE_BROADCAST_PROGRESS_MSG, msg);
        sendBroadcast(intent);
    }

    /**
     * 启动 GTask 同步服务。
     *
     * @param activity 用于启动服务的 Activity
     */
    public static void startSync(Activity activity) {
        GTaskManager.getInstance().setActivityContext(activity);
        Intent intent = new Intent(activity, GTaskSyncService.class);
        intent.putExtra(GTaskSyncService.ACTION_STRING_NAME, GTaskSyncService.ACTION_START_SYNC);
        activity.startService(intent);
    }

    /**
     * 取消 GTask 同步服务。
     *
     * @param context 用于取消服务的上下文
     */
    public static void cancelSync(Context context) {
        Intent intent = new Intent(context, GTaskSyncService.class);
        intent.putExtra(GTaskSyncService.ACTION_STRING_NAME, GTaskSyncService.ACTION_CANCEL_SYNC);
        context.startService(intent);
    }

    /** 检查当前是否正在执行同步操作 */
    public static boolean isSyncing() {
        return mSyncTask != null;
    }

    /** 获取当前同步进度消息 */
    public static String getProgressString() {
        return mSyncProgress;
    }
}
