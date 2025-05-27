/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBean;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBeans;
import diagrammer.tools.com.timeline.dictionary.activity.UnitActivityDictionary;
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
public class RouteDictionaryFromUnitBeans implements DictionaryDI<RouteDictionary> {

    private final List<UnitDiagramBodyBeans> beans;
    private final UnitActivityDictionary activityDictionary;

    public RouteDictionaryFromUnitBeans(List<UnitDiagramBodyBeans> beans, UnitActivityDictionary activityDictionary) {
        this.beans = beans;
        this.activityDictionary = activityDictionary;
    }

    @Override
    public RouteDictionary createDictionary() {
        // Flatten the individual lists into one massive stream
        Stream<UnitDiagramBodyBean> flattenedBeans = beans.
                stream().
                flatMap((t) -> {
                    return t.getBeans().stream();
                });

        Map<String, Route> dictionary = flattenedBeans.
                filter((bean) -> {
                    // Return beans with activities
                    return !(StringUtils.isEmpty(bean.getActivityOrRoute()));
                }).
                filter((bean) -> {
                    return !activityDictionary.isInDictionary(bean.getActivityOrRoute());
                }).
                map((bean) -> {
                    // Fetch the activity of route
                    return bean.getActivityOrRoute();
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
