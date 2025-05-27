/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.unit.RawUnitDiagram;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBeans;
import diagrammer.tools.com.timeline.dictionary.activity.UnitActivityDictionary;
import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import diagrammer.tools.com.timeline.dictionary.route.RouteDictionary;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author User
 */
public class RouteDictionaryFromRawUnitDiagrams implements DictionaryDI<RouteDictionary> {

    private final List<RawUnitDiagram> unitDiagrams;
    private final List<UnitDiagramBodyBeans> beans;
    private final UnitActivityDictionary activityDictionary;

    public RouteDictionaryFromRawUnitDiagrams(List<RawUnitDiagram> unitDiagrams, UnitActivityDictionary activityDictionary) {
        this.unitDiagrams = unitDiagrams;
        this.activityDictionary = activityDictionary;
        this.beans = unitDiagrams.
                stream().
                map((unitDiagram) -> {
                    return unitDiagram.getBody();
                }).
                collect(Collectors.toList());
    }
    
    public RouteDictionaryFromRawUnitDiagrams(List<RawUnitDiagram> unitDiagrams, DictionaryDI<UnitActivityDictionary> activityDictionaryDI) {
        this(unitDiagrams, activityDictionaryDI.createDictionary());
    }

    @Override
    public RouteDictionary createDictionary() {
        return new RouteDictionaryFromUnitBeans(beans, activityDictionary).createDictionary();
    }
}
