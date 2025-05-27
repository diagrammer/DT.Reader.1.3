/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.diagram.crew;

import diagrammer.tools.com.diagram.CrewDiagramHeader;

/**
 *
 * @author User
 */
public class RawCrewDiagram {
    private final CrewDiagramHeader header;
    private final CrewDiagramBodyBeans body;

    public RawCrewDiagram(CrewDiagramHeader header, CrewDiagramBodyBeans body) {
        this.header = header;
        this.body = body;
    }

    /**
     * @return the header
     */
    public CrewDiagramHeader getHeader() {
        return header;
    }

    /**
     * @return the body
     */
    public CrewDiagramBodyBeans getBody() {
        return body;
    }
}
