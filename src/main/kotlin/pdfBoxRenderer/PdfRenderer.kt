package pdfBoxRenderer

import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDFont
import org.apache.pdfbox.pdmodel.font.PDType0Font
import org.apache.pdfbox.pdmodel.PDPageContentStream
import parser.DocParser
import java.io.File
import java.io.InputStream
import kotlin.math.max

class PdfRenderer {
    /**
     * I set this PdfRenderer to ONLY use embedded TTF fonts (PDType0Font).
     * I'm using free alternatives for Helvetica fonts, which are the LiberationSans ttf files.
     */

    /**
    * Renders a DocumentModel to a PDF file using Apache PDFBox.
    *
    * Responsibilities:
    *  Layout text (headings, paragraphs), warnings (boxed), and simple tables.
    *  Handle pagination and basic text wrapping using font metrics.
    *  Embed requested fonts (via PDType0Font) to ensure consistent metrics & glyph coverage.
    *  Append page numbers and save the final document to disk.
    *
    * This renderer is intentionally minimal: focuses on correct structure and reasonable
    * visual fidelity rather than pixel-perfect reproduction of every style.
    */
    object PdfRenderer {
        private const val MARGIN = 50f
        private const val FONT_SIZE_NORMAL = 11f
        private const val FONT_SIZE_HEADING = 14f
        private const val LINE_HEIGHT = 14f

        /**
         * Render the provided DocumentModel to the given output PDF file.
         *
         * Manages page creation and content streams.
         * Uses configured fonts and sizes; wraps long text to the available width.
         * Attempts to paginate intelligently; if content overflows, starts a new page.
         * Throws IOException on file/write errors.
         *
         * @param docModel input document model to render
         * @param outFile destination PDF file to create/overwrite
         */

