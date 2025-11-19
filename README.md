In this assessment, I am developing a kotlin based XML to PDF converter.

Details: 
Use S1000D Issue 4.1/ BIKE_[4.1]_DMC-S1000DBIKE-AAA-D00-00-00-00AA-043A-A_008-00_EN-US.pdf (attached) as an example and convert DMC-S1000DBIKE-AAA-D00-00-00-00AA-043A-A_008-00_EN-US.XML (attached) to the above PDF as close as possible by authoring XSLT and using Apache PDFBox java libs to run XML-to-PDF conversions. 

s1000d XML format details:
 https://s1000d.org/

 Overview:

 What we want to do in this application is...

     *  1. checks args and file existence,
     *  2. constructs XsltTransformer and transforms the XML,
     *  3. parses the transformed XML into a model via DocParser,
     *  4. renders the model to PDF via PdfRenderer,
     *  5. reports success or prints a clear error on failure.
