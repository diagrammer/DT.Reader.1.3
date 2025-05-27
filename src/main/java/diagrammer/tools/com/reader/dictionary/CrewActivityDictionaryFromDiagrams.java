/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import diagrammer.tools.com.reader.diagram.crew.RawCrewDiagram;
import diagrammer.tools.com.timeline.dictionary.activity.CrewActivityDictionary;
import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author User
 */
public class CrewActivityDictionaryFromDiagrams implements DictionaryDI<CrewActivityDictionary> {

    private final List<RawCrewDiagram> crewDiagrams;
    private final List<CrewDiagramBodyBeans> beans;

    public CrewActivityDictionaryFromDiagrams(List<RawCrewDiagram> crewDiagrams) {
        this.crewDiagrams = crewDiagrams;

        this.beans = crewDiagrams.stream().map((diagram) -> {
            return diagram.getBody();
        }).collect(Collectors.toList());
    }

    @Override
    public CrewActivityDictionary createDictionary() {
        return new CrewActivityFromCrewBeans(beans).createDictionary();
    }
}
