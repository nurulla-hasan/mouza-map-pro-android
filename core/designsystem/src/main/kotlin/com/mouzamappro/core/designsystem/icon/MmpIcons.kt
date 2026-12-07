package com.mouzamappro.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Crisp Lucide-style stroke & brand icons for Mouza Map Pro (`24.dp` grid, `1.85f` rounded stroke).
 */
object MmpIcons {

    val Home: ImageVector by lazy {
        lucideIcon("MmpHome") {
            moveTo(3f, 9.5f)
            lineTo(12f, 3f)
            lineTo(21f, 9.5f)
            lineTo(21f, 19f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
            lineTo(5f, 21f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
            close()

            moveTo(9f, 21f)
            lineTo(9f, 12f)
            lineTo(15f, 12f)
            lineTo(15f, 21f)
        }
    }

    val Users: ImageVector by lazy {
        lucideIcon("MmpUsers") {
            // Primary user head
            moveTo(13f, 7f)
            arcTo(4f, 4f, 0f, true, true, 5f, 7f)
            arcTo(4f, 4f, 0f, true, true, 13f, 7f)
            close()

            // Primary user shoulders
            moveTo(16f, 21f)
            lineTo(16f, 19f)
            arcToRelative(4f, 4f, 0f, false, false, -4f, -4f)
            lineTo(6f, 15f)
            arcToRelative(4f, 4f, 0f, false, false, -4f, 4f)
            lineTo(2f, 21f)

            // Secondary user head arc & shoulder
            moveTo(16f, 3.13f)
            arcToRelative(4f, 4f, 0f, false, true, 0f, 7.75f)
            moveTo(22f, 21f)
            lineTo(22f, 19f)
            arcToRelative(4f, 4f, 0f, false, false, -3f, -3.85f)
        }
    }

    val Compass: ImageVector by lazy {
        lucideIcon("MmpCompass") {
            moveTo(22f, 12f)
            arcTo(10f, 10f, 0f, true, true, 2f, 12f)
            arcTo(10f, 10f, 0f, true, true, 22f, 12f)
            close()

            moveTo(16.24f, 7.76f)
            lineTo(14.12f, 14.12f)
            lineTo(7.76f, 16.24f)
            lineTo(9.88f, 9.88f)
            close()
        }
    }

    val FileText: ImageVector by lazy {
        lucideIcon("MmpFileText") {
            moveTo(15f, 2f)
            lineTo(6f, 2f)
            arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
            lineTo(4f, 20f)
            arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
            lineTo(18f, 22f)
            arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
            lineTo(20f, 7f)
            close()

            moveTo(14f, 2f)
            lineTo(14f, 6f)
            arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
            lineTo(20f, 8f)

            moveTo(10f, 9f)
            lineTo(8f, 9f)
            moveTo(16f, 13f)
            lineTo(8f, 13f)
            moveTo(16f, 17f)
            lineTo(8f, 17f)
        }
    }

    val User: ImageVector by lazy {
        lucideIcon("MmpUser") {
            moveTo(16f, 7f)
            arcTo(4f, 4f, 0f, true, true, 8f, 7f)
            arcTo(4f, 4f, 0f, true, true, 16f, 7f)
            close()

            moveTo(19f, 21f)
            lineTo(19f, 19f)
            arcToRelative(4f, 4f, 0f, false, false, -4f, -4f)
            lineTo(9f, 15f)
            arcToRelative(4f, 4f, 0f, false, false, -4f, 4f)
            lineTo(5f, 21f)
        }
    }

    val Bell: ImageVector by lazy {
        lucideIcon("MmpBell") {
            moveTo(6f, 8f)
            arcToRelative(6f, 6f, 0f, false, true, 12f, 0f)
            curveTo(18f, 15f, 21f, 17f, 21f, 17f)
            lineTo(3f, 17f)
            curveTo(3f, 17f, 6f, 15f, 6f, 8f)

            moveTo(10.3f, 21f)
            arcToRelative(1.94f, 1.94f, 0f, false, false, 3.4f, 0f)
        }
    }

    val Ruler: ImageVector by lazy {
        lucideIcon("MmpRuler") {
            moveTo(21.3f, 15.3f)
            arcToRelative(2.4f, 2.4f, 0f, false, true, 0f, 3.4f)
            lineTo(18.7f, 21.3f)
            arcToRelative(2.4f, 2.4f, 0f, false, true, -3.4f, 0f)
            lineTo(2.7f, 8.7f)
            arcToRelative(2.41f, 2.41f, 0f, false, true, 0f, -3.4f)
            lineTo(5.3f, 2.7f)
            arcToRelative(2.41f, 2.41f, 0f, false, true, 3.4f, 0f)
            close()

            moveTo(14.5f, 12.5f)
            lineTo(16.5f, 10.5f)
            moveTo(11.5f, 9.5f)
            lineTo(13.5f, 7.5f)
            moveTo(8.5f, 6.5f)
            lineTo(10.5f, 4.5f)
            moveTo(17.5f, 15.5f)
            lineTo(19.5f, 13.5f)
        }
    }

    val Layers: ImageVector by lazy {
        lucideIcon("MmpLayers") {
            moveTo(12f, 2f)
            lineTo(2f, 7f)
            lineTo(12f, 12f)
            lineTo(22f, 7f)
            close()

            moveTo(2f, 12f)
            lineTo(12f, 17f)
            lineTo(22f, 12f)

            moveTo(2f, 17f)
            lineTo(12f, 22f)
            lineTo(22f, 17f)
        }
    }

    val MapPinned: ImageVector by lazy {
        lucideIcon("MmpMapPinned") {
            moveTo(18f, 8f)
            curveTo(18f, 12.5f, 12f, 16f, 12f, 16f)
            curveTo(12f, 16f, 6f, 12.5f, 6f, 8f)
            arcToRelative(6f, 6f, 0f, false, true, 12f, 0f)

            moveTo(14f, 8f)
            arcTo(2f, 2f, 0f, true, true, 10f, 8f)
            arcTo(2f, 2f, 0f, true, true, 14f, 8f)
            close()

            moveTo(8.7f, 14f)
            lineTo(5f, 14f)
            curveTo(3.9f, 14f, 3f, 14.9f, 3f, 16f)
            lineTo(2f, 20f)
            curveTo(1.7f, 21.1f, 2.5f, 22f, 3.6f, 22f)
            lineTo(20.4f, 22f)
            curveTo(21.5f, 22f, 22.3f, 21.1f, 22f, 20f)
            lineTo(21f, 16f)
            curveTo(21f, 14.9f, 20.1f, 14f, 19f, 14f)
            lineTo(15.3f, 14f)
        }
    }

    val Grid2x2Plus: ImageVector by lazy {
        lucideIcon("MmpGrid2x2Plus") {
            // Top-left cell
            roundedCell(3f, 3f)
            // Top-right cell
            roundedCell(14f, 3f)
            // Bottom-left cell
            roundedCell(3f, 14f)
            // Plus sign
            moveTo(14f, 17.5f)
            lineTo(21f, 17.5f)
            moveTo(17.5f, 14f)
            lineTo(17.5f, 21f)
        }
    }

    val Scale: ImageVector by lazy {
        lucideIcon("MmpScale") {
            moveTo(12f, 3f)
            lineTo(12f, 21f)
            moveTo(7f, 21f)
            lineTo(17f, 21f)
            moveTo(5f, 7f)
            lineTo(19f, 7f)

            // Left balance pan
            moveTo(2f, 16f)
            lineTo(5f, 8f)
            lineTo(8f, 16f)
            curveTo(7f, 17.3f, 3f, 17.3f, 2f, 16f)
            close()

            // Right balance pan
            moveTo(16f, 16f)
            lineTo(19f, 8f)
            lineTo(22f, 16f)
            curveTo(21f, 17.3f, 17f, 17.3f, 16f, 16f)
            close()
        }
    }

    val ArrowLeftRight: ImageVector by lazy {
        lucideIcon("MmpArrowLeftRight") {
            moveTo(8f, 3f)
            lineTo(4f, 7f)
            lineTo(8f, 11f)
            moveTo(4f, 7f)
            lineTo(20f, 7f)

            moveTo(16f, 21f)
            lineTo(20f, 17f)
            lineTo(16f, 13f)
            moveTo(20f, 17f)
            lineTo(4f, 17f)
        }
    }

    val ArrowUpRight: ImageVector by lazy {
        lucideIcon("MmpArrowUpRight") {
            moveTo(7f, 17f)
            lineTo(17f, 7f)
            moveTo(7f, 7f)
            lineTo(17f, 7f)
            lineTo(17f, 17f)
        }
    }

    val BadgeCheck: ImageVector by lazy {
        lucideIcon("MmpBadgeCheck") {
            moveTo(3.85f, 8.62f)
            arcToRelative(4f, 4f, 0f, false, true, 4.78f, -4.77f)
            arcToRelative(4f, 4f, 0f, false, true, 6.74f, 0f)
            arcToRelative(4f, 4f, 0f, false, true, 4.78f, 4.78f)
            arcToRelative(4f, 4f, 0f, false, true, 0f, 6.74f)
            arcToRelative(4f, 4f, 0f, false, true, -4.77f, 4.78f)
            arcToRelative(4f, 4f, 0f, false, true, -6.75f, 0f)
            arcToRelative(4f, 4f, 0f, false, true, -4.78f, -4.77f)
            arcToRelative(4f, 4f, 0f, false, true, 0f, -6.76f)
            close()

            moveTo(9f, 12f)
            lineTo(11f, 14f)
            lineTo(15f, 10f)
        }
    }

    val StarFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "MmpStarFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.2f,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 2.5f)
                lineTo(14.9f, 8.4f)
                lineTo(21.4f, 9.3f)
                lineTo(16.7f, 13.9f)
                lineTo(17.8f, 20.4f)
                lineTo(12f, 17.3f)
                lineTo(6.2f, 20.4f)
                lineTo(7.3f, 13.9f)
                lineTo(2.6f, 9.3f)
                lineTo(9.1f, 8.4f)
                close()
            }
        }.build()
    }

    val Crown: ImageVector by lazy {
        lucideIcon("MmpCrown") {
            moveTo(3f, 17.5f)
            lineTo(2f, 6.5f)
            lineTo(8f, 11.5f)
            lineTo(12f, 4.5f)
            lineTo(16f, 11.5f)
            lineTo(22f, 6.5f)
            lineTo(21f, 17.5f)
            close()

            moveTo(5f, 20.5f)
            lineTo(19f, 20.5f)
        }
    }

    val Megaphone: ImageVector by lazy {
        lucideIcon("MmpMegaphone") {
            moveTo(3f, 11f)
            lineTo(17f, 5f)
            lineTo(17f, 19f)
            lineTo(3f, 13f)
            close()

            moveTo(11f, 14.5f)
            lineTo(12.5f, 19.5f)
            lineTo(9.5f, 19.5f)
            lineTo(8f, 13.5f)
        }
    }

    val MapPin: ImageVector by lazy {
        lucideIcon("MmpMapPin") {
            moveTo(20f, 10f)
            curveTo(20f, 15f, 12f, 22f, 12f, 22f)
            curveTo(12f, 22f, 4f, 15f, 4f, 10f)
            arcToRelative(8f, 8f, 0f, true, true, 16f, 0f)
            close()

            moveTo(15f, 10f)
            arcTo(3f, 3f, 0f, true, true, 9f, 10f)
            arcTo(3f, 3f, 0f, true, true, 15f, 10f)
            close()
        }
    }

    val Briefcase: ImageVector by lazy {
        lucideIcon("MmpBriefcase") {
            moveTo(4f, 7f)
            lineTo(20f, 7f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
            lineTo(22f, 19f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
            lineTo(4f, 21f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
            lineTo(2f, 9f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
            close()

            moveTo(16f, 7f)
            lineTo(16f, 5f)
            arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
            lineTo(10f, 3f)
            arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
            lineTo(8f, 7f)
        }
    }

    val X: ImageVector by lazy {
        lucideIcon("MmpX") {
            moveTo(18f, 6f)
            lineTo(6f, 18f)
            moveTo(6f, 6f)
            lineTo(18f, 18f)
        }
    }

    val Mail: ImageVector by lazy {
        lucideIcon("MmpMail") {
            moveTo(4f, 4f)
            lineTo(20f, 4f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
            lineTo(22f, 18f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
            lineTo(4f, 20f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
            lineTo(2f, 6f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
            close()

            moveTo(22f, 7f)
            lineTo(13.03f, 12.7f)
            arcToRelative(1.94f, 1.94f, 0f, false, true, -2.06f, 0f)
            lineTo(2f, 7f)
        }
    }

    val KeyRound: ImageVector by lazy {
        lucideIcon("MmpKeyRound") {
            moveTo(2.586f, 17.414f)
            arcTo(2f, 2f, 0f, false, false, 2f, 18.828f)
            lineTo(2f, 21f)
            arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
            lineTo(6f, 22f)
            arcToRelative(1f, 1f, 0f, false, false, 1f, -1f)
            lineTo(7f, 20f)
            arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
            lineTo(9f, 19f)
            arcToRelative(1f, 1f, 0f, false, false, 1f, -1f)
            lineTo(10f, 17f)
            arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
            lineTo(11.172f, 16f)
            arcToRelative(2f, 2f, 0f, false, false, 1.414f, -0.586f)
            lineToRelative(0.814f, -0.814f)
            arcToRelative(6.5f, 6.5f, 0f, true, false, -4f, -4f)
            close()

            moveTo(17.5f, 7.5f)
            arcTo(1f, 1f, 0f, true, true, 15.5f, 7.5f)
            arcTo(1f, 1f, 0f, true, true, 17.5f, 7.5f)
            close()
        }
    }

    val AlertCircle: ImageVector by lazy {
        lucideIcon("MmpAlertCircle") {
            moveTo(22f, 12f)
            arcTo(10f, 10f, 0f, true, true, 2f, 12f)
            arcTo(10f, 10f, 0f, true, true, 22f, 12f)
            close()

            moveTo(12f, 8f)
            lineTo(12f, 12f)
            moveTo(12f, 16f)
            lineTo(12.01f, 16f)
        }
    }

    val RotateCcw: ImageVector by lazy {
        lucideIcon("MmpRotateCcw") {
            moveTo(3f, 12f)
            arcToRelative(9f, 9f, 0f, true, false, 9f, -9f)
            arcToRelative(9.75f, 9.75f, 0f, false, false, -6.74f, 2.74f)
            lineTo(3f, 8f)

            moveTo(3f, 3f)
            lineTo(3f, 8f)
            lineTo(8f, 8f)
        }
    }

    val GoogleG: ImageVector by lazy {
        ImageVector.Builder(
            name = "MmpGoogleG",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color(0xFF4285F4))) {
                moveTo(22.56f, 12.25f)
                curveTo(22.56f, 11.47f, 22.49f, 10.72f, 22.36f, 10f)
                lineTo(12f, 10f)
                lineTo(12f, 14.26f)
                lineTo(17.92f, 14.26f)
                curveTo(17.66f, 15.63f, 16.88f, 16.79f, 15.71f, 17.57f)
                lineTo(15.71f, 20.34f)
                lineTo(19.28f, 20.34f)
                curveTo(21.36f, 18.42f, 22.56f, 15.6f, 22.56f, 12.25f)
                close()
            }
            path(fill = SolidColor(Color(0xFF34A853))) {
                moveTo(12f, 23f)
                curveTo(14.97f, 23f, 17.46f, 22.02f, 19.28f, 20.34f)
                lineTo(15.71f, 17.57f)
                curveTo(14.73f, 18.23f, 13.48f, 18.63f, 12f, 18.63f)
                curveTo(9.14f, 18.63f, 6.71f, 16.7f, 5.84f, 14.1f)
                lineTo(2.18f, 14.1f)
                lineTo(2.18f, 16.94f)
                curveTo(3.99f, 20.53f, 7.7f, 23f, 12f, 23f)
                close()
            }
            path(fill = SolidColor(Color(0xFFFBBC05))) {
                moveTo(5.84f, 14.09f)
                curveTo(5.62f, 13.43f, 5.49f, 12.73f, 5.49f, 12f)
                curveTo(5.49f, 11.27f, 5.62f, 10.57f, 5.84f, 9.91f)
                lineTo(5.84f, 7.07f)
                lineTo(2.18f, 7.07f)
                curveTo(1.43f, 8.55f, 1f, 10.22f, 1f, 12f)
                curveTo(1f, 13.78f, 1.43f, 15.45f, 2.18f, 16.93f)
                lineTo(5.84f, 14.09f)
                close()
            }
            path(fill = SolidColor(Color(0xFFEA4335))) {
                moveTo(12f, 5.38f)
                curveTo(13.62f, 5.38f, 15.06f, 5.94f, 16.21f, 7.02f)
                lineTo(19.36f, 3.87f)
                curveTo(17.45f, 2.09f, 14.97f, 1f, 12f, 1f)
                curveTo(7.7f, 1f, 3.99f, 3.47f, 2.18f, 7.07f)
                lineTo(5.84f, 9.91f)
                curveTo(6.71f, 7.31f, 9.14f, 5.38f, 12f, 5.38f)
                close()
            }
        }.build()
    }

    private fun lucideIcon(
        name: String,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.85f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()

    private fun PathBuilder.roundedCell(x: Float, y: Float) {
        val size = 7f
        val r = 1f
        moveTo(x + r, y)
        lineTo(x + size - r, y)
        arcToRelative(r, r, 0f, false, true, r, r)
        lineTo(x + size, y + size - r)
        arcToRelative(r, r, 0f, false, true, -r, r)
        lineTo(x + r, y + size)
        arcToRelative(r, r, 0f, false, true, -r, -r)
        lineTo(x, y + r)
        arcToRelative(r, r, 0f, false, true, r, -r)
        close()
    }
}
