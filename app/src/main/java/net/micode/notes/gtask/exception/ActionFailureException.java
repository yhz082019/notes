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

package net.micode.notes.gtask.exception;

/**
 * ActionFailureException 表示在执行 GTask 相关操作时发生的失败异常。
 * 例如：创建、更新、删除便签或同步数据时出现的操作失败。
 */
public class ActionFailureException extends RuntimeException {
    private static final long serialVersionUID = 4425249765923293627L;

    /**
     * 构造一个没有详细消息的 ActionFailureException。
     */
    public ActionFailureException() {
        super();
    }

    /**
     * 构造一个带有指定详细消息的 ActionFailureException。
     *
     * @param paramString 异常的详细消息
     */
    public ActionFailureException(String paramString) {
        super(paramString);
    }

    /**
     * 构造一个带有指定详细消息和原因的 ActionFailureException。
     *
     * @param paramString 异常的详细消息
     * @param paramThrowable 异常的原因
     */
    public ActionFailureException(String paramString, Throwable paramThrowable) {
        super(paramString, paramThrowable);
    }
}
