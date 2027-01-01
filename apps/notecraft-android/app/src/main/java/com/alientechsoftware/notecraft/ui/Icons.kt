package com.alientechsoftware.notecraft.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * The app's icons. Every shape comes from the original NoteCraft desktop app
 * (`crates/ui-egui`: its Fluent UI / NoteCraft SVG assets, `icons.rs` and `ribbon_icons.rs`),
 * mapped in [OrigIcons]. Settings is the only Android-only icon, because the desktop app has
 * no gear: its settings live in File > Options.
 */
object NoteIcons {
    private fun stroked(name: String, vararg paths: String, mirror: Boolean = false): ImageVector {
        val b = ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = mirror)
        for (d in paths) {
            b.addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return b.build()
    }

    val Back by lazy { OrigIcons.MarkBack }
    val Forward by lazy { OrigIcons.MarkForward }
    val Up by lazy { OrigIcons.MoveUp }
    val Down by lazy { OrigIcons.MoveDown }

    /** The arrow that leaves Settings and Search. */
    val Arrow by lazy { OrigIcons.MarkBack }
    val Plus by lazy { OrigIcons.Plus }
    val Search by lazy { OrigIcons.Search }
    /** The desktop has no vertical ellipsis asset; this is the Android three-dot More mark. */
    val More by lazy {
        val b = ImageVector.Builder(name = "more", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        for (cy in listOf(6f, 12f, 18f)) {
            b.addPath(
                pathData = PathParser().parsePathString("M13.75 $cy A1.75 1.75 0 1 0 10.25 $cy A1.75 1.75 0 1 0 13.75 $cy Z").toNodes(),
                fill = SolidColor(Color.Black),
            )
        }
        b.build()
    }
    val Close by lazy { OrigIcons.MarkDelete }
    val Notebook by lazy { OrigIcons.Notebook }
    val Folder by lazy { OrigIcons.Folder }
    val Page by lazy { OrigIcons.Document }
    val Bullets by lazy { OrigIcons.ListBullet }
    val Numbers by lazy { OrigIcons.ListNumber }
    val Task by lazy { OrigIcons.Todo }
    val Indent by lazy { OrigIcons.MarkIndentMore }
    val Outdent by lazy { OrigIcons.MarkIndentLess }
    val Undo by lazy { OrigIcons.Undo }
    val Redo by lazy { OrigIcons.Redo }

    /** Typing mode: the desktop's Type pointer (DirLtr). */
    val Keyboard by lazy { OrigIcons.DirLtr }
    val Check by lazy { OrigIcons.CheckTick }
    val Menu by lazy { OrigIcons.Bars }
    val Bold by lazy { OrigIcons.MarkBold }
    val Italic by lazy { OrigIcons.MarkItalic }
    val Underline by lazy { OrigIcons.MarkUnderline }
    val Strike by lazy { OrigIcons.MarkStrike }
    val FontColor by lazy { OrigIcons.MarkFontColor }
    val Highlighter by lazy { OrigIcons.MarkHighlighter }
    val AlignLeft by lazy { OrigIcons.AlignLeft }
    val AlignCenter by lazy { OrigIcons.AlignCenter }
    val AlignRight by lazy { OrigIcons.AlignRight }

    /** Styles: the desktop's Styles button uses Icon::Page. */
    val Styles by lazy { OrigIcons.Document }
    val Camera by lazy { OrigIcons.Image }
    val CopyMove by lazy { OrigIcons.MoveDown }

    /** Rename: the desktop's rename command uses Icon::Page. */
    val RenameBox by lazy { OrigIcons.Document }
    val Dictate by lazy { OrigIcons.Mic }
    val Mic by lazy { OrigIcons.Mic }
    val Attach by lazy { OrigIcons.Attach }
    val Tag by lazy { OrigIcons.MarkImportant }
    val Link by lazy { OrigIcons.Link }
    val Table by lazy { OrigIcons.Table }
    val Pen by lazy { OrigIcons.Pen }

    // The drawing tools as the desktop rack draws them (ribbon.rs paint_tool): the silhouette in
    // the theme's ink and the band in the tool's own ink.
    val PenTip by lazy { OrigIcons.PenTip }
    val PenBand by lazy { OrigIcons.PenBand }
    val MarkerTip by lazy { OrigIcons.MarkerTip }
    val MarkerBand by lazy { OrigIcons.MarkerBand }

    /** Stop drawing returns to typing, the desktop's Type pointer (DirLtr). */
    val StopInk by lazy { OrigIcons.DirLtr }
    val Eraser by lazy { OrigIcons.Eraser }
    val Lasso by lazy { OrigIcons.Lasso }
    val Select by lazy { OrigIcons.Pointer }
    val Paper by lazy { OrigIcons.Document }
    val PageColor by lazy { OrigIcons.PageBackground }
    val Zoom by lazy { OrigIcons.ZoomIn }
    val ZoomOut by lazy { OrigIcons.ZoomOut }
    val Settings by lazy {
        stroked(
            "settings",
            "M12 9a3 3 0 1 0 0 6a3 3 0 1 0 0-6",
            "M12 2V5",
            "M12 19V22",
            "M2 12H5",
            "M19 12H22",
            "M4.9 4.9L7 7",
            "M17 17L19.1 19.1",
            "M4.9 19.1L7 17",
            "M17 7L19.1 4.9",
        )
    }
    val Clock by lazy { OrigIcons.Clock }
    val Book by lazy { OrigIcons.Notebook }
    val Trash by lazy { OrigIcons.MarkDelete }
    val Rename by lazy { OrigIcons.Document }
    val Caret by lazy { OrigIcons.Chevron }
    val Minus by lazy { OrigIcons.Minus }
    val Focus by lazy { OrigIcons.FullPage }
    val ExitFocus by lazy { OrigIcons.ExitFullPage }
    val Shapes by lazy { OrigIcons.Shapes }
    val Ruler by lazy { OrigIcons.Ruler }
    val Diagram by lazy { OrigIcons.Diagram }
    val Hand by lazy { OrigIcons.Hand }
    val Copy by lazy { OrigIcons.MarkCopy }
    val Section by lazy { OrigIcons.Section }
    val SectionGroup by lazy { OrigIcons.SectionGroup }
    val PageStack by lazy { OrigIcons.PageStack }
    val Print by lazy { OrigIcons.Print }
    val Help by lazy { OrigIcons.Help }
    val Calendar by lazy { OrigIcons.Calendar }
    val Lock by lazy { OrigIcons.Lock }
    val PageWidth by lazy { OrigIcons.PageWidth }
}

/** The original NoteCraft ribbon mark for a page tag (see desktop `ribbon_icons.rs`). */
fun tagIcon(id: String): ImageVector = when (id) {
    "important" -> OrigIcons.MarkImportant
    "question" -> OrigIcons.MarkQuestion
    "remember" -> OrigIcons.MarkRemember
    "definition" -> OrigIcons.MarkDefinition
    "highlight" -> OrigIcons.MarkHighlighter
    "contact" -> OrigIcons.MarkContact
    "address" -> OrigIcons.MarkAddress
    "phone" -> OrigIcons.MarkPhone
    "website" -> OrigIcons.MarkWebsite
    "idea" -> OrigIcons.MarkIdea
    "critical" -> OrigIcons.MarkCritical
    else -> OrigIcons.Todo
}
