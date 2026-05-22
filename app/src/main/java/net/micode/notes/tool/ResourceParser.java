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
import android.preference.PreferenceManager;

import net.micode.notes.R;
import net.micode.notes.ui.NotesPreferenceActivity;

/**
 * ResourceParser 提供资源解析功能，包括便签背景颜色、字体大小等资源的管理。
 * 支持多种颜色主题和文本大小选项。
 */
public class ResourceParser {

    // 背景颜色：黄色
    public static final int YELLOW           = 0;
    // 背景颜色：蓝色
    public static final int BLUE             = 1;
    // 背景颜色：白色
    public static final int WHITE            = 2;
    // 背景颜色：绿色
    public static final int GREEN            = 3;
    // 背景颜色：红色
    public static final int RED              = 4;

    // 默认背景颜色
    public static final int BG_DEFAULT_COLOR = YELLOW;

    // 文本大小：小
    public static final int TEXT_SMALL       = 0;
    // 文本大小：中
    public static final int TEXT_MEDIUM      = 1;
    // 文本大小：大
    public static final int TEXT_LARGE       = 2;
    // 文本大小：超大
    public static final int TEXT_SUPER       = 3;

    // 默认字体大小
    public static final int BG_DEFAULT_FONT_SIZE = TEXT_MEDIUM;

    /**
     * NoteBgResources 内部类，提供便签编辑界面的背景颜色资源。
     */
    public static class NoteBgResources {
        // 编辑界面背景资源数组
        private final static int [] BG_EDIT_RESOURCES = new int [] {
            R.drawable.edit_yellow,
            R.drawable.edit_blue,
            R.drawable.edit_white,
            R.drawable.edit_green,
            R.drawable.edit_red
        };

        // 编辑界面标题栏背景资源数组
        private final static int [] BG_EDIT_TITLE_RESOURCES = new int [] {
            R.drawable.edit_title_yellow,
            R.drawable.edit_title_blue,
            R.drawable.edit_title_white,
            R.drawable.edit_title_green,
            R.drawable.edit_title_red
        };

        /**
         * 根据颜色 ID 获取便签编辑界面背景资源。
         *
         * @param id 颜色 ID
         * @return 背景资源 ID
         */
        public static int getNoteBgResource(int id) {
            return BG_EDIT_RESOURCES[id];
        }

        /**
         * 根据颜色 ID 获取便签标题栏背景资源。
         *
         * @param id 颜色 ID
         * @return 标题栏背景资源 ID
         */
        public static int getNoteTitleBgResource(int id) {
            return BG_EDIT_TITLE_RESOURCES[id];
        }
    }

    /**
     * 获取默认的背景颜色 ID。
     * 如果用户设置了随机背景色，则返回随机颜色；否则返回默认黄色。
     *
     * @param context 上下文
     * @return 背景颜色 ID
     */
    public static int getDefaultBgId(Context context) {
        if (PreferenceManager.getDefaultSharedPreferences(context).getBoolean(
                NotesPreferenceActivity.PREFERENCE_SET_BG_COLOR_KEY, false)) {
            return (int) (Math.random() * NoteBgResources.BG_EDIT_RESOURCES.length);
        } else {
            return BG_DEFAULT_COLOR;
        }
    }

    /**
     * NoteItemBgResources 内部类，提供便签列表项的背景颜色资源。
     * 根据便签在列表中的位置（首项、中间、末尾、单项）提供不同的背景资源。
     */
    public static class NoteItemBgResources {
        // 列表首项背景资源数组
        private final static int [] BG_FIRST_RESOURCES = new int [] {
            R.drawable.list_yellow_up,
            R.drawable.list_blue_up,
            R.drawable.list_white_up,
            R.drawable.list_green_up,
            R.drawable.list_red_up
        };

        // 列表中间项背景资源数组
        private final static int [] BG_NORMAL_RESOURCES = new int [] {
            R.drawable.list_yellow_middle,
            R.drawable.list_blue_middle,
            R.drawable.list_white_middle,
            R.drawable.list_green_middle,
            R.drawable.list_red_middle
        };

