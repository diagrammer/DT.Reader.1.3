/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.algorithm;

import diagrammer.tools.com.diagram.UnitDiagramHeader;
import diagrammer.tools.com.reader.marshaller.Marshaller;
import diagrammer.tools.com.reader.factory.RawUnitDiagramFactory;
import diagrammer.tools.com.reader.parsing.splitting.DiagramSplitter;
import diagrammer.tools.com.reader.di.DiagramLoader;
import diagrammer.tools.com.reader.di.DiagramLoaderResult;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBeans;
import diagrammer.tools.com.reader.diagram.unit.RawUnitDiagram;
import diagrammer.tools.com.reader.parsing.portion.DiagramPortionExtractor;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.NotImplementedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.MapMessage;

/**
 * <p>Implementation of the algorithm / template used to extract unit diagrams.</p>
 * 
 * <p>Can be instantiated directly by supplying the required dependencies, or can be instantiated with UnitDiagramAlgBuilder </p>
 * 
 * <p>Below is the constructor:</p>
 * 
 * <pre>
 * public UnitDiagramExtractorAlgorithm(
 *      DiagramLoader diagramLoader, 
 *      DiagramSplitter diagramSplitter, 
 *      StringDiagramExtractor headerExtractor, 
 *      StringDiagramExtractor bodyExtractor, 
 *      Marshaller&lt;List&lt;UnitDiagramHeader&gt;&gt; headerMarshaller, 
 *      Marshaller&lt;List&lt;UnitDiagramBodyBeans&gt;&gt; bodyMarshaller
 * )
 * </pre>
 * 
 * @author User
 */
public class UnitDiagramExtractorAlgorithm {
    private final DiagramLoader diagramLoader;
    private final DiagramSplitter diagramSplitter;
    private final DiagramPortionExtractor headerExtractor;
    private final DiagramPortionExtractor bodyExtractor;
    private final Marshaller<List<UnitDiagramHeader>> headerMarshaller;
    private final Marshaller<List<UnitDiagramBodyBeans>> bodyMarshaller;
    private final Logger logger;
    private final MapMessage configLogMessage;

    public UnitDiagramExtractorAlgorithm(DiagramLoader diagramLoader, DiagramSplitter diagramSplitter, DiagramPortionExtractor headerExtractor, DiagramPortionExtractor bodyExtractor, Marshaller<List<UnitDiagramHeader>> headerMarshaller, Marshaller<List<UnitDiagramBodyBeans>> bodyMarshaller) {
        this.diagramLoader = diagramLoader;
        this.diagramSplitter = diagramSplitter;
        this.headerExtractor = headerExtractor;
        this.bodyExtractor = bodyExtractor;
        this.headerMarshaller = headerMarshaller;
        this.bodyMarshaller = bodyMarshaller;
        this.logger = LogManager.getLogger(UnitDiagramExtractorAlgorithm.class);
        this.configLogMessage = createConfigMessage();
    }
    
    /**
     * Performs the work with the supplied dependencies!
     * @return 
     */
    
    private DiagramLoaderResult diagramLoaderResult;
    
    public List<RawUnitDiagram> createDiagrams() {
        logger.info("Algorithm begins for units");
        
        // Step one
        List<String> diagLines;
        
        try {
            diagramLoaderResult = diagramLoader.load();
            diagLines = diagramLoaderResult.lines();
        } catch (NotImplementedException e) {
            // Use legacy method for now
            logger.warn("Using legacy DiagramLoader::fetchDiagrams method!");
            diagLines = diagramLoader.fetchDiagrams();
        }
        
        logger.info("Diagrams fetched");
        
        // Step Two
        String allDiagrams = diagLines.stream().collect(Collectors.joining("\r\n"));
        logger.debug("Diagrams as List<String> joined together into one massive string");
        
        // Step Three -- Put into FullDiagramString object?
        List<String> diagramStrings = diagramSplitter.splitDiagrams(allDiagrams);
        logger.info("Diagrams split up");
        
        // Step Four -- encapsulate List<String> into a DiagramFragment object?
        List<List<String>> headers = headerExtractor.extractFromDiagram(diagramStrings);
        logger.info("Headers extracted as Strings");
        
        // Step Five -- encapsulate List<String> into a DiagramFragment object?
        List<List<String>> bodies = bodyExtractor.extractFromDiagram(diagramStrings);
        logger.info("Bodies extracted as Strings");
        
        // Step Six
        List<UnitDiagramHeader> parsedHeaders = headerMarshaller.marshal(headers);
        logger.info("Headers marshalled");
        
        // Step Seven
        List<UnitDiagramBodyBeans> parsedBodies = bodyMarshaller.marshal(bodies);
        logger.info("Bodies marshalled");
        
        // Step Eight
        List<RawUnitDiagram> rawDiagrams = new RawUnitDiagramFactory(parsedHeaders, parsedBodies).createDiagrams();
        logger.info("Marshalled headers and bodies combined into raw diagrams for processing");
        
        // Et voila! (No diacritics due to Brexit :()
        return rawDiagrams;
    }
    
    public DiagramLoaderResult getDiagramLoaderResult() {
        return diagramLoaderResult;
    }
    
    public MapMessage getConfigurationLogMessage() {
        return configLogMessage;
    }

    private MapMessage createConfigMessage() {
        MapMessage message = new MapMessage();
        
        message.put("Diagram Loader   ", diagramLoader.getDescription());
        message.put("Diagram Splitter ", diagramSplitter.getDescription());
        message.put("Header Extractor ", headerExtractor.getDescription());
        message.put("Body Extractor   ", bodyExtractor.getDescription());
        message.put("Header Marshaller", headerMarshaller.getDescription());
        message.put("Body   Marshaller", bodyMarshaller.getDescription());

        return message;
    }
}
