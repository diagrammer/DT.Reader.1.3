/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.dictionary;

import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBean;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import diagrammer.tools.com.timeline.dictionary.activity.CrewActivityDictionary;
import diagrammer.tools.com.timeline.dictionary.activity.CrewDiagramActivity;
import diagrammer.tools.com.timeline.dictionary.di.DictionaryDI;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 *
 * @author User
 */
public class CrewActivityFromCrewBeans implements DictionaryDI<CrewActivityDictionary> {

    private final List<CrewDiagramBodyBeans> beans;

    public CrewActivityFromCrewBeans(List<CrewDiagramBodyBeans> beans) {
        this.beans = beans;
    }

    @Override
    public CrewActivityDictionary createDictionary() {
        Stream<CrewDiagramBodyBean> flattenedBeans = beans.
                stream().
                flatMap((t) -> {
                    return t.getBeans().stream();
                });

        Map<String, CrewDiagramActivity> activities = flattenedBeans.
                map((t) -> {
                    return t.getActivity(); //To change body of generated lambdas, choose Tools | Templates.
                }).
                distinct().
                map((activity) -> {
                    // Create a new CrewiagramActivity object for each activity
                    return new CrewDiagramActivity(activity);
                }).
                // and collect into a handy Map
                collect(Collectors.toMap(CrewDiagramActivity::getDiagramActivity,
                        (activity) -> {
                            return activity;
                        }));

        // Add the following special activities (Common to all diagrams)
        activities.put("ARR()", new CrewDiagramActivity("ARR()"));
        activities.put("ARR", new CrewDiagramActivity("ARR"));
        activities.put("DEP()", new CrewDiagramActivity("DEP()"));
        activities.put("DEP", new CrewDiagramActivity("DEP"));
        activities.put("BOOKON", new CrewDiagramActivity("BOOKON"));
        activities.put("BOOKOFF", new CrewDiagramActivity("BOOKOFF"));

        return new CrewActivityDictionary(activities);
    }
}
