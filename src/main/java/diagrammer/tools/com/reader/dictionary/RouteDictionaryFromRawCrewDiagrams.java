/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import diagrammer.tools.com.reader.diagram.crew.RawCrewDiagram;
import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import diagrammer.tools.com.timeline.dictionary.route.RouteDictionary;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author User
 */
public class RouteDictionaryFromRawCrewDiagrams implements DictionaryDI<RouteDictionary> {

    private final List<RawCrewDiagram> crewDiagrams;
    private final List<CrewDiagramBodyBeans> beans;

    public RouteDictionaryFromRawCrewDiagrams(List<RawCrewDiagram> crewDiagrams) {
        this.crewDiagrams = crewDiagrams;
        this.beans = crewDiagrams.
                stream().
                map((unitDiagram) -> {
                    return unitDiagram.getBody();
                }).
                collect(Collectors.toList());
    }

    @Override
    public RouteDictionary createDictionary() {
        return new RouteDictionaryFromCrewBeans(beans).createDictionary();
    }
}