        // 列表末项背景资源数组
        private final static int [] BG_LAST_RESOURCES = new int [] {
            R.drawable.list_yellow_down,
            R.drawable.list_blue_down,
            R.drawable.list_white_down,
            R.drawable.list_green_down,
            R.drawable.list_red_down,
        };

        // 列表单项背景资源数组
        private final static int [] BG_SINGLE_RESOURCES = new int [] {
            R.drawable.list_yellow_single,
            R.drawable.list_blue_single,
            R.drawable.list_white_single,
            R.drawable.list_green_single,
            R.drawable.list_red_single
        };

        /**
         * 根据颜色 ID 获取列表首项背景资源。
         *
         * @param id 颜色 ID
         * @return 背景资源 ID
         */
        public static int getNoteBgFirstRes(int id) {
            return BG_FIRST_RESOURCES[id];
        }

        /**
         * 根据颜色 ID 获取列表末项背景资源。
         *
         * @param id 颜色 ID
         * @return 背景资源 ID
         */
        public static int getNoteBgLastRes(int id) {
            return BG_LAST_RESOURCES[id];
        }

        /**
         * 根据颜色 ID 获取列表单项背景资源。
         *
         * @param id 颜色 ID
         * @return 背景资源 ID
         */
        public static int getNoteBgSingleRes(int id) {
            return BG_SINGLE_RESOURCES[id];
        }

        /**
         * 根据颜色 ID 获取列表中间项背景资源。
         *
         * @param id 颜色 ID
         * @return 背景资源 ID
         */
        public static int getNoteBgNormalRes(int id) {
            return BG_NORMAL_RESOURCES[id];
        }

        /** 获取文件夹背景资源 ID */
        public static int getFolderBgRes() {
            return R.drawable.list_folder;
        }
    }

    /**
     * WidgetBgResources 内部类，提供桌面小部件的背景颜色资源。
     * 支持 2x 和 4x 两种尺寸的小部件背景。
     */
    public static class WidgetBgResources {
        // 2x 小部件背景资源数组
        private final static int [] BG_2X_RESOURCES = new int [] {
            R.drawable.widget_2x_yellow,
            R.drawable.widget_2x_blue,
            R.drawable.widget_2x_white,
            R.drawable.widget_2x_green,
            R.drawable.widget_2x_red,
        };

        /**
         * 根据颜色 ID 获取 2x 小部件背景资源。
         *
         * @param id 颜色 ID
         * @return 背景资源 ID
         */
        public static int getWidget2xBgResource(int id) {
            return BG_2X_RESOURCES[id];
        }

        // 4x 小部件背景资源数组
        private final static int [] BG_4X_RESOURCES = new int [] {
            R.drawable.widget_4x_yellow,
            R.drawable.widget_4x_blue,
            R.drawable.widget_4x_white,
            R.drawable.widget_4x_green,
            R.drawable.widget_4x_red
        };

        /**
         * 根据颜色 ID 获取 4x 小部件背景资源。
         *
         * @param id 颜色 ID
         * @return 背景资源 ID
         */
        public static int getWidget4xBgResource(int id) {
            return BG_4X_RESOURCES[id];
        }
    }

    /**
     * TextAppearanceResources 内部类，提供文本外观样式的资源。
     * 支持四种文本大小：小、中、大、超大。
     */
    public static class TextAppearanceResources {
        // 文本外观样式资源数组
        private final static int [] TEXTAPPEARANCE_RESOURCES = new int [] {
            R.style.TextAppearanceNormal,
            R.style.TextAppearanceMedium,
            R.style.TextAppearanceLarge,
            R.style.TextAppearanceSuper
        };

        public static int getTexAppearanceResource(int id) {
            /**
             * HACKME: Fix bug of store the resource id in shared preference.
             * The id may larger than the length of resources, in this case,
             * return the {@link ResourceParser#BG_DEFAULT_FONT_SIZE}
             */
            if (id >= TEXTAPPEARANCE_RESOURCES.length) {
                return BG_DEFAULT_FONT_SIZE;
            }
            return TEXTAPPEARANCE_RESOURCES[id];
        }

        /** 获取文本外观样式资源的总数 */
        public static int getResourcesSize() {
            return TEXTAPPEARANCE_RESOURCES.length;
        }
    }
}
