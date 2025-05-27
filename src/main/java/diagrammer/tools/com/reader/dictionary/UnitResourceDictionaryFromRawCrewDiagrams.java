/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBean;
import diagrammer.tools.com.reader.diagram.crew.RawCrewDiagram;
import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import diagrammer.tools.com.timeline.dictionary.resource.units.UnitResource;
import diagrammer.tools.com.timeline.dictionary.resource.units.UnitResourceDictionary;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;

/**
 *
 * @author User
 */
public class UnitResourceDictionaryFromRawCrewDiagrams implements DictionaryDI {

    private final List<RawCrewDiagram> rawCrewDiagrams;

    public UnitResourceDictionaryFromRawCrewDiagrams(List<RawCrewDiagram> rawUnitDiagrams) {
        this.rawCrewDiagrams = rawUnitDiagrams;
    }

    @Override
    public UnitResourceDictionary createDictionary() {
        Stream<CrewDiagramBodyBean> flattenedBeans = rawCrewDiagrams.stream().flatMap((t) -> {
            return t.getBody().getBeans().stream(); //To change body of generated lambdas, choose Tools | Templates.
        });
        
        Map<String, UnitResource> dictionary = flattenedBeans.
                filter((bean) -> {
                    // Return beans with tracion
                    return !(StringUtils.isEmpty(bean.getTraction()));
                }).
                map((bean) -> {
                    // Fetch the activity of route
                    return bean.getTraction();
                }).
                // Get the distinct values
                distinct().
                map((unitRes) -> {
                    // Create a new UnitResource object for each resource
                    return new UnitResource(unitRes, unitRes);
                }).
                // and collect into a handy Map
                collect(Collectors.toMap(UnitResource::getUnitRes, (unitRes) -> {
                    return unitRes;
                }));

        return new UnitResourceDictionary(dictionary);
    }
}
