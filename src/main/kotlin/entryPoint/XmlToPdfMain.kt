package entryPoint

import parser.DocParser
import pdfBoxRenderer.PdfRenderer
import transformerFactory.XsltTransformer
import java.io.File



/**
 * Application entry point for the XML → PDF converter.
 *
 * Responsibilities:
 *  Validate command line arguments (input XML path and output PDF path).
 *  Locate the XSLT resource shipped with the app.
 *  Coordinate the conversion pipeline: apply XSLT, parse the transformed XML,
 *  and delegate rendering to the PDF renderer.
 *
 */

object XmlToPdfMain {

    /**
     * Main method invoked by the JVM.
     *
     * Expected args:
     *   args[0]: path to input XML file
     *   args[1]: path to output PDF file
     *
     * This method:
     *  1. checks args and file existence.
     *  2. constructs XsltTransformer and transforms the XML.
     *  3. parses the transformed XML into a model via DocParser.
     *  4. renders the model to PDF via PdfRenderer.
     *  5. reports success or prints a clear error on failure.
     */

    @JvmStatic  //top-level main function
    fun main(args: Array<String>) {
        if (args.size < 2) {
            println("Usage: XmlToPdfMain <input-xml> <output-pdf>")
            return
        }
        val inputXml = File(args[0])
        val outputPdf = File(args[1])

        try {
            val xsltPath = XmlToPdfMain::class.java.getResource("/s1000d-to-simple.xslt")?.toURI()
                ?: throw IllegalStateException("XSLT resource not found")

            val transformer = XsltTransformer.XsltTransformer(xsltPath)
            val transformedXml = transformer.transform(inputXml)

            val doc = DocParser.DocParser.parse(transformedXml)
            PdfRenderer.PdfRenderer.render(doc, outputPdf)
            println("PDF generated: ${outputPdf.absolutePath}")
        } catch (ex: Exception) {
            System.err.println("Error: ${ex.message}")
            ex.printStackTrace()
        }
    }


}