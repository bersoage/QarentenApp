package app.qarentenapp.core

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.BitmapFactory
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import app.qarentenapp.R
import app.qarentenapp.data.Group
import app.qarentenapp.ui.iconDef
import kotlin.random.Random

/** Imágenes para widgets, accesos directos y notificaciones. */
object Bitmaps {

    /** Colores de tema de los grupos (fondo claro, primer plano) para la interfaz. */
    val groupColors: List<Pair<Int, Int>> = listOf(
        0xFFD6E4F5.toInt() to 0xFF1F4268.toInt(),
        0xFFF6DFD3.toInt() to 0xFF6B2E12.toInt(),
        0xFFE3DDF3.toInt() to 0xFF3A2A6B.toInt(),
        0xFFD3EDE6.toInt() to 0xFF12463A.toInt(),
        0xFFF7E3A8.toInt() to 0xFF5A4300.toInt(),
        0xFFF4D6E2.toInt() to 0xFF6A1F45.toInt(),
        0xFFDCE6D2.toInt() to 0xFF2E4A1A.toInt(),
        0xFFDDE2E8.toInt() to 0xFF2A3646.toInt(),
    )

    /** Color base (saturado) de cada tema, para los íconos con carámbanos. */
    val groupBase: List<Int> = listOf(
        0xFF3478D4.toInt(), 0xFFB4531F.toInt(), 0xFF6A4FB3.toInt(), 0xFF12705C.toInt(),
        0xFFB08214.toInt(), 0xFFAA346B.toInt(), 0xFF467832.toInt(), 0xFF465569.toInt(),
    )

    private val greyPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
        alpha = 150
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private var iconFont: Typeface? = null
    private fun font(): Typeface? {
        if (iconFont == null) iconFont = runCatching { ResourcesCompat.getFont(Repo.ctx, R.font.material_icons) }.getOrNull()
        return iconFont
    }

    fun app(pkg: String, frozen: Boolean, size: Int = 144): Bitmap {
        val src = Repo.source.loadIconBitmap(pkg, size) ?: Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        if (!frozen) return src
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        Canvas(out).drawBitmap(src, 0f, 0f, greyPaint)
        return out
    }

