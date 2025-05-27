/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.factory;

import diagrammer.tools.com.diagram.UnitDiagramHeader;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBeans;
import diagrammer.tools.com.reader.diagram.unit.RawUnitDiagram;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * <p>Takes a <code>List&lt;UnitDiagramHeader&gt;</code> and <code>&lt;UnitDiagramBodyBeans&gt;</code> 
 * and simply iterates over them and places a header and body
 * of the same index in both list into a <code>RawUnitDiagram</code></p>
 * 
 * <p>In a for loop from <code>0</code> to <code>List&lt;UnitDiagramHeader&gt;.size()</code>...</p>
 * 
 * <pre>unitDiagrams.add(new RawCrewDiagram(headers.get(i), bodies.get(i)));</pre>
 * 
 * @author User
 */
public class RawUnitDiagramFactory implements DiagramFactory {

    private final List<UnitDiagramHeader> headers;
    private final List<UnitDiagramBodyBeans> bodies;
    private final Logger logger;
    
    public RawUnitDiagramFactory(List<UnitDiagramHeader> headers, List<UnitDiagramBodyBeans> bodies) {
        this.headers = headers;
        this.bodies = bodies;
        this.logger = LogManager.getLogger(RawUnitDiagramFactory.class);
    }
    
    @Override
    public List<RawUnitDiagram> createDiagrams() {
        if(headers.size() != bodies.size()) {
            String message = "Number of bodies and headers differ: " + headers.size() + " headers with " + bodies.size() + " bodies";
            
            logger.error(message);
            
            throw new IllegalStateException(message);
        };
        
        int i = 0;
        int j = headers.size();
        List<RawUnitDiagram> unitDiagrams = new ArrayList<>();

        while (i < j) {
            unitDiagrams.add(new RawUnitDiagram(headers.get(i), bodies.get(i)));
            i++;
        }
        
        logger.info("Created " + unitDiagrams.size() + " RawUnitDiagrams");

        return unitDiagrams;
    }
}
