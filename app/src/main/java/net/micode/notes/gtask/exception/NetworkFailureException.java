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
 * NetworkFailureException 表示在与 GTask 服务器进行网络通信时发生的异常。
 * 例如：网络连接失败、服务器无响应、超时等网络相关问题。
 */
public class NetworkFailureException extends Exception {
    private static final long serialVersionUID = 2107610287180234136L;

    /**
     * 构造一个没有详细消息的 NetworkFailureException。
     */
    public NetworkFailureException() {
        super();
    }

    /**
     * 构造一个带有指定详细消息的 NetworkFailureException。
     *
     * @param paramString 异常的详细消息
     */
    public NetworkFailureException(String paramString) {
        super(paramString);
    }

    /**
     * 构造一个带有指定详细消息和原因的 NetworkFailureException。
     *
     * @param paramString 异常的详细消息
     * @param paramThrowable 异常的原因
     */
    public NetworkFailureException(String paramString, Throwable paramThrowable) {
        super(paramString, paramThrowable);
    }
}
