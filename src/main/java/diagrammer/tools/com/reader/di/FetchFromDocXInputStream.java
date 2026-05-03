/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.di;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

/**
 * Used to read a Word 2010 (.docx) file and return a List&lt;String&gt; for processing
 * @author User
 */
public class FetchFromDocXInputStream implements DiagramLoader {

    private final InputStream fileStream;
    private final String filename;
    private final Logger logger;
    private final String description;
    
    public FetchFromDocXInputStream(InputStream fileStream, String filename, String description) {
        this.fileStream = fileStream;
        this.filename = filename;
        this.logger = LogManager.getLogger(FetchFromDocXInputStream.class);
        this.description = description;
    }
    
    @Override
    public List<String> fetchDiagrams() {        
        List<XWPFParagraph> paragraphs; // Raw Word paragraphs
        List<String> diagLines = new ArrayList<>(); // Array for reading the paragraph contents into
        
        // First read everything into a List of Strings
        try(fileStream) {            
            XWPFDocument document = new XWPFDocument(fileStream);
            paragraphs = document.getParagraphs();

            logger.info("Reading lines from Word Document");
            paragraphs.forEach((paragraph) -> {
                diagLines.add(paragraph.getText());
            });
            
            fileStream.close();
            
            logger.debug("File closed");
        } catch (IOException ex) {
            logger.error("IOExcpetion occurred!", ex);
        }
        
        return diagLines;
    }

    @Override
    public String getDescription() {
        return description;
    }
    
    @Override
    public DiagramLoaderResult load() {
        List<String> lines = fetchDiagrams();
        
        return new DiagramLoaderResult(filename, lines);
    }
}