    /**
     * Ícono de app para widgets, con el estado dibujado:
     * activa = ícono a color + candado abierto en la esquina; congelada = ícono gris con escarcha,
     * carámbanos y copo ❄️. Todo queda dentro de la imagen.
     */
    fun appWidget(pkg: String, frozen: Boolean, size: Int = 192): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val s = size.toFloat()
        val side = (s * 0.80f).toInt().coerceAtLeast(48)
        val src = Repo.source.loadIconBitmap(pkg, side) ?: Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val left = s * 0.0f; val top = s * 0.02f
        if (!frozen) {
            c.drawBitmap(src, left, top, paint)
            val opts = BitmapFactory.Options().apply { inScaled = false }
            runCatching { BitmapFactory.decodeResource(Repo.ctx.resources, R.drawable.candado_abierto, opts) }.getOrNull()?.let { lock ->
                val h = s * 0.50f; val w = h * lock.width / lock.height
                c.drawBitmap(lock, null, RectF(s - w, s - h, s, s), paint)
            }
            return out
        }
        // Congelada: ícono gris + escarcha recortada a la silueta del ícono
        val layer = c.saveLayer(0f, 0f, s, s, null)
        c.drawBitmap(src, left, top, greyPaint)
        val frost = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP) }
        val rnd = Random(pkg.hashCode())
        val w = side.toFloat()
        val x0 = left; val y0 = top
        val capH = w * 0.12f
        val ice = Path()
        ice.moveTo(x0, y0 - 2f); ice.lineTo(x0 + w, y0 - 2f); ice.lineTo(x0 + w, y0 + capH)
        var x = 1f
        while (x > 0f) { x -= 0.05f; ice.lineTo(x0 + x.coerceAtLeast(0f) * w, y0 + capH + (rnd.nextFloat() - 0.5f) * w * 0.03f) }
        ice.close()
        val n = 9
        for (i in 0 until n) {
            val cx = x0 + w * (0.06f + i * 0.88f / (n - 1)) + (rnd.nextFloat() - 0.5f) * w * 0.02f
            val len = w * listOf(0.08f, 0.12f, 0.17f, 0.21f, 0.14f).random(rnd)
            val hw = w * (0.028f + rnd.nextFloat() * 0.012f)
            val p = Path()
            p.moveTo(cx - hw, y0 + capH - 2f); p.lineTo(cx + hw, y0 + capH - 2f); p.lineTo(cx, y0 + capH + len); p.close()
            ice.addPath(p)
        }
        frost.color = 0xF0ECF6FF.toInt()
        c.drawPath(ice, frost)
        // puntitos de nieve sobre el ícono
        frost.color = 0xB4FFFFFF.toInt()
        repeat(14) {
            val px = x0 + rnd.nextFloat() * w; val py = y0 + w * (0.28f + rnd.nextFloat() * 0.7f)
            c.drawCircle(px, py, w * (0.008f + rnd.nextFloat() * 0.014f), frost)
        }
        c.restoreToCount(layer)
        return withFrozenBadge(out)
    }

    /** Agrega el copo ❄️ de "congelada" en la esquina, dentro de la propia imagen. */
    fun withFrozenBadge(src: Bitmap): Bitmap {
        val out = src.copy(Bitmap.Config.ARGB_8888, true)
        val c = Canvas(out)
        val s = out.width.toFloat()
        val r = s * 0.19f
        val cx = s - r - s * 0.01f; val cy = out.height - r - s * 0.01f
        c.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2F5E8E.toInt() })
        c.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = s * 0.025f; color = Color.WHITE })
        font()?.let { tf ->
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; color = Color.WHITE; textSize = r * 1.35f; textAlign = Paint.Align.CENTER }
            val fm = p.fontMetrics
            c.drawText("\ueb3b", cx, cy - (fm.ascent + fm.descent) / 2, p)
        }
        return out
    }

    private fun mix(c: Int, other: Int, t: Float): Int {
        fun ch(a: Int, b: Int) = (a + (b - a) * t).toInt().coerceIn(0, 255)
        return Color.rgb(ch(Color.red(c), Color.red(other)), ch(Color.green(c), Color.green(other)), ch(Color.blue(c), Color.blue(other)))
    }

    /** Tonos pastel de cada color de grupo (mismo índice que [groupColors]): celeste, durazno, lavanda, menta… */
    val groupPastel: List<Int> = listOf(
        0xFFA9C5F5.toInt(), 0xFFF5BCA9.toInt(), 0xFFC6ADF0.toInt(), 0xFFA5D9BE.toInt(),
        0xFFF2D58A.toInt(), 0xFFF2A9C8.toInt(), 0xFFBFDCA0.toInt(), 0xFFB9C3D6.toInt(),
    )

    /**
     * Ícono pastel de grupo: cuadrado redondeado con relieve suave, el glifo del rubro en blanco
     * (o el ícono de la app elegida) y el color propio del grupo. Con [badge], un copo chiquito si está
     * congelado (para accesos directos y widgets, donde no hay texto al lado).
     * Con [adaptive] se dibuja a sangre para íconos adaptativos (el contenido queda en la zona segura).
     */
    fun group(g: Group, frozen: Boolean, size: Int = 192, adaptive: Boolean = false, badge: Boolean = true): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val s = size.toFloat()
        val base = groupPastel[g.color.coerceIn(0, groupPastel.lastIndex)]
        val pad = if (adaptive) 0f else s * 0.04f          // lugar para la sombra
        val inset = if (adaptive) s * 0.19f else pad
        val n = s - 2 * inset
        val r = RectF(pad, pad, s - pad, s - pad * 1.6f)
        val rad = (s - 2 * pad) * 0.26f

        // sombra suave
        if (!adaptive) c.drawRoundRect(RectF(r.left, r.top + s * 0.02f, r.right, r.bottom + s * 0.02f), rad, rad,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mix(base, Color.BLACK, 0.35f); alpha = 70; maskFilter = BlurMaskFilter(s * 0.025f, BlurMaskFilter.Blur.NORMAL) })
        val shape = Path().apply {
            if (adaptive) addRect(0f, 0f, s, s, Path.Direction.CW) else addRoundRect(r, rad, rad, Path.Direction.CW)
        }
        c.save(); c.clipPath(shape)
        // degradé: más claro arriba a la izquierda, un poco más hondo abajo
        c.drawRect(0f, 0f, s, s, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, s * 0.6f, s, mix(base, Color.WHITE, 0.35f), mix(base, Color.BLACK, 0.08f), Shader.TileMode.CLAMP)
        })
        // brillo arriba (relieve)
        c.drawRect(0f, 0f, s, s * 0.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, s * 0.5f, 0x55FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP)
        })
        // glifo o ícono de app
        if (g.icon.startsWith("app:")) {
            val pkg = g.icon.removePrefix("app:")
            Repo.source.loadIconBitmap(pkg, (n * 0.56f).toInt().coerceAtLeast(48))?.let { b ->
                val w = n * 0.56f
                c.drawBitmap(b, null, RectF(s / 2 - w / 2, s / 2 - w / 2, s / 2 + w / 2, s / 2 + w / 2), paint)
            }
        } else font()?.let { tf ->
            val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf; color = Color.WHITE; textSize = n * 0.50f; textAlign = Paint.Align.CENTER
                setShadowLayer(n * 0.03f, 0f, n * 0.015f, mix(base, Color.BLACK, 0.4f) and 0x00FFFFFF or 0x66000000)
            }
            val fm = gp.fontMetrics
            c.drawText(iconDef(g.icon).glyph, s / 2, (if (adaptive) s / 2 else r.centerY()) - (fm.ascent + fm.descent) / 2, gp)
        }
        c.restore()
        // borde claro (bisel)
        if (!adaptive) c.drawRoundRect(RectF(r.left + s * 0.005f, r.top + s * 0.005f, r.right - s * 0.005f, r.bottom - s * 0.005f), rad, rad,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = s * 0.012f; color = 0x59FFFFFF })
        // copo de congelado
        if (badge && frozen) font()?.let { tf ->
            val br = s * 0.17f
            val cx = if (adaptive) s - inset - br * 0.6f else s - br * 0.95f
            val cy = if (adaptive) s - inset - br * 0.6f else s - br * 0.95f
            c.drawCircle(cx, cy, br, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDFEBFC.toInt() })
            c.drawCircle(cx, cy, br, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = s * 0.02f; color = Color.WHITE })
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; color = 0xFF235C87.toInt(); textSize = br * 1.3f; textAlign = Paint.Align.CENTER }
            val fm = p.fontMetrics
            c.drawText("\ueb3b", cx, cy - (fm.ascent + fm.descent) / 2, p)
        }
        return out
    }
}
