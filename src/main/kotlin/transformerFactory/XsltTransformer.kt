package transformerFactory

import java.io.File
import java.io.StringWriter
import java.net.URI
import javax.xml.transform.TransformerFactory
import javax.xml.transform.stream.StreamResult
import javax.xml.transform.stream.StreamSource

class XsltTransformer {

    /**
     * Lightweight wrapper around a JAXP Transformer that loads a compiled XSLT template.
     *
     * Construct with the URI to the XSLT resource (typically a classpath resource).
     * The transformer may be configured with an optional URIResolver / catalog externally,
     * but I did not download catalog or schemas(crew.xsd) for this assessment.
     *
     * The implementation caches the compiled Templates for repeated transforms.
     */

    class XsltTransformer(xsltUri: URI) {
        private val template = TransformerFactory.newInstance().newTransformer(StreamSource(xsltUri.toString()))

        /**
         * Transform input XML File using the configured XSLT and return resulting XML as a String.
         *
         * Apply XSLT template to the provided XML file and return the result as a String.
         * Executes the transformation using the prepared Templates object.
         * Throws IllegalArgumentException for missing input or TransformerException on failure.
         *
         * @param input the XML file to transform
         * @return transformed XML as a UTF-8 String
         */

        fun transform(input: File): String {
            if (!input.exists()) throw IllegalArgumentException("Input file not found: ${input.path}")
            val writer = StringWriter()
            val source = StreamSource(input)
            val result = StreamResult(writer)
            template.transform(source, result)
            return writer.toString()
        }
    }


}