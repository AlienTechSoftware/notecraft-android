package com.alientechsoftware.notecraft.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Icons carried over from the original NoteCraft desktop app (`crates/ui-egui`): the vendored
 * Fluent UI / NoteCraft SVG assets, the 24-grid drawings in `icons.rs`, and the ribbon marks in
 * `ribbon_icons.rs`. Kept in one shared mapping so the Android shell uses the same shapes.
 */
object OrigIcons {
    private fun vector(name: String, mirror: Boolean = false, build: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = mirror)
            .apply(build).build()

    private fun ImageVector.Builder.fill(d: String, alpha: Float = 1f, evenOdd: Boolean = true) {
        addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            fill = SolidColor(Color.Black.copy(alpha = alpha)),
        )
    }

    private fun ImageVector.Builder.stroke(
        d: String,
        width: Float,
        cap: StrokeCap = StrokeCap.Round,
        join: StrokeJoin = StrokeJoin.Round,
    ) {
        addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = cap,
            strokeLineJoin = join,
        )
    }

    val Document by lazy { vector("document") {
        fill("M6 2C4.89543 2 4 2.89543 4 4V20C4 21.1046 4.89543 22 6 22H18C19.1046 22 20 21.1046 20 20V9.82777C20 9.29733 19.7893 8.78863 19.4142 8.41355L13.5864 2.58579C13.2114 2.21071 12.7027 2 12.1722 2H6ZM5.5 4C5.5 3.72386 5.72386 3.5 6 3.5H12V8C12 9.10457 12.8954 10 14 10H18.5V20C18.5 20.2761 18.2761 20.5 18 20.5H6C5.72386 20.5 5.5 20.2761 5.5 20V4ZM17.3793 8.5H14C13.7239 8.5 13.5 8.27614 13.5 8V4.62066L17.3793 8.5Z")
    } }

    val Attach by lazy { vector("attach") {
        fill("M11.7722 3.74407C14.1136 1.40049 17.9126 1.40049 20.2558 3.74363C22.5388 6.0267 22.5974 9.69191 20.4314 12.0458L20.2432 12.2432L11.4432 21.0414L11.4066 21.0717C9.94541 22.3884 7.69141 22.3437 6.28404 20.9363C4.96502 19.6173 4.8429 17.5546 5.91769 16.0979C5.94103 16.0525 5.96928 16.0088 6.00249 15.9677L6.05605 15.908L6.14295 15.8203L6.28404 15.6724L6.28695 15.6753L13.7227 8.22096C13.9886 7.95434 14.4052 7.92958 14.6991 8.14704L14.7834 8.21955C15.05 8.48546 15.0747 8.90209 14.8573 9.19599L14.7848 9.28021L7.19015 16.8933C6.47251 17.7689 6.52239 19.0632 7.33979 19.8806C8.16885 20.7096 9.4885 20.7491 10.3643 19.999L19.197 11.1685C20.9525 9.41089 20.9525 6.56165 19.1951 4.80429C17.4927 3.10185 14.7655 3.04865 12.999 4.64469L12.8312 4.80429L12.8186 4.8186L3.28228 14.3549C2.98939 14.6478 2.51452 14.6478 2.22162 14.3549C1.95536 14.0887 1.93115 13.672 2.149 13.3784L2.22162 13.2943L11.7705 3.74363L11.7722 3.74407Z")
    } }

    val Image by lazy { vector("image") {
        fill("M17.75 3C19.5449 3 21 4.45507 21 6.25V17.75C21 19.5449 19.5449 21 17.75 21H6.25C4.45507 21 3 19.5449 3 17.75V6.25C3 4.45507 4.45507 3 6.25 3H17.75ZM18.3305 19.4014L12.5247 13.7148C12.2596 13.4553 11.8501 13.4316 11.5588 13.644L11.4752 13.7148L5.66845 19.4011C5.8504 19.4651 6.04613 19.5 6.25 19.5H17.75C17.9535 19.5 18.1489 19.4653 18.3305 19.4014L12.5247 13.7148L18.3305 19.4014ZM17.75 4.5H6.25C5.2835 4.5 4.5 5.2835 4.5 6.25V17.75C4.5 17.9584 4.53643 18.1583 4.60326 18.3437L10.4258 12.643C11.2589 11.8273 12.5675 11.7885 13.4458 12.5266L13.5742 12.6431L19.3964 18.3447C19.4634 18.159 19.5 17.9588 19.5 17.75V6.25C19.5 5.2835 18.7165 4.5 17.75 4.5ZM15.2521 6.5C16.4959 6.5 17.5042 7.50831 17.5042 8.75212C17.5042 9.99592 16.4959 11.0042 15.2521 11.0042C14.0083 11.0042 13 9.99592 13 8.75212C13 7.50831 14.0083 6.5 15.2521 6.5ZM15.2521 8C14.8367 8 14.5 8.33673 14.5 8.75212C14.5 9.1675 14.8367 9.50423 15.2521 9.50423C15.6675 9.50423 16.0042 9.1675 16.0042 8.75212C16.0042 8.33673 15.6675 8 15.2521 8Z")
    } }

    val Link by lazy { vector("link") {
        fill("M9.25 7C9.66421 7 10 7.33579 10 7.75C10 8.12656 9.72249 8.4383 9.36083 8.49187L9.25 8.5H7C5.067 8.5 3.5 10.067 3.5 12C3.5 13.864 4.95707 15.3876 6.79435 15.4941L7 15.5H9.25C9.66421 15.5 10 15.8358 10 16.25C10 16.6266 9.72249 16.9383 9.36083 16.9919L9.25 17H7C4.23858 17 2 14.7614 2 12C2 9.32226 4.10496 7.13615 6.75045 7.00612L7 7H9.25ZM17 7C19.7614 7 22 9.23858 22 12C22 14.6777 19.895 16.8638 17.2495 16.9939L17 17H14.75C14.3358 17 14 16.6642 14 16.25C14 15.8734 14.2775 15.5617 14.6392 15.5081L14.75 15.5H17C18.933 15.5 20.5 13.933 20.5 12C20.5 10.136 19.0429 8.6124 17.2057 8.50594L17 8.5H14.75C14.3358 8.5 14 8.16421 14 7.75C14 7.37344 14.2775 7.0617 14.6392 7.00813L14.75 7H17ZM7 11.25H17C17.4142 11.25 17.75 11.5858 17.75 12C17.75 12.3797 17.4678 12.6935 17.1018 12.7432L17 12.75H7C6.58579 12.75 6.25 12.4142 6.25 12C6.25 11.6203 6.53215 11.3065 6.89823 11.2568L7 11.25H17H7Z")
    } }

    val Table by lazy { vector("table") {
        fill("M3 6.25C3 4.45507 4.45507 3 6.25 3H17.75C19.5449 3 21 4.45507 21 6.25V17.75C21 19.5449 19.5449 21 17.75 21H6.25C4.45507 21 3 19.5449 3 17.75V6.25ZM6.25 4.5C5.2835 4.5 4.5 5.2835 4.5 6.25V8.5H8.5V4.5H6.25ZM4.5 10V14H8.5L8.5 10H4.5ZM10 10L10 14H14L14 10H10ZM15.5 10L15.5 14H19.5V10H15.5ZM14 15.5H10V19.5H14V15.5ZM15.5 19.5H17.75C18.7165 19.5 19.5 18.7165 19.5 17.75V15.5H15.5V19.5ZM15.5 8.5H19.5V6.25C19.5 5.2835 18.7165 4.5 17.75 4.5H15.5V8.5ZM14 4.5H10V8.5H14V4.5ZM4.5 15.5V17.75C4.5 18.7165 5.2835 19.5 6.25 19.5H8.5V15.5H4.5Z")
    } }

    val Mic by lazy { vector("mic") {
        fill("M18.25 11C18.6297 11 18.9435 11.2822 18.9932 11.6482L19 11.75V12.25C19 15.8094 16.245 18.7254 12.751 18.9817L12.75 21.25C12.75 21.6642 12.4142 22 12 22C11.6203 22 11.3065 21.7178 11.2568 21.3518L11.25 21.25L11.25 18.9818C7.83323 18.7316 5.12283 15.938 5.00406 12.4863L5 12.25V11.75C5 11.3358 5.33579 11 5.75 11C6.1297 11 6.44349 11.2822 6.49315 11.6482L6.5 11.75V12.25C6.5 15.077 8.73445 17.3821 11.5336 17.4956L11.75 17.5H12.25C15.077 17.5 17.3821 15.2656 17.4956 12.4664L17.5 12.25V11.75C17.5 11.3358 17.8358 11 18.25 11ZM12 2C14.2091 2 16 3.79086 16 6V12C16 14.2091 14.2091 16 12 16C9.79086 16 8 14.2091 8 12V6C8 3.79086 9.79086 2 12 2ZM12 3.5C10.6193 3.5 9.5 4.61929 9.5 6V12C9.5 13.3807 10.6193 14.5 12 14.5C13.3807 14.5 14.5 13.3807 14.5 12V6C14.5 4.61929 13.3807 3.5 12 3.5Z")
    } }

    val Clock by lazy { vector("clock") {
        fill("M3.5 12C3.5 7.30558 7.30558 3.5 12 3.5C16.6944 3.5 20.5 7.30558 20.5 12C20.5 16.6944 16.6944 20.5 12 20.5C7.30558 20.5 3.5 16.6944 3.5 12ZM12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2ZM11.9931 6.64827C11.9435 6.28233 11.6295 6 11.25 6C10.836 6 10.5 6.336 10.5 6.75V12.75L10.5069 12.8517C10.5565 13.2177 10.8705 13.5 11.25 13.5H15.25L15.3517 13.4931C15.7177 13.4435 16 13.1295 16 12.75C16 12.336 15.664 12 15.25 12H12V6.75L11.9931 6.64827Z")
    } }

    val Lasso by lazy { vector("lasso") {
        fill("M9.70276 2.2653C10.4411 2.09168 11.2103 2 12 2C12.7897 2 13.5589 2.09168 14.2972 2.2653C14.7005 2.36011 14.9505 2.76385 14.8557 3.16706C14.7608 3.57028 14.3571 3.82029 13.9539 3.72547C13.3273 3.57812 12.6732 3.5 12 3.5C11.3268 3.5 10.6727 3.57812 10.0461 3.72547C9.6429 3.82029 9.23917 3.57028 9.14435 3.16706C9.04953 2.76385 9.29954 2.36011 9.70276 2.2653ZM7.77348 3.73572C7.9916 4.08785 7.88296 4.55013 7.53082 4.76825C6.4101 5.46245 5.46245 6.4101 4.76825 7.53082C4.55013 7.88296 4.08785 7.9916 3.73572 7.77348C3.38359 7.55536 3.27495 7.09308 3.49307 6.74095C4.30936 5.42312 5.42312 4.30936 6.74095 3.49307C7.09308 3.27495 7.55536 3.38359 7.77348 3.73572ZM16.2265 3.73572C16.4446 3.38359 16.9069 3.27495 17.2591 3.49307C18.5769 4.30936 19.6906 5.42312 20.5069 6.74095C20.7251 7.09308 20.6164 7.55536 20.2643 7.77348C19.9121 7.9916 19.4499 7.88296 19.2318 7.53082C18.5375 6.4101 17.5899 5.46245 16.4692 4.76825C16.117 4.55013 16.0084 4.08785 16.2265 3.73572ZM3.16706 9.14435C3.57028 9.23916 3.82029 9.6429 3.72547 10.0461C3.57812 10.6727 3.5 11.3268 3.5 12C3.5 12.6732 3.57812 13.3273 3.72547 13.9539C3.82029 14.3571 3.57028 14.7608 3.16706 14.8556C2.76385 14.9505 2.36011 14.7005 2.2653 14.2972C2.09168 13.5589 2 12.7897 2 12C2 11.2103 2.09168 10.4411 2.2653 9.70276C2.36011 9.29954 2.76385 9.04953 3.16706 9.14435ZM20.8329 9.14435C21.2362 9.04953 21.6399 9.29954 21.7347 9.70276C21.9083 10.4411 22 11.2103 22 12C22 12.7897 21.9083 13.5589 21.7347 14.2972C21.6399 14.7005 21.2362 14.9505 20.8329 14.8557C20.4297 14.7608 20.1797 14.3571 20.2745 13.9539C20.4219 13.3273 20.5 12.6732 20.5 12C20.5 11.3268 20.4219 10.6727 20.2745 10.0461C20.1797 9.6429 20.4297 9.23917 20.8329 9.14435ZM3.73572 16.2265C4.08785 16.0084 4.55013 16.117 4.76825 16.4692C5.46245 17.5899 6.4101 18.5375 7.53082 19.2317C7.88296 19.4499 7.9916 19.9121 7.77348 20.2643C7.55536 20.6164 7.09308 20.7251 6.74095 20.5069C5.42312 19.6906 4.30936 18.5769 3.49307 17.2591C3.27495 16.9069 3.38359 16.4446 3.73572 16.2265ZM20.4209 17.0854C20.6061 16.7149 20.456 16.2644 20.0855 16.0792C19.7151 15.894 19.2646 16.0445 19.0792 16.4146L19.077 16.4189L19.0619 16.4476C19.0476 16.4745 19.0248 16.5164 18.9934 16.5713C18.9307 16.6811 18.8342 16.842 18.7041 17.0371C18.479 17.3747 18.1568 17.8093 17.739 18.2559C16.5692 17.1833 14.983 16.25 12.9996 16.25C10.6523 16.25 9.00972 17.4532 9.00977 19.125C9.00981 20.7969 10.6524 22 12.9999 22C14.9406 22 16.4943 21.2505 17.6572 20.3545C18.0913 20.8865 18.4294 21.4057 18.667 21.8098C18.803 22.0411 18.9048 22.2326 18.9716 22.3642C19.0051 22.4299 19.0297 22.4805 19.0454 22.5135L19.0622 22.5494L19.066 22.5577C19.2358 22.935 19.6791 23.1037 20.0568 22.9344C20.4348 22.7649 20.6038 22.3211 20.4344 21.9432C20.3468 21.7602 20.4338 21.942 20.4338 21.942L20.4331 21.9403L20.4309 21.9356L20.424 21.9205C20.4182 21.9079 20.4101 21.8905 20.3996 21.8686C20.3787 21.8246 20.3484 21.7625 20.3089 21.6847C20.2299 21.5291 20.1134 21.3104 19.9601 21.0496C19.6855 20.5826 19.2886 19.9735 18.7712 19.3475C19.2879 18.8049 19.681 18.2759 19.9522 17.8692C20.1034 17.6423 20.2179 17.4518 20.2958 17.3155C20.3347 17.2473 20.3646 17.1925 20.3855 17.1535C20.3959 17.134 20.404 17.1183 20.4099 17.1069L20.4171 17.0929L20.4194 17.0883L20.4209 17.0854ZM12.9996 17.75C14.4326 17.75 15.6436 18.402 16.6155 19.262C15.6656 19.9627 14.4615 20.5 12.9999 20.5C11.0273 20.5 10.5098 19.5782 10.5098 19.125C10.5098 18.6718 11.0272 17.75 12.9996 17.75Z")
    } }

    val Ruler by lazy { vector("ruler") {
        fill("M9.25 2C8.00736 2 7 3.00736 7 4.25V19.75C7 20.9926 8.00736 22 9.25 22H14.75C15.9926 22 17 20.9926 17 19.75V4.25C17 3.00736 15.9926 2 14.75 2H9.25ZM8.5 19H10.25C10.6642 19 11 18.6642 11 18.25C11 17.8358 10.6642 17.5 10.25 17.5H8.5V16H12.25C12.6642 16 13 15.6642 13 15.25C13 14.8358 12.6642 14.5 12.25 14.5H8.5V12.75H10.25C10.6642 12.75 11 12.4142 11 12C11 11.5858 10.6642 11.25 10.25 11.25H8.5V9.5H12.25C12.6642 9.5 13 9.16421 13 8.75C13 8.33579 12.6642 8 12.25 8H8.5V6.5H10.25C10.6642 6.5 11 6.16421 11 5.75C11 5.33579 10.6642 5 10.25 5H8.5V4.25C8.5 3.83579 8.83579 3.5 9.25 3.5H14.75C15.1642 3.5 15.5 3.83579 15.5 4.25V19.75C15.5 20.1642 15.1642 20.5 14.75 20.5H9.25C8.83579 20.5 8.5 20.1642 8.5 19.75V19Z")
    } }

    val Calendar by lazy { vector("calendar") {
        fill("M17.75 3C19.5449 3 21 4.45507 21 6.25V17.75C21 19.5449 19.5449 21 17.75 21H6.25C4.45507 21 3 19.5449 3 17.75V6.25C3 4.45507 4.45507 3 6.25 3H17.75ZM19.5 8.5H4.5V17.75C4.5 18.7165 5.2835 19.5 6.25 19.5H17.75C18.7165 19.5 19.5 18.7165 19.5 17.75V8.5ZM7.75 14.5C8.44036 14.5 9 15.0596 9 15.75C9 16.4404 8.44036 17 7.75 17C7.05964 17 6.5 16.4404 6.5 15.75C6.5 15.0596 7.05964 14.5 7.75 14.5ZM12 14.5C12.6904 14.5 13.25 15.0596 13.25 15.75C13.25 16.4404 12.6904 17 12 17C11.3096 17 10.75 16.4404 10.75 15.75C10.75 15.0596 11.3096 14.5 12 14.5ZM7.75 10.5C8.44036 10.5 9 11.0596 9 11.75C9 12.4404 8.44036 13 7.75 13C7.05964 13 6.5 12.4404 6.5 11.75C6.5 11.0596 7.05964 10.5 7.75 10.5ZM12 10.5C12.6904 10.5 13.25 11.0596 13.25 11.75C13.25 12.4404 12.6904 13 12 13C11.3096 13 10.75 12.4404 10.75 11.75C10.75 11.0596 11.3096 10.5 12 10.5ZM16.25 10.5C16.9404 10.5 17.5 11.0596 17.5 11.75C17.5 12.4404 16.9404 13 16.25 13C15.5596 13 15 12.4404 15 11.75C15 11.0596 15.5596 10.5 16.25 10.5ZM17.75 4.5H6.25C5.2835 4.5 4.5 5.2835 4.5 6.25V7H19.5V6.25C19.5 5.2835 18.7165 4.5 17.75 4.5Z")
    } }

    val Pen by lazy { vector("pen") {
        fill("M15.9 3.4a2 2 0 0 1 2.8 0l1.9 1.9a2 2 0 0 1 0 2.8L9.4 18.3 4.5 19.5l1.2-4.9z")
        fill("M14.4 4.9l4.7 4.7")
        stroke("M14.4 4.9l4.7 4.7", 1.6f, StrokeCap.Round, StrokeJoin.Miter)
        fill("M4.5 19.5l1.2-4.9 3.7 3.7z")
        fill("M3.9 20.1l.5-2 1.4 1.4z")
    } }

    val Diagram by lazy { vector("diagram") {
        fill("M4 3 H8.5 A1.5 1.5 0 0 1 10 4.5 V7.5 A1.5 1.5 0 0 1 8.5 9 H4 A1.5 1.5 0 0 1 2.5 7.5 V4.5 A1.5 1.5 0 0 1 4 3 Z")
        fill("M15.5 3 H20 A1.5 1.5 0 0 1 21.5 4.5 V7.5 A1.5 1.5 0 0 1 20 9 H15.5 A1.5 1.5 0 0 1 14 7.5 V4.5 A1.5 1.5 0 0 1 15.5 3 Z")
        fill("M9.75 15 H14.25 A1.5 1.5 0 0 1 15.75 16.5 V19.5 A1.5 1.5 0 0 1 14.25 21 H9.75 A1.5 1.5 0 0 1 8.25 19.5 V16.5 A1.5 1.5 0 0 1 9.75 15 Z")
        stroke("M6.25 9v3h5.75v3M17.75 9v3h-3.75", 1.5f, StrokeCap.Butt, StrokeJoin.Round)
    } }

    val PageBackground by lazy { vector("pagebackground") {
        fill("M4 2.5 H14.5 A1.5 1.5 0 0 1 16 4 V18.5 A1.5 1.5 0 0 1 14.5 20 H4 A1.5 1.5 0 0 1 2.5 18.5 V4 A1.5 1.5 0 0 1 4 2.5 Z")
        stroke("M4 2.5 H14.5 A1.5 1.5 0 0 1 16 4 V18.5 A1.5 1.5 0 0 1 14.5 20 H4 A1.5 1.5 0 0 1 2.5 18.5 V4 A1.5 1.5 0 0 1 4 2.5 Z", 1f, StrokeCap.Butt, StrokeJoin.Miter)
        stroke("M5 7.5h8.5M5 10.5h8.5M5 13.5h6M5 16.5h5", 1.1f, StrokeCap.Round, StrokeJoin.Miter)
        stroke("M14.6 12.8c-.6-3.2 3.3-4.9 5.6-2", 1.2f, StrokeCap.Round, StrokeJoin.Miter)
        fill("M13.6 12.6l7.2-1.6 1.4 6.3c.2.8-.3 1.5-1 1.7l-4.6 1c-.7.2-1.5-.3-1.6-1z")
        stroke("M13.6 12.6l7.2-1.6 1.4 6.3c.2.8-.3 1.5-1 1.7l-4.6 1c-.7.2-1.5-.3-1.6-1z", 1f, StrokeCap.Butt, StrokeJoin.Round)
        stroke("M13.6 12.6l7.2-1.6", 1.2f, StrokeCap.Round, StrokeJoin.Miter)
        fill("M12.2 17.2c-1 1.4-1.6 2.4-1.6 3.1a1.6 1.6 0 0 0 3.2 0c0-.7-.6-1.7-1.6-3.1z")
    } }

    val Notebook by lazy { vector("notebook") {
        fill("M5 3 L19 3 L19 21 L5 21 Z")
        fill("M5 3 L8.5 3 L8.5 21 L5 21 Z" , alpha = 0.65f)
        stroke("M11.5 8.5 L16.5 8.5", 1.5f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M11.5 12 L16.5 12", 1.5f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Section by lazy { vector("section") {
        fill("M11.5 3.5 H12.5 A3 3 0 0 1 15.5 6.5 V17.5 A3 3 0 0 1 12.5 20.5 H11.5 A3 3 0 0 1 8.5 17.5 V6.5 A3 3 0 0 1 11.5 3.5 Z")
    } }

    val SectionGroup by lazy { vector("sectiongroup") {
        fill("M15.5 5.5 H16 A2 2 0 0 1 18 7.5 V16.5 A2 2 0 0 1 16 18.5 H15.5 A2 2 0 0 1 13.5 16.5 V7.5 A2 2 0 0 1 15.5 5.5 Z" , alpha = 0.55f)
        fill("M11.5 4.5 H12 A2 2 0 0 1 14 6.5 V17.5 A2 2 0 0 1 12 19.5 H11.5 A2 2 0 0 1 9.5 17.5 V6.5 A2 2 0 0 1 11.5 4.5 Z" , alpha = 0.8f)
        fill("M7.5 3.5 H8 A2 2 0 0 1 10 5.5 V18.5 A2 2 0 0 1 8 20.5 H7.5 A2 2 0 0 1 5.5 18.5 V5.5 A2 2 0 0 1 7.5 3.5 Z")
    } }

    val Folder by lazy { vector("folder") {
        stroke("M3 7 L9 7 L11 9 L21 9 L21 20 L3 20 L3 7", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val PageStack by lazy { vector("pagestack") {
        stroke("M8.5 3 L15 3 L20 8 L20 15", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4.5 6 L12 6 L17 11 L17 21 L4.5 21 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M12 6 L12 11 L17 11", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M7.5 16 L14 16", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Search by lazy { vector("search") {
        stroke("M16 10.5 A5.5 5.5 0 1 0 5 10.5 A5.5 5.5 0 1 0 16 10.5 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M14.6 14.6 L19.5 19.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val FullPage by lazy { vector("fullpage") {
        stroke("M14 4 L20 4 L20 10", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M10 20 L4 20 L4 14", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M20 4 L14.5 9.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 20 L9.5 14.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val ExitFullPage by lazy { vector("exitfullpage") {
        stroke("M20 10 L14 10 L14 4", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 14 L10 14 L10 20", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M14 10 L19.5 4.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M10 14 L4.5 19.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val ListBullet by lazy { vector("listbullet") {
        fill("M6.091 7 A1.091 1.091 0 1 0 3.909 7 A1.091 1.091 0 1 0 6.091 7 Z")
        fill("M6.091 12 A1.091 1.091 0 1 0 3.909 12 A1.091 1.091 0 1 0 6.091 12 Z")
        fill("M6.091 17 A1.091 1.091 0 1 0 3.909 17 A1.091 1.091 0 1 0 6.091 17 Z")
        stroke("M10 7 L20 7", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M10 12 L20 12", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M10 17 L20 17", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val ListNumber by lazy { vector("listnumber") {
        stroke("M4 5.5 L4 9", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M3 6.5 L4 5.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M3 11 L5 11 L3 14.5 L5 14.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M3 16.5 L5 16.5 L5 18 L3 18 L5 18 L5 19.5 L3 19.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M10 7 L20 7", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M10 12.5 L20 12.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M10 18 L20 18", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Todo by lazy { vector("todo") {
        stroke("M4 5 L20 5 L20 19 L4 19 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M7.5 12 L10.5 15.5 L16.5 8.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Lock by lazy { vector("lock") {
        stroke("M5 11 L19 11 L19 20.5 L5 20.5 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M8 11 L8 7.5 L12 4 L16 7.5 L16 11", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Bars by lazy { vector("bars") {
        stroke("M4 7 L20 7", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 12 L20 12", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 17 L20 17", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val AlignLeft by lazy { vector("alignleft") {
        stroke("M4 6 L20 6", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 12 L15 12", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 18 L20 18", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val AlignCenter by lazy { vector("aligncenter") {
        stroke("M4 6 L20 6", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M7 12 L17 12", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M5.5 18 L18.5 18", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val AlignRight by lazy { vector("alignright") {
        stroke("M4 6 L20 6", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M9 12 L20 12", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 18 L20 18", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Undo by lazy { vector("undo", mirror = true) {
        stroke("M9 6 L5 10 L9 14", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M5 10 L15 10 L18 13 L18 17 L15 20", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Redo by lazy { vector("redo", mirror = true) {
        stroke("M15 6 L19 10 L15 14", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M19 10 L9 10 L6 13 L6 17 L9 20", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Pointer by lazy { vector("pointer") {
        fill("M6 3 L18.5 13.5 L12.5 14 L15.5 20.5 L12 22 L9 15.5 L6 19.5 Z")
    } }

    val Hand by lazy { vector("hand") {
        fill("M9 4 L11 4 L11 12 L13 12 L13 5.5 L15 5.5 L15 12.5 L17.5 13.5 L17.5 19 L14 22 L9.5 22 L6.5 17 L6.5 11 L9 11 Z")
    } }

    val Shapes by lazy { vector("shapes") {
        stroke("M15 9.5 A5.5 5.5 0 1 0 4 9.5 A5.5 5.5 0 1 0 15 9.5 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M11.5 11.5 L20.5 11.5 L20.5 20.5 L11.5 20.5 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Eraser by lazy { vector("eraser") {
        fill("M4.5 15.5 L12 5 L19.5 10.5 L12 21 Z" , alpha = 0.45f)
        stroke("M3 21 L21 21", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Help by lazy { vector("help") {
        stroke("M20.5 12 A8.5 8.5 0 1 0 3.5 12 A8.5 8.5 0 1 0 20.5 12 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M9.5 9.5 L10.5 7.5 L13.5 7.5 L14.5 9.5 L13.5 11.5 L12 12.5 L12 14.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        fill("M13.2 17.5 A1.2 1.2 0 1 0 10.8 17.5 A1.2 1.2 0 1 0 13.2 17.5 Z")
    } }

    val Plus by lazy { vector("plus") {
        stroke("M12 4.5 L12 19.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4.5 12 L19.5 12", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Minus by lazy { vector("minus") {
        stroke("M4.5 12 L19.5 12", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val ZoomOut by lazy { vector("zoomout") {
        stroke("M16 10 A6 6 0 1 0 4 10 A6 6 0 1 0 16 10 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M14.5 14.5 L20 20", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M6.5 10 L13.5 10", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val ZoomIn by lazy { vector("zoomin") {
        stroke("M16 10 A6 6 0 1 0 4 10 A6 6 0 1 0 16 10 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M14.5 14.5 L20 20", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M6.5 10 L13.5 10", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M10 6.5 L10 13.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val PageWidth by lazy { vector("pagewidth") {
        stroke("M5 3.5 L19 3.5 L19 20.5 L5 20.5 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M8 8 L16 8", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M8 12 L5.5 14 L8 16", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M16 12 L18.5 14 L16 16", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MoveUp by lazy { vector("moveup") {
        stroke("M12 20 L12 4.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M6 10.5 L12 4.5 L18 10.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MoveDown by lazy { vector("movedown") {
        stroke("M12 4 L12 19.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M6 13.5 L12 19.5 L18 13.5", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val Print by lazy { vector("print") {
        stroke("M7 3.5 L17 3.5 L17 8.5 L7 8.5 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M3.5 8.5 L20.5 8.5 L20.5 16.5 L3.5 16.5 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        fill("M7 13.5 L17 13.5 L17 20.5 L7 20.5 Z" , alpha = 0.8f)
        stroke("M7 13.5 L17 13.5 L17 20.5 L7 20.5 Z", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        fill("M18.5 11 A1 1 0 1 0 16.5 11 A1 1 0 1 0 18.5 11 Z")
    } }

    val DirLtr by lazy { vector("dirltr") {
        stroke("M5 6 L17 6", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M5 10 L19 10", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M5 14 L14 14", 1.714f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 19 L13 19", 3.429f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M14 15 L20 19 L14 23", 1.714f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkImportant by lazy { vector("markimportant") {
        fill("M12 3.5 L14.116 9.088 L20.084 9.373 L15.424 13.112 L16.996 18.877 L12 15.6 L7.004 18.877 L8.576 13.112 L3.916 9.373 L9.884 9.088 Z")
    } }

    val MarkQuestion by lazy { vector("markquestion") {
        stroke("M8 8.5 L9.5 6 L13.5 6 L15 8.5 L14 11 L12 12.5 L12 14.5", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        fill("M13.5 18 A1.5 1.5 0 1 0 10.5 18 A1.5 1.5 0 1 0 13.5 18 Z")
    } }

    val MarkRemember by lazy { vector("markremember") {
        fill("M5 8 H19 A2 2 0 0 1 21 10 V14 A2 2 0 0 1 19 16 H5 A2 2 0 0 1 3 14 V10 A2 2 0 0 1 5 8 Z")
    } }

    val MarkDefinition by lazy { vector("markdefinition") {
        fill("M6 9 H18 A1 1 0 0 1 19 10 V14 A1 1 0 0 1 18 15 H6 A1 1 0 0 1 5 14 V10 A1 1 0 0 1 6 9 Z")
        stroke("M5 18.5 L19 18.5", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkHighlighter by lazy { vector("markhighlighter") {
        stroke("M8 4.5 L15 4.5 L15 13 L8 13 Z", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        fill("M7 13 L16 13 L14 17.5 L9 17.5 Z")
        stroke("M6 20 L18 20", 2.667f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkContact by lazy { vector("markcontact") {
        stroke("M12 9.5 A3 3 0 1 0 6 9.5 A3 3 0 1 0 12 9.5 Z", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 18.5 L5.5 14.5 L12.5 14.5 L14 18.5", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M16 9 L20.5 9", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M16 12.5 L20.5 12.5", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkAddress by lazy { vector("markaddress") {
        stroke("M4 12 L12 5 L20 12", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M6.5 12 L17.5 12 L17.5 19.5 L6.5 19.5 Z", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkPhone by lazy { vector("markphone") {
        stroke("M5 6 L8.5 4.5 L11 8.5 L9 10.5 L13.5 15 L15.5 13 L19.5 15.5 L18 19 L13 18.5 L7 13 L5 6", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkWebsite by lazy { vector("markwebsite") {
        stroke("M20 12 A8 8 0 1 0 4 12 A8 8 0 1 0 20 12 Z", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4 12 L20 12", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M12 4 L8.5 8 L8.5 16 L12 20 L15.5 16 L15.5 8 L12 4", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkIdea by lazy { vector("markidea") {
        stroke("M9 15 L7 11.5 L8 7 L12 5 L16 7 L17 11.5 L15 15", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M9.5 17.5 L14.5 17.5", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M10.5 20 L13.5 20", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkCritical by lazy { vector("markcritical") {
        stroke("M12 4.5 L12 14.5", 2.667f, StrokeCap.Round, StrokeJoin.Round)
        fill("M13.846 18.5 A1.846 1.846 0 1 0 10.154 18.5 A1.846 1.846 0 1 0 13.846 18.5 Z")
    } }

    val MarkBold by lazy { vector("markbold") {
        stroke("M6.5 4 L6.5 20.5", 2.667f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M6.5 4 L12.5 4 L15.5 4.7 L17 6.4 L17 8.7 L15.5 10.4 L13 11.3 L6.5 11.3", 2.667f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M13 11.3 L16 11.8 L18 13.7 L18.5 15.6 L18 18 L16 19.8 L13 20.5 L6.5 20.5", 2.667f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkItalic by lazy { vector("markitalic") {
        stroke("M10.5 4 L19 4", 2.667f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M5 20.5 L13.5 20.5", 2.667f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M15.3 4 L8.7 20.5", 2.667f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkUnderline by lazy { vector("markunderline") {
        stroke("M8 4.5 L8 12.5 L12 16 L16 12.5 L16 4.5", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M6.5 19.5 L17.5 19.5", 2.667f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkStrike by lazy { vector("markstrike") {
        stroke("M8 6 L16 6", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M12 6 L12 18", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M8 18 L16 18", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M4.5 12 L19.5 12", 2.667f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkFontColor by lazy { vector("markfontcolor") {
        stroke("M6.5 15 L12 4.5 L17.5 15", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M8.8 11 L15.2 11", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        fill("M6 17.5 H18 A1 1 0 0 1 19 18.5 V19.5 A1 1 0 0 1 18 20.5 H6 A1 1 0 0 1 5 19.5 V18.5 A1 1 0 0 1 6 17.5 Z")
    } }

    val MarkIndentMore by lazy { vector("markindentmore", mirror = true) {
        stroke("M9 6 L20 6", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M9 12 L20 12", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M9 18 L20 18", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        fill("M3.5 8.5 L7.5 12 L3.5 15.5 Z")
    } }

    val MarkIndentLess by lazy { vector("markindentless", mirror = true) {
        stroke("M9 6 L20 6", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M9 12 L20 12", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M9 18 L20 18", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        fill("M7.5 8.5 L3.5 12 L7.5 15.5 Z")
    } }

    val MarkCopy by lazy { vector("markcopy") {
        stroke("M4.5 4.5 L14 4.5 L14 16 L4.5 16 Z", 1.846f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M9 8.5 L19.5 8.5 L19.5 20 L9 20 Z", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkDelete by lazy { vector("markdelete") {
        stroke("M6 6 L18 18", 2.667f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M18 6 L6 18", 2.667f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkBack by lazy { vector("markback", mirror = true) {
        stroke("M19 12 L6 12", 2.667f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M11.5 6 L5.5 12 L11.5 18", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkForward by lazy { vector("markforward", mirror = true) {
        stroke("M5 12 L18 12", 2.667f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M12.5 6 L18.5 12 L12.5 18", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val PenTip by lazy { vector("pentip") {
        stroke("M7.8 0 L16.2 0 L16.05 9 L7.95 9 Z", 1.5f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M8.5 12 L15.5 12 L12.65 21.8 L11.35 21.8 Z", 1.2f, StrokeCap.Round, StrokeJoin.Round)
        fill("M12.8 23 A0.8 0.8 0 1 0 11.2 23 A0.8 0.8 0 1 0 12.8 23 Z")
    } }

    val PenBand by lazy { vector("penband") {
        fill("M8.1 9 L15.9 9 L15.5 12 L8.5 12 Z")
    } }

    val MarkerTip by lazy { vector("markertip") {
        stroke("M4.6 0 L19.4 0 L19.212 9 L4.787 9 Z", 1.5f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M5.1 9 L18.9 9 L18.9 11 L5.1 11 Z", 1.2f, StrokeCap.Round, StrokeJoin.Round)
        stroke("M5.1 11 L18.9 11 L18.9 18 L5.1 24 Z", 1.2f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val MarkerBand by lazy { vector("markerband") {
        fill("M5.1 9 L18.9 9 L18.9 11 L5.1 11 Z")
        fill("M5.1 11 L18.9 11 L18.9 18 L5.1 24 Z" , alpha = 0.7f)
    } }

    val Chevron by lazy { vector("chevron") {
        stroke("M8.5 12.5 L12 16 L15.5 12.5", 2.4f, StrokeCap.Round, StrokeJoin.Round)
    } }

    val CheckTick by lazy { vector("checktick") {
        stroke("M7.5 12 L10.5 15.5 L16.5 8.5", 1.846f, StrokeCap.Round, StrokeJoin.Round)
    } }
}
