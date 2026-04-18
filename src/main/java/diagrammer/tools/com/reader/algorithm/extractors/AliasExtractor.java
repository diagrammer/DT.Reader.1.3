/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package diagrammer.tools.com.reader.algorithm.extractors;

import diagrammer.tools.com.reader.diagram.unit.RawUnitDiagram;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBean;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 *
 * @author supershaun
 */
public class AliasExtractor {
    public Set<String> extract(List<RawUnitDiagram> rawDiagrams) {
        Set<String> aliases = new TreeSet<>();
        
        for(RawUnitDiagram diagram : rawDiagrams) {
            for(UnitDiagramBodyBean bean : diagram.getBody().getBeans()) {
                if(bean.hasArrival() || bean.hasDeparture()) {
                    aliases.add(bean.getLocationOrNote());
                }
            }
        }
        
        return aliases;
    }
}
