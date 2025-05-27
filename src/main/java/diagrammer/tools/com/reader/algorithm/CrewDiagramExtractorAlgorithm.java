/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.algorithm;

import diagrammer.tools.com.diagram.CrewDiagramHeader;
import diagrammer.tools.com.reader.marshaller.Marshaller;
import diagrammer.tools.com.reader.parsing.splitting.DiagramSplitter;
import diagrammer.tools.com.reader.di.DiagramLoader;
import diagrammer.tools.com.reader.factory.RawCrewDiagramFactory;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import diagrammer.tools.com.reader.diagram.crew.RawCrewDiagram;
import diagrammer.tools.com.reader.parsing.portion.DiagramPortionExtractor;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.MapMessage;

/**
 * <p>
 * Implementation of the algorithm / template used to extract unit diagrams.</p>
 *
 * <p>
 * Can be instantiated directly by supplying the required dependencies, or can
 * be instantiated with CrewDiagramAlgBuilder </p>
 *
 * <p>
 * Below is the constructor:
 * </p>
 * 
 * <pre>
 * public CrewDiagramExtractorAlgorithm(
 *      DiagramLoader diagramLoader, 
 *      DiagramSplitter diagramSplitter, 
 *      StringDiagramExtractor headerExtractor, 
 *      StringDiagramExtractor bodyExtractor, 
 *      Marshaller&lt;List&lt;CrewDiagramHeader&gt;&gt; headerMarshaller, 
 *      Marshaller&lt;List&lt;CrewDiagramBodyBeans&gt;&gt; bodyMarshaller)
 * </pre>
 * @author User
 */
public class CrewDiagramExtractorAlgorithm {

    private final DiagramLoader diagramLoader;
    private final DiagramSplitter diagramSplitter;
    private final DiagramPortionExtractor headerExtractor;
    private final DiagramPortionExtractor bodyExtractor;
    private final Marshaller<List<CrewDiagramHeader>> headerMarshaller;
    private final Marshaller<List<CrewDiagramBodyBeans>> bodyMarshaller;
    private final Logger logger;
    private final MapMessage configLogMessage;

    public CrewDiagramExtractorAlgorithm(DiagramLoader diagramLoader, DiagramSplitter diagramSplitter, DiagramPortionExtractor headerExtractor, DiagramPortionExtractor bodyExtractor, Marshaller<List<CrewDiagramHeader>> headerMarshaller, Marshaller<List<CrewDiagramBodyBeans>> bodyMarshaller) {
        this.diagramLoader = diagramLoader;
        this.diagramSplitter = diagramSplitter;
        this.headerExtractor = headerExtractor;
        this.bodyExtractor = bodyExtractor;
        this.headerMarshaller = headerMarshaller;
        this.bodyMarshaller = bodyMarshaller;
        this.logger = LogManager.getLogger(CrewDiagramExtractorAlgorithm.class);
        this.configLogMessage = createConfigMessage();
    }

    public List<RawCrewDiagram> createDiagrams() {
        logger.info("Algorithm begins");
        logger.info("Create crew diagrams begun");

        // Step one -- get the diagrams from a source (eg a Word document)
        List<String> diagLines = diagramLoader.fetchDiagrams();
        logger.info("Diagrams fetched");

        // Step Two -- Merge the list into a massive string of everything
        String allDiagrams = diagLines.stream().collect(Collectors.joining("\r\n"));
        logger.debug("Diagrams as List<String> joined together into one massive string");

        // Step Three -- Split the diagrams out (eg by regex)
        List<String> diagramStrings = diagramSplitter.splitDiagrams(allDiagrams);
        logger.info("Diagrams split up");

        // Step Four -- Extract the header details from each diagram
        List<List<String>> headers = headerExtractor.extractFromDiagram(diagramStrings);
        logger.info("Headers extracted as Strings");

        // Step Five -- Extract the bodies from each diagram
        List<List<String>> bodies = bodyExtractor.extractFromDiagram(diagramStrings);
        logger.info("Bodies extracted as Strings");

        // Step Six -- Marshal the headers into POJOs
        List<CrewDiagramHeader> marshalledHeaders = headerMarshaller.marshal(headers);
        logger.info("Headers marshalled");

        // Step Seven -- Marshal the bodies into POJOs
        List<CrewDiagramBodyBeans> marshalledBodies = bodyMarshaller.marshal(bodies);
        logger.info("Bodies marshalled");
        
        // Step Eight -- Join the headers and bodies for future processing
        List<RawCrewDiagram> rawDiagrams = new RawCrewDiagramFactory(marshalledHeaders, marshalledBodies).createDiagrams();
        logger.info("Marshalled headers and bodies combined into raw diagrams for processing");

        // Show what we have
        /*rawDiagrams.stream().forEach((diagram) -> {
            logger.info(diagram.getHeader().toString());
            logger.info("\r\n" + diagram.getBody().toString());
        });*/
        
        // Et voila! (No diacritics allowed due to Brexit :()#
        logger.info("Crew diagrams returned");
        logger.info("Algorithm ends");
        
        return rawDiagrams;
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
