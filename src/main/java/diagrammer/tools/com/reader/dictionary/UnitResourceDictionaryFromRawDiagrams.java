/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.unit.RawUnitDiagram;
import diagrammer.tools.com.timeline.dictionary.Dictionary;
import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import diagrammer.tools.com.timeline.dictionary.resource.units.UnitResource;
import diagrammer.tools.com.timeline.dictionary.resource.units.UnitResourceDictionary;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author User
 */
public class UnitResourceDictionaryFromRawDiagrams implements DictionaryDI {

    private final List<RawUnitDiagram> rawUnitDiagrams;

    public UnitResourceDictionaryFromRawDiagrams(List<RawUnitDiagram> rawUnitDiagrams) {
        this.rawUnitDiagrams = rawUnitDiagrams;
    }

    @Override
    public Dictionary createDictionary() {
        Map<String, UnitResource> dictionary = rawUnitDiagrams.
                stream().
                map((diagram) -> {
                    return diagram.getHeader().getResource();
                }).
                distinct().
                map((traction) -> {
                    return new UnitResource(traction, traction);
                }).
                collect(Collectors.toMap(UnitResource::getUnitRes, (t) -> {
                    return t;
                }));

        return new UnitResourceDictionary(dictionary);
    }
}
