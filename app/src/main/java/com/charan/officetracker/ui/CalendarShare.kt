package com.charan.officetracker.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.*
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.charan.officetracker.data.*
import com.charan.officetracker.ui.theme.HeroGradient
import com.charan.officetracker.ui.theme.LightStatusColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** Renders the month's plan + marks as an image and shares it (with a text summary) to WhatsApp. */
object CalendarShare {
    private const val WHATSAPP = "com.whatsapp"

    suspend fun share(context: Context, state: TrackerUiState) {
        val file = withContext(Dispatchers.IO) {
            val bitmap = render(state)
            File(context.cacheDir, "shared").apply { mkdirs() }
                .resolve("office-days-${state.month}.png")
                .also { f -> f.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } }
        }
        shareFile(context, file, "image/png", summary(state), "Share calendar")
    }

    /** Sends [file] to WhatsApp, or opens the system share sheet if WhatsApp isn't installed. */
    fun shareFile(context: Context, file: File, mimeType: String, text: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND)
            .setType(mimeType)
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_TEXT, text)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            context.startActivity(Intent(send).setPackage(WHATSAPP))
        } catch (_: ActivityNotFoundException) {
            context.startActivity(Intent.createChooser(send, chooserTitle))
        }
    }

    fun summary(state: TrackerUiState): String {
        val s = state.stats
        val monthName = state.month.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        return buildString {
            appendLine("Office plan – $monthName")
            appendLine("Planned: ${s.mandatoryPlanned} mandatory, ${s.selfPlanned} my office days, ${s.wfhPlanned} WFH, ${s.holidays} holidays")
            appendLine("Prod support: ${s.prodSupport} · Deployments: ${s.deployments}")
            append("Done so far: ${s.totalOffice}${s.target?.let { " / $it" } ?: ""} office · ${s.wfh} WFH · ${s.leave} leave")
        }
    }

    private fun render(state: TrackerUiState): Bitmap {
        val c = LightStatusColors
        val width = 1080
        val pad = 56f
        val gap = 12f
        val cell = (width - 2 * pad - 6 * gap) / 7
        val month = state.month
        val leading = leadingBlanks(month)
        val rows = (leading + month.lengthOfMonth() + 6) / 7
        val headerHeight = 300f
        val gridTop = headerHeight + pad + 56f
        // Same names/colours as the app: plans are outlines, what you did is the fill, tags are dots.
        val legend = listOf(
            c.mandatory to DayPlan.MANDATORY_OFFICE.label(), c.selfOffice to DayPlan.SELF_OFFICE.label(),
            c.plannedWfh to DayPlan.WFH.label(), c.holiday to DayPlan.HOLIDAY.label(),
            c.office to DayStatus.OFFICE.label(), c.extra to Labels.EXTRA_OFFICE,
            c.wfh to DayStatus.WFH.label(), c.leave to DayStatus.LEAVE.label(),
            c.holidayWork to DayStatus.HOLIDAY_WORK.label(),
            c.prodSupport to Labels.PROD_SUPPORT, c.prodDeployment to Labels.PROD_DEPLOYMENT,
        ).map { it.first.toArgb() to it.second }
        val outlinedInLegend = 4 // first four entries are plans
        val legendTop = gridTop + rows * (cell + gap) + 28f
        val height = (legendTop + (legend.size + 1) / 2 * 56f + pad).toInt()

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(0xFFF5F6F8.toInt())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Header
        paint.shader = LinearGradient(0f, 0f, width.toFloat(), headerHeight, HeroGradient.map { it.toArgb() }.toIntArray(), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, paint)
        paint.shader = null
        paint.color = Color.WHITE
        paint.textSize = 38f
        canvas.drawText("Office plan", pad, 92f, paint)
        paint.typeface = Typeface.DEFAULT_BOLD
        paint.textSize = 68f
        canvas.drawText(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), pad, 172f, paint)
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 36f
        val s = state.stats
        canvas.drawText("${s.mandatoryPlanned} mandatory · ${s.selfPlanned} mine · ${s.wfhPlanned} WFH · ${s.holidays} holidays", pad, 246f, paint)

        // Weekday header (Sunday first)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 30f
        paint.color = 0xFF48455A.toInt()
        SundayFirst.forEachIndexed { i, d ->
            canvas.drawText(d.getDisplayName(TextStyle.SHORT, Locale.getDefault()), pad + i * (cell + gap) + cell / 2, gridTop - 20f, paint)
        }

        // Days: fill = what you did (or a light plan tint if not marked); outline = plan colour.
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 7f }
        for (d in 1..month.lengthOfMonth()) {
            val date = month.atDay(d)
            val day = state.days[date]
            val index = leading + d - 1
            val left = pad + index % 7 * (cell + gap)
            val top = gridTop + index / 7 * (cell + gap)
            val rect = RectF(left, top, left + cell, top + cell)
            val status = day?.dayStatus()
            val plan = effectivePlan(date, day) // Sat & Sun are holidays
            val planC = when (plan) {
                DayPlan.MANDATORY_OFFICE -> c.mandatory
                DayPlan.SELF_OFFICE -> c.selfOffice
                DayPlan.WFH -> c.plannedWfh
                DayPlan.HOLIDAY -> c.holiday
                null -> null
            }
            val (fill, text) = when {
                status == DayStatus.OFFICE -> if (isOfficePlanOn(date, day)) c.office to c.onOffice else c.extra to c.onExtra
                status == DayStatus.WFH -> c.wfh to c.onWfh
                status == DayStatus.LEAVE -> c.leave to c.onLeave
                status == DayStatus.HOLIDAY_WORK -> c.holidayWork to c.onHolidayWork
                planC != null -> planC.copy(alpha = 0.18f) to planC
                else -> androidx.compose.ui.graphics.Color(0xFFE9ECF0) to androidx.compose.ui.graphics.Color(0xFF111827)
            }
            paint.color = Color.WHITE
            canvas.drawRoundRect(rect, 22f, 22f, paint)
            paint.color = fill.toArgb()
            canvas.drawRoundRect(rect, 22f, 22f, paint)
            if (planC != null) {
                ring.color = planC.toArgb()
                val inset = ring.strokeWidth / 2
                canvas.drawRoundRect(RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset), 20f, 20f, ring)
            }
            paint.color = text.toArgb()
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = cell * 0.34f
            canvas.drawText("$d", rect.centerX(), rect.centerY() - (paint.descent() + paint.ascent()) / 2 - if (day?.prodSupport == true || day?.prodDeployment == true) 10f else 0f, paint)
            // Tag dots along the bottom: orange = prod support, lime = deployment
            val tags = listOfNotNull(
                c.prodSupport.takeIf { day?.prodSupport == true },
                c.prodDeployment.takeIf { day?.prodDeployment == true },
            )
            tags.forEachIndexed { i, tagColor ->
                val cx = rect.centerX() + (i - (tags.size - 1) / 2f) * 26f
                paint.color = Color.WHITE
                canvas.drawCircle(cx, rect.bottom - 18f, 11f, paint)
                paint.color = tagColor.toArgb()
                canvas.drawCircle(cx, rect.bottom - 18f, 8f, paint)
            }
        }

        // Legend (two columns)
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 32f
        val columnWidth = (width - 2 * pad) / 2
        legend.forEachIndexed { i, (color, label) ->
            val x = pad + i % 2 * columnWidth
            val y = legendTop + i / 2 * 56f
            if (i < outlinedInLegend) {
                ring.color = color
                canvas.drawRoundRect(RectF(x + 3.5f, y + 3.5f, x + 28.5f, y + 28.5f), 6f, 6f, ring)
            } else if (i >= legend.size - 2) {
                paint.color = color
                canvas.drawCircle(x + 16f, y + 16f, 12f, paint)
            } else {
                paint.color = color
                canvas.drawRoundRect(RectF(x, y, x + 32f, y + 32f), 8f, 8f, paint)
            }
            paint.color = 0xFF48455A.toInt()
            canvas.drawText(label, x + 48f, y + 28f, paint)
        }
        return bitmap
    }
}
