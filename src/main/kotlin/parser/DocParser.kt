package parser

import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Parses the simplified XML produced by the XSLT into an in-memory DocumentModel.
 *
 * Responsibilities:
 *   Consume the normalized XML string (XSLT output) and produce a stable model
 *   representing metadata, sections, paragraphs, warnings, and tables.
 *   Keep the parsing logic simple (trim text, ignore empty nodes).
 *   Provide a single parse(...) entrypoint used by the application.
 *
 * The resulting DocumentModel is intentionally simple to make rendering straightforward.
 */

class DocParser {
    // simple model
    data class DocumentModel(val meta: Meta, val blocks: List<Block>)
    data class Meta(val title: String?, val date: String?, val identifier: String?)
    sealed class Block {
        data class Heading(val text: String): Block()
        data class Paragraph(val text: String): Block()
        data class Warning(val text: String): Block()
        data class Table(val title: String?, val header: List<String>, val rows: List<List<String>>): Block()
    }



    object DocParser {
        /**
         * Parse the transformed XML (as a String) into a DocumentModel.
         *
         * Uses a namespace-aware DOM builder (or equivalent) to parse input.
         * Extracts metadata (title, date, identifier) and a linear list of blocks.
         * Normalizes whitespace and performs minimal validation.
         *
         * @param xml transformed XML produced by the XSLT
         * @return a DocumentModel instance ready for rendering
         */

        fun parse(xml: String): DocumentModel {
            val dbf = DocumentBuilderFactory.newInstance()
            dbf.isNamespaceAware = false
            val db = dbf.newDocumentBuilder()
            val doc = db.parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
            val root = doc.documentElement

            val metaNode = root.getElementsByTagName("meta").item(0) as? Element
            val meta = Meta(
                title = metaNode?.getElementsByTagName("title")?.item(0)?.textContent,
                date = metaNode?.getElementsByTagName("date")?.item(0)?.textContent,
                identifier = metaNode?.getElementsByTagName("identifier")?.item(0)?.textContent
            )

            val blocks = mutableListOf<Block>()
            // The XSLT outputs <section>, <para>, <warning>, <table>
            val children = root.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i)
                if (node is Element && node.tagName == "section") {
                    val heading = node.getElementsByTagName("heading")?.item(0)?.textContent
                    if (!heading.isNullOrBlank()) blocks.add(Block.Heading(heading.trim()))
                    val paraNodes = node.getElementsByTagName("para")
                    for (j in 0 until paraNodes.length) {
                        val t = paraNodes.item(j).textContent.trim()
                        if (t.isNotEmpty()) blocks.add(Block.Paragraph(t))
                    }
                    val warnNodes = node.getElementsByTagName("warning")
                    for (j in 0 until warnNodes.length) {
                        val t = warnNodes.item(j).textContent.trim()
                        if (t.isNotEmpty()) blocks.add(Block.Warning(t))
                    }
                    val tableNodes = node.getElementsByTagName("table")
                    for (j in 0 until tableNodes.length) {
                        val elt = tableNodes.item(j) as Element
                        val title = elt.getElementsByTagName("title")?.item(0)?.textContent
                        val headers = mutableListOf<String>()
                        val headerEl = elt.getElementsByTagName("header")?.item(0) as? Element
                        headerEl?.getElementsByTagName("col")?.let { cols ->
                            for (k in 0 until cols.length) headers.add(cols.item(k).textContent.trim())
                        }
                        val rows = mutableListOf<List<String>>()
                        val rowNodes = elt.getElementsByTagName("row")
                        for (k in 0 until rowNodes.length) {
                            val rowEl = rowNodes.item(k) as Element
                            val cells = rowEl.getElementsByTagName("cell")
                            val row = mutableListOf<String>()
                            for (c in 0 until cells.length) row.add(cells.item(c).textContent.trim())
                            rows.add(row)
                        }
                        blocks.add(Block.Table(title, headers, rows))
                    }
                }
            }
            return DocumentModel(meta, blocks)
        }
    }

}