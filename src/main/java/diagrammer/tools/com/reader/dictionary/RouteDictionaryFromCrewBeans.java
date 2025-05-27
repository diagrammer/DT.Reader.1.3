/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBean;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import diagrammer.tools.com.timeline.dictionary.route.Route;
import diagrammer.tools.com.timeline.dictionary.route.RouteDictionary;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.lang3.StringUtils;

/**
 * Takes a List&lt;UnitDiagrmBeans&gt; and extracts distinct locations from them
 *
 * @author User
 */
public class RouteDictionaryFromCrewBeans implements DictionaryDI<RouteDictionary> {

    private final List<CrewDiagramBodyBeans> beans;

    public RouteDictionaryFromCrewBeans(List<CrewDiagramBodyBeans> beans) {
        this.beans = beans;
    }

    @Override
    public RouteDictionary createDictionary() {
        // Flatten the individual lists into one massive stream
        Stream<CrewDiagramBodyBean> flattenedBeans = beans.
                stream().
                flatMap((t) -> {
                    return t.getBeans().stream();
                });

        Map<String, Route> dictionary = flattenedBeans.
                filter((bean) -> {
                    // Return beans with routes
                    return !(StringUtils.isEmpty(bean.getRoute()));
                }).
                map((bean) -> {
                    // Fetch the activity of route
                    return bean.getRoute();
                }).
                // Get the distinct values
                distinct().
                map((route) -> {
                    // Create a new Location object for each location
                    return new Route(route);
                }).
                // and collect into a handy Map
                collect(Collectors.toMap(Route::getRoute, (route) -> {
                    return route;
                }));

        // Et viola!
        return new RouteDictionary(dictionary);
    }
}
