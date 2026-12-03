package com.ayang.glacier.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * 填充版雪花（品牌标记），按 MIUIX 官方符号的**填充语言**重制。
 *
 * 全项目唯一的雪花：FAB、冻结菜单行、启动器图标、关于页品牌标、磁贴/通知小图标都由它派生。
 * 菜单行与 FAB 用的官方图标是填充字形（实心、无描边），
 * 而原先那版是描边路径（`stroke = 1.9f`、跨满 22dp，R26 起已删除），
 * 放在同一行里会显得"比邻居大一号、且是线稿风格"。
 *
 * 参数取自官方 `miuix-icons-symbol` 的实测值，不是凭感觉：
 * - **笔宽 1.7dp**：官方 weight 330 实测 1.5–1.6dp；雪花全是斜线，同宽度下视觉更细，
 *   故取 1.7dp 做光学补偿（与官方 1.6dp 的波浪/三角并排放时重量相当）。
 * - **外沿直径 19.4dp**：官方符号光学尺寸 16–19dp（`Info` 18.6、`Search` 18.1），
 *   在 24dp 画布上留 2.3dp 呼吸；骨架按原图标 22dp 等比缩到 19.4dp。
 * - **几何**：沿用原图标的 3 条主轴 + 6 组 V 形分枝（分枝与相邻主轴平行，六向对称），
 *   每段笔画按"跑道形"（两端半圆）生成闭合轮廓，所有子路径统一顺时针绕行，
 *   靠 `NonZero` 填充规则自然并集成一个实心字形——这正是字体字形描边填充的做法，
 *   而不是把线稿加粗后手动拼。
 */
val SnowflakeFilledIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "SnowflakeFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        // 笔画 1/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(11.15f, 2.32f)
            lineTo(11.15f, 21.68f)
            curveTo(11.15f, 22.149f, 11.531f, 22.53f, 12f, 22.53f)
            curveTo(12.469f, 22.53f, 12.85f, 22.149f, 12.85f, 21.68f)
            lineTo(12.85f, 21.68f)
            lineTo(12.85f, 2.32f)
            curveTo(12.85f, 1.851f, 12.469f, 1.47f, 12f, 1.47f)
            curveTo(11.531f, 1.47f, 11.15f, 1.851f, 11.15f, 2.32f)
            close()
        }

        // 笔画 2/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(3.189f, 7.896f)
            lineTo(19.962f, 17.576f)
            curveTo(20.368f, 17.811f, 20.888f, 17.671f, 21.123f, 17.265f)
            curveTo(21.357f, 16.858f, 21.218f, 16.338f, 20.811f, 16.104f)
            lineTo(20.811f, 16.104f)
            lineTo(4.038f, 6.424f)
            curveTo(3.632f, 6.189f, 3.112f, 6.329f, 2.877f, 6.735f)
            curveTo(2.643f, 7.142f, 2.782f, 7.662f, 3.189f, 7.896f)
            close()
        }

        // 笔画 3/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(19.962f, 6.424f)
            lineTo(3.189f, 16.104f)
            curveTo(2.782f, 16.338f, 2.643f, 16.858f, 2.877f, 17.265f)
            curveTo(3.112f, 17.671f, 3.632f, 17.811f, 4.038f, 17.576f)
            lineTo(4.038f, 17.576f)
            lineTo(20.811f, 7.896f)
            curveTo(21.218f, 7.662f, 21.357f, 7.142f, 21.123f, 6.735f)
            curveTo(20.888f, 6.329f, 20.368f, 6.189f, 19.962f, 6.424f)
            close()
        }

        // 笔画 4/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(11.575f, 17.336f)
            lineTo(8.987f, 18.832f)
            curveTo(8.581f, 19.067f, 8.442f, 19.587f, 8.677f, 19.993f)
            curveTo(8.912f, 20.4f, 9.432f, 20.539f, 9.838f, 20.304f)
            lineTo(9.838f, 20.304f)
            lineTo(12.425f, 18.808f)
            curveTo(12.832f, 18.573f, 12.971f, 18.053f, 12.736f, 17.647f)
            curveTo(12.501f, 17.24f, 11.981f, 17.101f, 11.575f, 17.336f)
            close()
        }

        // 笔画 5/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(11.575f, 18.808f)
            lineTo(14.162f, 20.304f)
            curveTo(14.568f, 20.539f, 15.088f, 20.4f, 15.323f, 19.993f)
            curveTo(15.558f, 19.587f, 15.419f, 19.067f, 15.013f, 18.832f)
            lineTo(15.013f, 18.832f)
            lineTo(12.425f, 17.336f)
            curveTo(12.019f, 17.101f, 11.499f, 17.24f, 11.264f, 17.647f)
            curveTo(11.029f, 18.053f, 11.168f, 18.573f, 11.575f, 18.808f)
            close()
        }

        // 笔画 6/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(16.412f, 15.036f)
            lineTo(16.412f, 18.028f)
            curveTo(16.412f, 18.497f, 16.793f, 18.878f, 17.262f, 18.878f)
            curveTo(17.732f, 18.878f, 18.112f, 18.497f, 18.112f, 18.028f)
            lineTo(18.112f, 18.028f)
            lineTo(18.112f, 15.036f)
            curveTo(18.112f, 14.567f, 17.732f, 14.186f, 17.262f, 14.186f)
            curveTo(16.793f, 14.186f, 16.412f, 14.567f, 16.412f, 15.036f)
            close()
        }

        // 笔画 7/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(17.688f, 15.772f)
            lineTo(20.275f, 14.276f)
            curveTo(20.681f, 14.041f, 20.82f, 13.521f, 20.585f, 13.115f)
            curveTo(20.35f, 12.708f, 19.831f, 12.569f, 19.424f, 12.804f)
            lineTo(19.424f, 12.804f)
            lineTo(16.837f, 14.3f)
            curveTo(16.431f, 14.535f, 16.292f, 15.055f, 16.527f, 15.461f)
            curveTo(16.762f, 15.868f, 17.281f, 16.007f, 17.688f, 15.772f)
            close()
        }

        // 笔画 8/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(16.837f, 9.7f)
            lineTo(19.424f, 11.196f)
            curveTo(19.831f, 11.431f, 20.35f, 11.292f, 20.585f, 10.885f)
            curveTo(20.82f, 10.479f, 20.681f, 9.959f, 20.275f, 9.724f)
            lineTo(20.275f, 9.724f)
            lineTo(17.688f, 8.228f)
            curveTo(17.281f, 7.993f, 16.762f, 8.132f, 16.527f, 8.539f)
            curveTo(16.292f, 8.945f, 16.431f, 9.465f, 16.837f, 9.7f)
            close()
        }

        // 笔画 9/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(18.112f, 8.964f)
            lineTo(18.112f, 5.972f)
            curveTo(18.112f, 5.503f, 17.732f, 5.122f, 17.262f, 5.122f)
            curveTo(16.793f, 5.122f, 16.412f, 5.503f, 16.412f, 5.972f)
            lineTo(16.412f, 5.972f)
            lineTo(16.412f, 8.964f)
            curveTo(16.412f, 9.433f, 16.793f, 9.814f, 17.262f, 9.814f)
            curveTo(17.732f, 9.814f, 18.112f, 9.433f, 18.112f, 8.964f)
            close()
        }

        // 笔画 10/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.425f, 6.664f)
            lineTo(15.013f, 5.168f)
            curveTo(15.419f, 4.933f, 15.558f, 4.413f, 15.323f, 4.007f)
            curveTo(15.088f, 3.6f, 14.568f, 3.461f, 14.162f, 3.696f)
            lineTo(14.162f, 3.696f)
            lineTo(11.575f, 5.192f)
            curveTo(11.168f, 5.427f, 11.029f, 5.947f, 11.264f, 6.353f)
            curveTo(11.499f, 6.76f, 12.019f, 6.899f, 12.425f, 6.664f)
            close()
        }

        // 笔画 11/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.425f, 5.192f)
            lineTo(9.838f, 3.696f)
            curveTo(9.432f, 3.461f, 8.912f, 3.6f, 8.677f, 4.007f)
            curveTo(8.442f, 4.413f, 8.581f, 4.933f, 8.987f, 5.168f)
            lineTo(8.987f, 5.168f)
            lineTo(11.575f, 6.664f)
            curveTo(11.981f, 6.899f, 12.501f, 6.76f, 12.736f, 6.353f)
            curveTo(12.971f, 5.947f, 12.832f, 5.427f, 12.425f, 5.192f)
            close()
        }

        // 笔画 12/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(7.588f, 8.964f)
            lineTo(7.588f, 5.972f)
            curveTo(7.588f, 5.503f, 7.207f, 5.122f, 6.738f, 5.122f)
            curveTo(6.268f, 5.122f, 5.888f, 5.503f, 5.888f, 5.972f)
            lineTo(5.888f, 5.972f)
            lineTo(5.888f, 8.964f)
            curveTo(5.888f, 9.433f, 6.268f, 9.814f, 6.738f, 9.814f)
            curveTo(7.207f, 9.814f, 7.588f, 9.433f, 7.588f, 8.964f)
            close()
        }

        // 笔画 13/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(6.312f, 8.228f)
            lineTo(3.725f, 9.724f)
            curveTo(3.319f, 9.959f, 3.18f, 10.479f, 3.415f, 10.885f)
            curveTo(3.65f, 11.292f, 4.169f, 11.431f, 4.576f, 11.196f)
            lineTo(4.576f, 11.196f)
            lineTo(7.163f, 9.7f)
            curveTo(7.569f, 9.465f, 7.708f, 8.945f, 7.473f, 8.539f)
            curveTo(7.238f, 8.132f, 6.719f, 7.993f, 6.312f, 8.228f)
            close()
        }

        // 笔画 14/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(7.163f, 14.3f)
            lineTo(4.576f, 12.804f)
            curveTo(4.169f, 12.569f, 3.65f, 12.708f, 3.415f, 13.115f)
            curveTo(3.18f, 13.521f, 3.319f, 14.041f, 3.725f, 14.276f)
            lineTo(3.725f, 14.276f)
            lineTo(6.312f, 15.772f)
            curveTo(6.719f, 16.007f, 7.238f, 15.868f, 7.473f, 15.461f)
            curveTo(7.708f, 15.055f, 7.569f, 14.535f, 7.163f, 14.3f)
            close()
        }

        // 笔画 15/15
        path(fill = SolidColor(Color.Black)) {
            moveTo(5.888f, 15.036f)
            lineTo(5.888f, 18.028f)
            curveTo(5.888f, 18.497f, 6.268f, 18.878f, 6.738f, 18.878f)
            curveTo(7.207f, 18.878f, 7.588f, 18.497f, 7.588f, 18.028f)
            lineTo(7.588f, 18.028f)
            lineTo(7.588f, 15.036f)
            curveTo(7.588f, 14.567f, 7.207f, 14.186f, 6.738f, 14.186f)
            curveTo(6.268f, 14.186f, 5.888f, 14.567f, 5.888f, 15.036f)
            close()
        }
    }.build()
}
