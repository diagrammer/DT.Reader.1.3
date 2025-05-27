/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.diagram.unit;

import diagrammer.tools.com.diagram.UnitDiagramHeader;

/**
 * Simple object for combining UnitDiagramHeader and a UnitDiagramBodyBeans object for processing as a RawUnitDiagram
 * @author User
 */
public class RawUnitDiagram {
    private final UnitDiagramHeader header;
    private final UnitDiagramBodyBeans body;

    public RawUnitDiagram(UnitDiagramHeader header, UnitDiagramBodyBeans body) {
        this.header = header;
        this.body = body;
    }

    /**
     * @return the header
     */
    public UnitDiagramHeader getHeader() {
        return header;
    }

    /**
     * @return the body
     */
    public UnitDiagramBodyBeans getBody() {
        return body;
    }
}
