package com.core2studio.mymanager.data.repository

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.graphics.PathParser
import com.core2studio.mymanager.R
import com.core2studio.mymanager.data.local.entity.Client
import com.core2studio.mymanager.data.local.entity.Order
import com.core2studio.mymanager.data.local.entity.OrderItemDraft
import com.core2studio.mymanager.data.utils.CurrencyUtils
import com.core2studio.mymanager.utils.TaxCalculator
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates flat-design PDF invoices using Android's native PdfDocument API.
 * Saves invoices to the device's Downloads folder.
 */
class InvoiceGenerator(
    private val context: Context
) {

    data class InvoiceResult(
        val fileName: String,
        val uri: Uri
    )

    companion object {
        private const val PAGE_WIDTH = 595  // A4 width in points
        private const val PAGE_HEIGHT = 842 // A4 height in points
        private const val MARGIN = 40f

        // Icon path data (24-unit viewBox). Phone/globe/doc use Feather outline
        // style (drawn stroked) for legibility at small print sizes; email and
        // location keep their solid Material shapes (drawn filled).
        private const val PATH_PHONE =
            "M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"
        private const val PATH_GLOBE =
            "M12 12 m-10 0 a10 10 0 1 0 20 0 a10 10 0 1 0 -20 0 M2 12 L22 12 M12 2 a15.3 15.3 0 0 1 4 10 a15.3 15.3 0 0 1 -4 10 a15.3 15.3 0 0 1 -4 -10 a15.3 15.3 0 0 1 4 -10 z"
        private const val PATH_DOC =
            "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z M14 2V8H20 M16 13H8 M16 17H8 M10 9H8"
        private const val PATH_EMAIL =
            "M20,8L12,13L4,8V6H20M20,4H4A2,2 0 0,0 2,6V18A2,2 0 0,0 4,20H20A2,2 0 0,0 22,18V6A2,2 0 0,0 20,4Z"
        private const val PATH_LOCATION =
            "M12,2A7,7 0 0,1 19,9C19,14.25 12,22 12,22C12,22 5,14.25 5,9A7,7 0 0,1 12,2M12,6.5A2.5,2.5 0 0,0 9.5,9A2.5,2.5 0 0,0 12,11.5A2.5,2.5 0 0,0 14.5,9A2.5,2.5 0 0,0 12,6.5Z"
    }

    // Colors matching Heartwood palette (light mode — PDFs print on white/light stock)
    private val deepSlate = android.graphics.Color.parseColor("#241A0F")
    private val forestGreen = android.graphics.Color.parseColor("#A85D18")
    private val paleMint = android.graphics.Color.parseColor("#FBF7EE")

    // Paint objects
    private val titlePaint = Paint().apply {
        color = forestGreen
        textSize = 28f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    private val headingPaint = Paint().apply {
        color = deepSlate
        textSize = 18f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    private val bodyPaint = Paint().apply {
        color = deepSlate
        textSize = 12f
        typeface = Typeface.DEFAULT
        isAntiAlias = true
    }

    private val smallPaint = Paint().apply {
        color = deepSlate
        textSize = 10f
        typeface = Typeface.DEFAULT
        isAntiAlias = true
    }

    private val boldBodyPaint = Paint().apply {
        color = deepSlate
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    private val amountPaint = Paint().apply {
        color = forestGreen
        textSize = 14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    private val bgPaint = Paint().apply {
        color = paleMint
        style = Paint.Style.FILL
    }

    // Reference-invoice styles
    private val invoiceTitlePaint = Paint().apply {
        color = deepSlate
        textSize = 32f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    private val sectionLabelPaint = Paint().apply {
        color = deepSlate
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        letterSpacing = 0.16f
        isAntiAlias = true
    }

    private val metaLabelPaint = Paint().apply {
        color = deepSlate
        textSize = 10.5f
        typeface = Typeface.DEFAULT
        isAntiAlias = true
    }

    private val metaValuePaint = Paint().apply {
        color = deepSlate
        textSize = 10.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    private val tableHeaderTextPaint = Paint().apply {
        color = deepSlate
        textSize = 11f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    private val rulePaint = Paint().apply {
        color = android.graphics.Color.parseColor("#E3DCCE")
        strokeWidth = 1f
        isAntiAlias = true
    }

    private val redAccent = android.graphics.Color.parseColor("#D32F2F")
    private val redTint = android.graphics.Color.parseColor("#FFEBEE")
    private val redBoxPaint = Paint().apply {
        color = redTint
        style = Paint.Style.FILL
    }
    private val boxLabelPaint = Paint().apply {
        color = deepSlate
        textSize = 14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    private val boxValuePaint = Paint().apply {
        color = forestGreen
        textSize = 16f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    private val balanceLabelPaint = Paint().apply {
        color = redAccent
        textSize = 14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }
    private val balanceValuePaint = Paint().apply {
        color = redAccent
        textSize = 14f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    private val taxNotePaint = Paint().apply {
        color = deepSlate
        textSize = 9f
        typeface = Typeface.DEFAULT
        isAntiAlias = true
    }

    // Icon rendering: paths are drawn directly as PDF vectors (no bitmap rasterization)
    private val iconFillPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val iconStrokePaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        isAntiAlias = true
    }

    private val phonePath = PathParser.createPathFromPathData(PATH_PHONE)
    private val emailPath = PathParser.createPathFromPathData(PATH_EMAIL)
    private val locationPath = PathParser.createPathFromPathData(PATH_LOCATION)
    private val globePath = PathParser.createPathFromPathData(PATH_GLOBE)
    private val docPath = PathParser.createPathFromPathData(PATH_DOC)

    private val appLogoBitmap: Bitmap? by lazy {
        try {
            val raw = BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher_foreground)
                ?: return@lazy null
            val maxSide = 144
            val longest = maxOf(raw.width, raw.height)
            val scaled = if (longest > maxSide) {
                val scale = maxSide.toFloat() / longest
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * scale).toInt().coerceAtLeast(1),
                    (raw.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                raw
            }
            // Flatten onto white so the PDF embeds plain RGB (no alpha soft-mask)
            val opaque = Bitmap.createBitmap(scaled.width, scaled.height, Bitmap.Config.ARGB_8888)
            Canvas(opaque).apply {
                drawColor(android.graphics.Color.WHITE)
                drawBitmap(scaled, 0f, 0f, null)
            }
            opaque
        } catch (e: Exception) {
            null
        }
    }

    private fun drawIcon(
        canvas: Canvas,
        path: Path,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        outline: Boolean = false
    ) {
        canvas.save()
        canvas.translate(x, y)
        val scale = size / 24f
        canvas.scale(scale, scale)
        if (outline) {
            iconStrokePaint.color = color
            canvas.drawPath(path, iconStrokePaint)
        } else {
            iconFillPaint.color = color
            canvas.drawPath(path, iconFillPaint)
        }
        canvas.restore()
    }

    private fun drawAppLogo(canvas: Canvas, x: Float, y: Float, size: Float) {
        val bmp = appLogoBitmap ?: return
        val paint = Paint().apply {
            isAntiAlias = true
            isFilterBitmap = true
        }
        canvas.drawBitmap(bmp, null, RectF(x, y, x + size, y + size), paint)
    }

    private fun drawRight(canvas: Canvas, text: String, rightX: Float, y: Float, paint: Paint) {
        canvas.drawText(text, rightX - paint.measureText(text), y, paint)
    }

    private fun drawTruncated(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        paint: Paint
    ) {
        var t = text
        if (paint.measureText(t) > maxWidth) {
            val ellipsis = "…"
            while (t.isNotEmpty() && paint.measureText(t + ellipsis) > maxWidth) {
                t = t.dropLast(1)
            }
            t = t + ellipsis
        }
        canvas.drawText(t, x, y, paint)
    }

    private fun dashedRule(canvas: Canvas, x1: Float, x2: Float, y: Float, color: Int) {
        val p = Paint().apply {
            strokeWidth = 1f
            this.color = color
            pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
            isAntiAlias = true
        }
        canvas.drawLine(x1, y, x2, y, p)
    }

    private fun prettifyKey(key: String): String = key
        .replace(Regex("(?<=[a-z0-9])(?=[A-Z])"), " ")
        .replace('_', ' ')
        .trim()
        .replaceFirstChar { it.uppercase() }

    /**
     * Generates a PDF invoice for a transaction and saves to Downloads.
     *
     * @param transaction The transaction to invoice
     * @param client The client for this transaction
     * @param productName The name of the associated product (optional)
     * @param businessName The business name from settings
     * @param businessEmail The business email from settings
     * @param businessPhone The business phone from settings
     * @param businessAddress The business address from settings
     * @param businessWebsite The business website from settings
     * @param businessGstin The business GSTIN from settings
     * @param gstEnabled Whether the master GST toggle is enabled (live settings fallback)
     * @param gstPricingMode GST pricing mode fallback: "INCLUSIVE" or "EXCLUSIVE"
     * @param gstRate GST rate fallback (0, 3, 5, 18, 40); order customFields snapshot wins when present
     * @param gstType GST type fallback: "CGST_SGST" or "IGST"
     * @return InvoiceResult with file name and content URI, or null on failure
     */
    fun generateInvoice(
        transaction: Order,
        client: Client,
        productName: String?,
        businessName: String,
        businessEmail: String = "",
        businessPhone: String = "",
        businessAddress: String = "",
        businessWebsite: String = "",
        businessGstin: String = "",
        gstEnabled: Boolean = false,
        gstPricingMode: String = "INCLUSIVE",
        gstRate: Int = 18,
        gstType: String = "CGST_SGST"
    ): InvoiceResult? {
        // Parse custom fields and cart items ONCE at the start
        val customFields = parseCustomFields(transaction.customFields)
        val cartItemsJson = customFields["cartItems"]
        val items = if (cartItemsJson != null) {
            parseCartItems(cartItemsJson)
        } else {
            listOf(CartItemData(
                name = productName ?: "Service/Custom",
                price = transaction.unitPrice,
                quantity = transaction.quantity,
                subtotal = transaction.unitPrice * transaction.quantity
            ))
        }

        // Prefer order-time GST snapshot from customFields; fall back to live settings
        val snapshotRate = customFields["gstRate"]?.toIntOrNull()
        val effectiveGstRate = snapshotRate ?: gstRate
        val effectiveGstType = customFields["gstType"] ?: gstType
        val effectivePricingMode = customFields["gstPricingMode"] ?: gstPricingMode
        // Snapshot present ⇒ GST was active when the order was placed
        val hasGstin = businessGstin.isNotBlank() && (snapshotRate != null || gstEnabled)

        // Totals come from the same engine the checkout screen uses, so the PDF can
        // never disagree with what the user confirmed before saving the order.
        val discountType = customFields["discountType"] ?: "AMOUNT"
        val discountValue = customFields["discountValue"]?.toDoubleOrNull() ?: 0.0

        val pricingMode = TaxCalculator.pricingModeOf(effectivePricingMode)
        val gstTypeEnum = TaxCalculator.gstTypeOf(effectiveGstType)
        val breakdowns = items.map { item ->
            TaxCalculator.calculateLine(
                unitPrice = item.price,
                quantity = item.quantity,
                pricingMode = pricingMode,
                gstRate = effectiveGstRate,
                gstType = gstTypeEnum,
                hasGstin = hasGstin
            )
        }
        val orderTotals = TaxCalculator.calculateOrder(
            items = items.mapIndexed { index, item ->
                OrderItemDraft(
                    id = "invoice_$index",
                    productId = "",
                    productName = item.name,
                    quantity = item.quantity,
                    unitPrice = item.price
                ) to breakdowns[index]
            },
            discountType = discountType,
            discountValue = discountValue,
            pricingMode = pricingMode
        )

        val subtotal = orderTotals.subtotal
        val discountAmount = orderTotals.discountAmount
        val totalCgst = orderTotals.totalCgst
        val totalSgst = orderTotals.totalSgst
        val totalIgst = orderTotals.totalIgst
        val totalTax = orderTotals.totalTax
        val grandTotal = orderTotals.grandTotal
        val roundedGrandTotal = orderTotals.roundedGrandTotal
        val roundOffAmount = orderTotals.roundOffAmount

        // Percent labels come from the configured rate, not from reverse-calculating
        // tax / subtotal, which is wrong whenever a discount is applied.
        val halfRate = effectiveGstRate / 2
        val cgstPercent = if (effectiveGstType == "CGST_SGST") halfRate else 0
        val sgstPercent = if (effectiveGstType == "CGST_SGST") halfRate else 0
        val igstPercent = if (effectiveGstType == "IGST") effectiveGstRate else 0
        val referenceNumber = customFields["referenceNumber"] ?: ""

        // ---- Invoice meta (computed before drawing so the header can use it) ----
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val invoiceDate = dateFormat.format(Date(transaction.date))
        val yearMonth = SimpleDateFormat("yyyyMM", Locale.getDefault()).format(Date(transaction.date))
        val seq = String.format(Locale.US, "%04d", kotlin.math.abs(transaction.id.hashCode() % 10000))
        val invoiceNumber = "$yearMonth-$seq"

        val rightEdge = PAGE_WIDTH - MARGIN
        val contentBottom = PAGE_HEIGHT - 95f
        val currencyCode = CurrencyUtils.loadCurrencyCode(context)
        fun money(v: Double) = CurrencyUtils.formatCurrency(v, currencyCode)
        val bizName = businessName.ifEmpty { "MyManager" }

        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(
            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        )
        var canvas = page.canvas

        // ---- Items table geometry ----
        val numX = MARGIN
        val itemX = MARGIN + 26f
        val qtyRight = MARGIN + 280f
        val priceRight = MARGIN + 390f
        val amtRight = rightEdge
        val rowHeight = 26f
        val splitX = MARGIN + 300f
        val colRightX = splitX + 16f

        var y = 206f

        fun drawFooter() {
            canvas.drawLine(MARGIN, PAGE_HEIGHT - 62f, rightEdge, PAGE_HEIGHT - 62f, rulePaint)
            canvas.drawText(
                "Thank you for your business!",
                MARGIN,
                PAGE_HEIGHT - 44f,
                boldBodyPaint
            )
            canvas.drawText(
                "If you have any questions, feel free to contact us.",
                MARGIN,
                PAGE_HEIGHT - 28f,
                smallPaint
            )
            drawRight(canvas, "Generated by MyManager", rightEdge - 24f, PAGE_HEIGHT - 36f, smallPaint)
            drawAppLogo(canvas, rightEdge - 18f, PAGE_HEIGHT - 49f, 18f)
        }

        fun endPage() {
            drawFooter()
            document.finishPage(page)
        }

        fun drawTableHeader() {
            canvas.drawRect(MARGIN - 5f, y - 15f, rightEdge + 5f, y + 7f, bgPaint)
            canvas.drawText("#", numX, y, tableHeaderTextPaint)
            canvas.drawText("Item", itemX, y, tableHeaderTextPaint)
            drawRight(canvas, "Qty", qtyRight, y, tableHeaderTextPaint)
            drawRight(canvas, "Price", priceRight, y, tableHeaderTextPaint)
            drawRight(canvas, "Amount", amtRight, y, tableHeaderTextPaint)
            y += rowHeight
        }

        fun startNewPage(drawTable: Boolean = true) {
            endPage()
            pageNumber++
            page = document.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            )
            canvas = page.canvas
            drawAppLogo(canvas, MARGIN, MARGIN - 1f, 14f)
            canvas.drawText(bizName, MARGIN + 18f, MARGIN + 11f, boldBodyPaint)
            drawRight(canvas, "INVOICE - $invoiceNumber", rightEdge, MARGIN + 11f, metaValuePaint)
            canvas.drawLine(MARGIN, MARGIN + 20f, rightEdge, MARGIN + 20f, rulePaint)
            y = MARGIN + 40f
            if (drawTable) drawTableHeader()
        }

        // --- Header: brand block (left) ---
        drawTruncated(canvas, bizName, MARGIN, 62f, 280f, titlePaint)
        var contactY = 84f
        val iconSize = 13f
        fun contactRow(icon: Path, outline: Boolean, text: String) {
            if (text.isBlank()) return
            drawIcon(canvas, icon, MARGIN, contactY - 11f, iconSize, deepSlate, outline)
            drawTruncated(canvas, text, MARGIN + 19f, contactY, 250f, bodyPaint)
            contactY += 17f
        }
        contactRow(phonePath, true, businessPhone)
        contactRow(emailPath, false, businessEmail)
        contactRow(locationPath, false, businessAddress)
        contactRow(globePath, true, businessWebsite)
        if (hasGstin && businessGstin.isNotBlank()) {
            contactRow(docPath, true, "GSTIN: $businessGstin")
        }

        // --- Header: title + meta block (right) ---
        drawRight(canvas, "INVOICE", rightEdge, 68f, invoiceTitlePaint)
        canvas.drawLine(rightEdge - 231f, 84f, rightEdge - 231f, 168f, rulePaint)
        val metaLabelX = rightEdge - 215f
        val metaColonX = metaLabelX + 92f
        val metaValueX = metaLabelX + 104f
        var metaY = 94f
        fun metaRow(label: String, value: String) {
            if (value.isBlank()) return
            canvas.drawText(label, metaLabelX, metaY, metaLabelPaint)
            canvas.drawText(":", metaColonX, metaY, metaLabelPaint)
            drawTruncated(canvas, value, metaValueX, metaY, rightEdge - metaValueX, metaValuePaint)
            metaY += 15f
        }
        metaRow("Invoice No", invoiceNumber)
        metaRow("Order ID", transaction.orderId)
        metaRow("Issue Date", invoiceDate)
        // TODO(due date): enable this row once Order gains a due-date field — hidden for now.
        // metaRow("Due Date", dueDate)
        metaRow("Ref", referenceNumber)

        // --- Status pill ---
        val statusText = when (transaction.status) {
            "COMPLETED" -> "PAID"
            "PARTIAL" -> "PARTIALLY PAID"
            else -> "PAYMENT PENDING"
        }
        val statusColor = when (transaction.status) {
            "COMPLETED" -> android.graphics.Color.parseColor("#388E3C")
            "PARTIAL" -> android.graphics.Color.parseColor("#F57C00")
            else -> redAccent
        }
        val statusBgColor = when (transaction.status) {
            "COMPLETED" -> android.graphics.Color.parseColor("#E8F5E9")
            "PARTIAL" -> android.graphics.Color.parseColor("#FFF3E0")
            else -> redTint
        }
        val statusPaint = Paint().apply {
            color = statusColor
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val statusBgPaint = Paint().apply {
            color = statusBgColor
            style = Paint.Style.FILL
        }
        val statusDotPaint = Paint().apply {
            color = statusColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val pillH = 22f
        val pillW = statusPaint.measureText(statusText) + 42f
        val pillX = rightEdge - pillW
        val pillY = 150f
        canvas.drawRoundRect(RectF(pillX, pillY, pillX + pillW, pillY + pillH), 11f, 11f, statusBgPaint)
        canvas.drawCircle(pillX + 14f, pillY + pillH / 2f, 4.5f, statusDotPaint)
        canvas.drawText(statusText, pillX + 25f, pillY + 15.5f, statusPaint)

        // --- Header rule ---
        canvas.drawLine(MARGIN, 182f, rightEdge, 182f, rulePaint)

        // --- Bill To ---
        canvas.drawText("BILL TO", MARGIN, y, sectionLabelPaint)
        y += 24f
        drawTruncated(canvas, client.name, MARGIN, y, rightEdge - MARGIN, headingPaint)
        y += 20f
        if (client.phone.isNotBlank()) {
            drawIcon(canvas, phonePath, MARGIN, y - 11f, 12f, deepSlate, true)
            drawTruncated(canvas, client.phone, MARGIN + 18f, y, rightEdge - MARGIN - 18f, bodyPaint)
            y += 16f
        }
        if (client.email.isNotBlank()) {
            drawIcon(canvas, emailPath, MARGIN, y - 11f, 12f, deepSlate, false)
            drawTruncated(canvas, client.email, MARGIN + 18f, y, rightEdge - MARGIN - 18f, bodyPaint)
            y += 16f
        }
        if (client.address.isNotBlank()) {
            drawIcon(canvas, locationPath, MARGIN, y - 11f, 12f, deepSlate, false)
            drawTruncated(canvas, client.address, MARGIN + 18f, y, rightEdge - MARGIN - 18f, bodyPaint)
            y += 16f
        }
        y += 6f
        canvas.drawLine(MARGIN, y, rightEdge, y, rulePaint)
        y += 24f

        // --- Items table ---
        drawTableHeader()

        fun drawRow(index: Int, name: String, qty: Int, price: Double, amount: Double) {
            if (y + 10f > contentBottom) startNewPage()
            canvas.drawText("$index", numX, y, boldBodyPaint)
            drawTruncated(canvas, name, itemX, y, qtyRight - 30f - itemX, boldBodyPaint)
            drawRight(canvas, "$qty", qtyRight, y, bodyPaint)
            drawRight(canvas, money(price), priceRight, y, bodyPaint)
            drawRight(canvas, money(amount), amtRight, y, bodyPaint)
            canvas.drawLine(MARGIN, y + 10f, rightEdge, y + 10f, rulePaint)
            y += rowHeight
        }

        var rowIndex = 1
        for (item in items) {
            drawRow(rowIndex, item.name, item.quantity, item.price, item.subtotal)
            rowIndex++
        }
        y += 4f

        // --- Bottom block: split check (details left / totals right) ---
        val internalKeys = setOf(
            "cartItems", "discountType", "discountValue",
            "gstRate", "gstType", "gstPricingMode", "referenceNumber"
        )
        val otherFields = customFields.filterKeys { it !in internalKeys }
        val leftRowCount = otherFields.size + (if (transaction.notes.isNotBlank()) 1 else 0)
        val leftHeight = 46f + leftRowCount * 16f + 48f
        val bottomHeight = maxOf(240f, leftHeight)
        if (y + bottomHeight > contentBottom) startNewPage(drawTable = false)

        val blockTop = y

        // Right column: totals
        var rightY = blockTop + 14f
        canvas.drawText("Subtotal", colRightX, rightY, bodyPaint)
        drawRight(canvas, money(subtotal), rightEdge, rightY, bodyPaint)
        rightY += 17f

        if (discountAmount > 0) {
            val discountLabel =
                if (discountType == "PERCENT") "Discount (${discountValue.toInt()}%)" else "Discount"
            canvas.drawText(discountLabel, colRightX, rightY, bodyPaint)
            drawRight(canvas, "- " + money(discountAmount), rightEdge, rightY, bodyPaint)
            rightY += 17f
        }

        if (hasGstin && totalTax > 0) {
            dashedRule(canvas, colRightX, rightEdge, rightY - 6f, rulePaint.color)
            rightY += 10f
            if (effectiveGstType == "CGST_SGST") {
                canvas.drawText("CGST (${cgstPercent}%)", colRightX, rightY, bodyPaint)
                drawRight(canvas, money(totalCgst), rightEdge, rightY, bodyPaint)
                rightY += 17f
                canvas.drawText("SGST (${sgstPercent}%)", colRightX, rightY, bodyPaint)
                drawRight(canvas, money(totalSgst), rightEdge, rightY, bodyPaint)
                rightY += 17f
            } else {
                canvas.drawText("IGST (${igstPercent}%)", colRightX, rightY, bodyPaint)
                drawRight(canvas, money(totalIgst), rightEdge, rightY, bodyPaint)
                rightY += 17f
            }
            dashedRule(canvas, colRightX, rightEdge, rightY - 6f, rulePaint.color)
            rightY += 12f
            canvas.drawText("Total Tax", colRightX, rightY, boldBodyPaint)
            drawRight(canvas, money(totalTax), rightEdge, rightY, amountPaint)
            rightY += 14f
            val taxNote = if (pricingMode == TaxCalculator.PricingMode.INCLUSIVE) {
                "(Tax inclusive)"
            } else {
                "(Tax exclusive)"
            }
            canvas.drawText(taxNote, colRightX, rightY, taxNotePaint)
            rightY += 16f
        }

        if (roundOffAmount != 0.0) {
            canvas.drawText("Round Off", colRightX, rightY, bodyPaint)
            drawRight(canvas, money(roundOffAmount), rightEdge, rightY, bodyPaint)
            rightY += 17f
        }

        canvas.drawRoundRect(
            RectF(splitX + 8f, rightY - 16f, rightEdge + 6f, rightY + 11f),
            8f, 8f, bgPaint
        )
        canvas.drawText("Grand Total", colRightX, rightY, boxLabelPaint)
        drawRight(canvas, money(roundedGrandTotal.toDouble()), rightEdge, rightY, boxValuePaint)
        rightY += 26f

        canvas.drawText("Amount Paid", colRightX, rightY, bodyPaint)
        drawRight(canvas, money(transaction.paidAmount), rightEdge, rightY, bodyPaint)
        rightY += 22f

        val balance = roundedGrandTotal.toDouble() - transaction.paidAmount
        canvas.drawRoundRect(
            RectF(splitX + 8f, rightY - 16f, rightEdge + 6f, rightY + 11f),
            8f, 8f, if (balance > 0) redBoxPaint else bgPaint
        )
        canvas.drawText(
            "Balance Due",
            colRightX,
            rightY,
            if (balance > 0) balanceLabelPaint else boxLabelPaint
        )
        drawRight(
            canvas,
            money(balance),
            rightEdge,
            rightY,
            if (balance > 0) balanceValuePaint else boxValuePaint
        )
        rightY += 24f

        // Left column: additional details + payment method
        var leftY = blockTop + 14f
        val leftColonX = MARGIN + 108f
        val leftValueX = leftColonX + 12f
        val leftValueMax = splitX - 16f - leftValueX
        if (otherFields.isNotEmpty() || transaction.notes.isNotBlank()) {
            canvas.drawText("ADDITIONAL DETAILS", MARGIN, leftY, sectionLabelPaint)
            leftY += 8f
            canvas.drawLine(MARGIN, leftY, splitX - 16f, leftY, rulePaint)
            leftY += 16f
            for ((key, value) in otherFields) {
                drawTruncated(canvas, prettifyKey(key), MARGIN, leftY, 96f, smallPaint)
                canvas.drawText(":", leftColonX, leftY, metaLabelPaint)
                drawTruncated(canvas, value, leftValueX, leftY, leftValueMax, bodyPaint)
                leftY += 16f
            }
            if (transaction.notes.isNotBlank()) {
                drawTruncated(canvas, "Notes", MARGIN, leftY, 96f, smallPaint)
                canvas.drawText(":", leftColonX, leftY, metaLabelPaint)
                drawTruncated(canvas, transaction.notes, leftValueX, leftY, leftValueMax, bodyPaint)
                leftY += 16f
            }
            leftY += 14f
        } else {
            leftY += 6f
        }
        canvas.drawText("PAYMENT METHOD", MARGIN, leftY, sectionLabelPaint)
        leftY += 8f
        canvas.drawLine(MARGIN, leftY, splitX - 16f, leftY, rulePaint)
        leftY += 18f
        drawTruncated(
            canvas,
            transaction.paymentMethod.ifBlank { "-" },
            MARGIN,
            leftY,
            splitX - 16f - MARGIN,
            boldBodyPaint
        )
        leftY += 10f

        // Vertical divider between the two columns
        val blockBottom = maxOf(rightY, leftY)
        canvas.drawLine(splitX, blockTop, splitX, blockBottom, rulePaint)
        y = blockBottom + 16f

        endPage()

        val fileName = "MyManager_Invoice_${invoiceNumber}_${System.currentTimeMillis()}.pdf"

        return try {
            // Save to cache for opening/previewing
            val cacheDir = File(context.cacheDir, "shared_invoices")
            cacheDir.mkdirs()
            val cacheFile = File(cacheDir, fileName)
            FileOutputStream(cacheFile).use { outputStream ->
                document.writeTo(outputStream)
            }

            val cacheUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )

            // Save to Downloads (reuse document bytes from cache file)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }

                val downloadsUri = context.contentResolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    contentValues
                )

                downloadsUri?.let { uri ->
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        cacheFile.inputStream().use { inputStream ->
                            inputStream.copyTo(outputStream)
                        }
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                )
                val file = File(downloadsDir, fileName)
                cacheFile.copyTo(file, overwrite = true)
            }

            document.close()
            InvoiceResult(fileName, cacheUri)
        } catch (e: Exception) {
            document.close()
            null
        }
    }

    // Helper data class for cart items
    data class CartItemData(
        val name: String,
        val price: Double,
        val quantity: Int,
        val subtotal: Double
    )

    // Helper function to parse custom fields JSON
    fun parseCustomFields(json: String): Map<String, String> {
        return try {
            Json.decodeFromString<Map<String, String>>(json)
        } catch (e: Exception) {
            emptyMap()
        }
    }

    // Helper function to parse cart items JSON
    fun parseCartItems(json: String): List<CartItemData> {
        return try {
            val items = Json.decodeFromString<List<Map<String, String>>>(json)
            items.mapNotNull { item ->
                val name = item["productName"] ?: return@mapNotNull null
                val price = item["price"]?.toDoubleOrNull() ?: 0.0
                val quantity = item["quantity"]?.toIntOrNull() ?: 1
                val subtotal = item["subtotal"]?.toDoubleOrNull() ?: (price * quantity)
                CartItemData(name, price, quantity, subtotal)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}