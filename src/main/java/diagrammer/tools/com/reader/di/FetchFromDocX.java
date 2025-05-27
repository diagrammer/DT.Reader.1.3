/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.di;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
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
public class FetchFromDocX implements DiagramLoader {

    private final String pathToFile;
    private final Logger logger;
    private final String description;
    
    public FetchFromDocX(String pathToFile, String description) {
        this.pathToFile = pathToFile;
        this.logger = LogManager.getLogger(FetchFromDocX.class);
        this.description = description;
    }
    
    @Override
    public List<String> fetchDiagrams() {
        File file = new File(pathToFile);
        
        List<XWPFParagraph> paragraphs; // Raw Word paragraphs
        List<String> diagLines = new ArrayList<>(); // Array for reading the paragraph contents into
        
        // First read everything into a List of Strins
        try(InputStream fis = new FileInputStream(file.getAbsolutePath())) {
            // Read it into a document
            logger.debug("Opening file " + pathToFile);
            
            XWPFDocument document = new XWPFDocument(fis);
            paragraphs = document.getParagraphs();

            logger.info("Reading lines from Word Document");
            paragraphs.forEach((paragraph) -> {
                diagLines.add(paragraph.getText());
            });
            
            fis.close();
            logger.debug("File closed");
        } catch (FileNotFoundException ex) {
            logger.error("File not found!", ex);
        } catch (IOException ex) {
            logger.error("IOExcpetion occurred!", ex);
        }
        
        return diagLines;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
