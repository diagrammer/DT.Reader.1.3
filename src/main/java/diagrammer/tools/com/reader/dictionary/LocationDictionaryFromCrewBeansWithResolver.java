/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBean;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import diagrammer.tools.com.timeline.dictionary.location.Location;
import diagrammer.tools.com.timeline.dictionary.location.LocationDictionary;
import java.net.MalformedURLException;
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
public class LocationDictionaryFromCrewBeansWithResolver implements DictionaryDI<LocationDictionary> {

    private final List<CrewDiagramBodyBeans> beans;
    private final String locationResolverUrl;

    public LocationDictionaryFromCrewBeansWithResolver(List<CrewDiagramBodyBeans> beans, String locationResolverUrl) throws MalformedURLException {
        this.beans = beans;
        this.locationResolverUrl = locationResolverUrl;
    }

    @Override
    public LocationDictionary createDictionary() {
        // Flatten the individual lists into one massive stream
        Stream<CrewDiagramBodyBean> flattenedBeans = beans.
                stream().
                flatMap((t) -> {
                    return t.getBeans().stream();
                });

        Map<String, Location> dictionary = flattenedBeans.
                filter((bean) -> {
                    // Return beans with times only as they will have the locations
                    return !StringUtils.isEmpty(bean.getArr())
                            || !StringUtils.isEmpty(bean.getDep());
                }).
                map((bean) -> {
                    // Fetch the location or note
                    return bean.getLocationOrNote();
                }).
                // Get the distinct values
                distinct().
                map((location) -> {
                    // Create a new Location object for each location
                    return new Location(location, "", "");
                }).
                // and collect into a handy Map
                collect(Collectors.toMap(Location::getShortDesc, (location) -> {
                    return location;
                }));

        // Et viola!
        return new LocationDictionary(dictionary);
    }
}
