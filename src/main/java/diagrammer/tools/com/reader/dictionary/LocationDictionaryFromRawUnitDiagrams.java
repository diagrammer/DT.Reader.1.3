/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.unit.RawUnitDiagram;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBeans;
import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import diagrammer.tools.com.timeline.dictionary.location.LocationDictionary;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author User
 */
public class LocationDictionaryFromRawUnitDiagrams implements DictionaryDI<LocationDictionary> {

    private final List<RawUnitDiagram> unitDiagrams;
    private final List<UnitDiagramBodyBeans> beans;
    
    public LocationDictionaryFromRawUnitDiagrams(List<RawUnitDiagram> unitDiagrams) {
        this.unitDiagrams = unitDiagrams;
        this.beans = unitDiagrams.
                stream().
                map((unitDiagram) -> {
                    return unitDiagram.getBody();
                }).
                collect(Collectors.toList());
    }
    
    @Override
    public LocationDictionary createDictionary() {
        return new LocationDictionaryFromUnitBeans(beans).createDictionary();
    }
}