        fun render(docModel: DocParser.DocumentModel, outFile: File) {
            PDDocument().use { doc ->
                // Load required fonts from resources (throws helpful error if missing)
                val fontNormal = loadFont(doc, "/fonts/LiberationSans-Regular.ttf")
                val fontBold = loadFont(doc, "/fonts/LiberationSans-Bold.ttf")

                var page = PDPage(PDRectangle.LETTER)
                doc.addPage(page)
                var content = PDPageContentStream(doc, page)
                var cursorY = page.mediaBox.height - MARGIN
                val usableWidth = page.mediaBox.width - 2 * MARGIN

                fun newPage() {
                    content.close()
                    page = PDPage(PDRectangle.LETTER)
                    doc.addPage(page)
                    content = PDPageContentStream(doc, page)
                    cursorY = page.mediaBox.height - MARGIN
                }

                fun ensureSpace(required: Float) {
                    if (cursorY - required < MARGIN) newPage()
                }

                fun drawHeading(text: String) {
                    ensureSpace(FONT_SIZE_HEADING + 8f)
                    content.beginText()
                    content.setFont(fontBold, FONT_SIZE_HEADING)
                    content.newLineAtOffset(MARGIN, cursorY)
                    content.showText(text)
                    content.endText()
                    cursorY -= (FONT_SIZE_HEADING + 8f)
                }

                fun drawParagraph(text: String) {
                    val lines = wrapText(text, fontNormal, FONT_SIZE_NORMAL, usableWidth)
                    for (line in lines) {
                        ensureSpace(LINE_HEIGHT)
                        content.beginText()
                        content.setFont(fontNormal, FONT_SIZE_NORMAL)
                        content.newLineAtOffset(MARGIN, cursorY)
                        content.showText(line)
                        content.endText()
                        cursorY -= LINE_HEIGHT
                    }
                    cursorY -= 4f
                }

                fun drawWarning(text: String) {
                    val boxHeight = 48f
                    ensureSpace(boxHeight + 8f)
                    val boxX = MARGIN
                    val boxTop = cursorY
                    content.addRect(boxX, boxTop - boxHeight, usableWidth, boxHeight)
                    content.stroke()
                    content.beginText()
                    content.setFont(fontBold, FONT_SIZE_NORMAL)
                    content.newLineAtOffset(boxX + 6f, boxTop - 16f)
                    content.showText("WARNING")
                    content.endText()
                    val innerWidth = usableWidth - 12f
                    val lines = wrapText(text, fontNormal, FONT_SIZE_NORMAL, innerWidth)
                    var yText = boxTop - 30f
                    for (line in lines) {
                        if (yText < (boxTop - boxHeight + 8f)) break
                        content.beginText()
                        content.setFont(fontNormal, FONT_SIZE_NORMAL)
                        content.newLineAtOffset(boxX + 6f, yText)
                        content.showText(line)
                        content.endText()
                        yText -= LINE_HEIGHT
                    }
                    cursorY = boxTop - boxHeight - 8f
                }

                fun drawTable(table: DocParser.Block.Table) {
                    val cols = max(1, table.header.size)
                    val colWidth = usableWidth / cols
                    ensureSpace(28f)
                    var x = MARGIN
                    val headerY = cursorY
                    for (h in table.header) {
                        content.beginText()
                        content.setFont(fontBold, FONT_SIZE_NORMAL)
                        content.newLineAtOffset(x + 2f, headerY - 12f)
                        content.showText(h)
                        content.endText()
                        x += colWidth
                    }
                    content.moveTo(MARGIN, headerY - 16f)
                    content.lineTo(MARGIN + usableWidth, headerY - 16f)
                    content.stroke()
                    var rowY = headerY - 26f
                    for (r in table.rows) {
                        ensureSpace(24f)
                        var cx = MARGIN
                        for (c in r) {
                            val wrapped = wrapText(c, fontNormal, FONT_SIZE_NORMAL, colWidth - 6f)
                            var lineY = rowY
                            for (line in wrapped) {
                                if (lineY < MARGIN + 12f) {
                                    newPage()
                                    lineY = cursorY
                                }
                                content.beginText()
                                content.setFont(fontNormal, FONT_SIZE_NORMAL)
                                content.newLineAtOffset(cx + 2f, lineY)
                                content.showText(line)
                                content.endText()
                                lineY -= LINE_HEIGHT
                            }
                            cx += colWidth
                        }
                        rowY -= 22f
                        cursorY = rowY + LINE_HEIGHT
                    }
                    cursorY = rowY - 8f
                }

                // Title
                docModel.meta.title?.takeIf { it.isNotBlank() }?.let { drawHeading(it) }

                // Content
                for (b in docModel.blocks) {
                    when (b) {
                        is DocParser.Block.Heading -> drawHeading(b.text)
                        is DocParser.Block.Paragraph -> drawParagraph(b.text)
                        is DocParser.Block.Warning -> drawWarning(b.text)
                        is DocParser.Block.Table -> drawTable(b)
                    }
                }

                content.close()

                // page numbers
                val totalPages = doc.numberOfPages
                for (i in 0 until totalPages) {
                    val p = doc.getPage(i)
                    PDPageContentStream(doc, p, PDPageContentStream.AppendMode.APPEND, true).use { cs ->
                        cs.beginText()
                        cs.setFont(fontNormal, 9f)
                        val text = "Page ${i + 1} of $totalPages"
                        val tw = fontNormal.getStringWidth(text) / 1000f * 9f
                        val tx = p.mediaBox.width - MARGIN - tw
                        val ty = MARGIN - 20f
                        cs.newLineAtOffset(tx, ty)
                        cs.showText(text)
                        cs.endText()
                    }
                }

                doc.save(outFile)
            }
        }

        private fun loadFont(doc: PDDocument, resourcePath: String): PDFont {
            val stream: InputStream? = PdfRenderer::class.java.getResourceAsStream(resourcePath)
            if (stream == null) {
                throw IllegalStateException(
                    "Required font not found in resources: $resourcePath\n" +
                            "Place your TTF at src/main/resources$resourcePath (e.g. src/main/resources/fonts/Helvetica.ttf) " +
                            "or use a free alternative such as Liberation Sans and name it the same."
                )
            }
            return try {
                PDType0Font.load(doc, stream)
            } catch (ex: Exception) {
                throw IllegalStateException("Failed to load font $resourcePath: ${ex.message}", ex)
            } finally {
                try { stream.close() } catch (_: Exception) {}
            }
        }

        private fun wrapText(text: String, font: PDFont, fontSize: Float, width: Float): List<String> {
            val words = text.trim().split(Regex("\\s+"))
            val lines = mutableListOf<String>()
            var current = StringBuilder()
            for (w in words) {
                val candidate = if (current.isEmpty()) w else "${current} $w"
                val size = font.getStringWidth(candidate) / 1000f * fontSize
                if (size > width && current.isNotEmpty()) {
                    lines.add(current.toString())
                    current = StringBuilder(w)
                } else {
                    if (current.isNotEmpty()) current.append(" ")
                    current.append(w)
                }
            }
            if (current.isNotEmpty()) lines.add(current.toString())
            return lines
        }
    }


}