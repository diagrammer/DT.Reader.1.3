/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.factory;

import diagrammer.tools.com.diagram.CrewDiagramHeader;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import diagrammer.tools.com.reader.diagram.crew.RawCrewDiagram;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * <p>Takes a <code>List&lt;CrewDiagramHeader&gt;</code> and <code>&lt;CrewDiagramBodyBeans&gt;</code> 
 * and simply iterates over them and places a header and body
 * of the same index in both list into a <code>RawCrewDiagram</code></p>
 * 
 * <p>In a for loop from <code>0</code> to <code>List&lt;CrewDiagramHeader&gt;.size()</code>...</p>
 * 
 * <pre>crewDiagrams.add(new RawCrewDiagram(headers.get(i), bodies.get(i)));</pre>
 * 
 * @author User
 */
public class RawCrewDiagramFactory implements DiagramFactory<RawCrewDiagram> {

    private final List<CrewDiagramHeader> headers;
    private final List<CrewDiagramBodyBeans> bodies;
    private final Logger logger;

    public RawCrewDiagramFactory(List<CrewDiagramHeader> headers, List<CrewDiagramBodyBeans> bodies) {
        this.headers = headers;
        this.bodies = bodies;
        this.logger = LogManager.getLogger(RawCrewDiagramFactory.class);
    }
    
    @Override
    public List<RawCrewDiagram> createDiagrams() {
        if(headers.size() != bodies.size()) {
            logger.error("Quantity of headers and bodies differ ( " + headers.size() + " and " + bodies.size() + ")");
            
            throw new IllegalStateException("Quantity of headers and bodies differ ( " + headers.size() + " and " + bodies.size() + ")");
        }
        
        int i = 0;
        int j = headers.size();
        List<RawCrewDiagram> crewDiagrams = new ArrayList<>();

        while (i < j) {
            crewDiagrams.add(new RawCrewDiagram(headers.get(i), bodies.get(i)));
            i++;
        }

        return crewDiagrams;
    }
}
