/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.timeline.factory;

import diagrammer.tools.com.diagram.CrewTimeLine;
import diagrammer.tools.com.reader.algorithm.builder.CrewDiagramAlgBuilder;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBean;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import diagrammer.tools.com.reader.diagram.crew.RawCrewDiagram;
import diagrammer.tools.com.reader.dictionary.CrewActivityDictionaryFromDiagrams;
import diagrammer.tools.com.reader.dictionary.LocationDictionaryFromRawCrewDiagrams;
import diagrammer.tools.com.reader.dictionary.RouteDictionaryFromRawCrewDiagrams;
import diagrammer.tools.com.reader.dictionary.UnitResourceDictionaryFromRawCrewDiagrams;
import diagrammer.tools.com.timeline.dictionary.activity.CrewActivityDictionary;
import diagrammer.tools.com.timeline.dictionary.location.LocationDictionary;
import diagrammer.tools.com.timeline.dictionary.resource.units.UnitResourceDictionary;
import diagrammer.tools.com.timeline.dictionary.route.RouteDictionary;
import diagrammer.tools.com.timeline.events.ConcreteCrewDiagramEvent;
import diagrammer.tools.com.timeline.events.builder.ConcreteCrewDiagramEventBuilder;
import diagrammer.tools.com.util.IntegerTuple;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.util.Strings;

/**
 *
 * @author User
 */
public class CompleteCrewTimeLineFactoryWithResolver implements AbstractTimelineFactory<CrewTimeLine> {

    private ConcreteCrewDiagramEventBuilder builder;
    private final Logger logger;
    private final CrewDiagramAlgBuilder algBuilder;

    /**
     *
     * @param algBuilder
     */
    public CompleteCrewTimeLineFactoryWithResolver(CrewDiagramAlgBuilder algBuilder) {
        this.algBuilder = algBuilder;
        this.logger = LogManager.getLogger(CompleteCrewTimeLineFactoryWithResolver.class);
    }

    @Override
    public List<CrewTimeLine> createTimeLines() {
        logger.info("Creating Crew Timelines from Diagrams");

        // 0. Create the algorithm
        List<RawCrewDiagram> rawCrewDiagrams = algBuilder.build().createDiagrams();

        // 0a. Create the dictionaries and event builder
        LocationDictionary locationDictionary = new LocationDictionaryFromRawCrewDiagrams(rawCrewDiagrams).createDictionary();
        CrewActivityDictionary activityDictionary = new CrewActivityDictionaryFromDiagrams(rawCrewDiagrams).createDictionary();
        RouteDictionary routeDictionary = new RouteDictionaryFromRawCrewDiagrams(rawCrewDiagrams).createDictionary();
        UnitResourceDictionary unitResDictionary = new UnitResourceDictionaryFromRawCrewDiagrams(rawCrewDiagrams).createDictionary();

        builder = new ConcreteCrewDiagramEventBuilder(locationDictionary, activityDictionary, routeDictionary, unitResDictionary);

        // 1. Create a run of subLists to process
        List<CrewTimeLine> timeLines = rawCrewDiagrams.stream().map((rawCrewDiagram) -> {
            // Find out the indices of where the departure / arrival events occur
            List<Integer> positions = findMovementEventsPosition(rawCrewDiagram.getBody());

            // Now create sub lists of the crew diagram beans (1st bean is departure, last bean is arrival, everything in between is note)
            List<List<CrewDiagramBodyBean>> forProcessing = findMovementEvents(rawCrewDiagram, positions);

            // Marshal up the Concrete events
            List<ConcreteCrewDiagramEvent> eventBody = createConcreteEvents(forProcessing);

            // Add a "book on" event to the front of the eventBody list
            eventBody.add(0, builder.
                    setActivity("BOOKON").
                    addEventTime(rawCrewDiagram.getHeader().getBookOn()).
                    setLocation(rawCrewDiagram.getBody().getBeans().get(rawCrewDiagram.getBody().getBeans().size() - 1).getLocationOrNote()).
                    buildAndReset());

            // And a "book off" event to the end of the eventBody list
            eventBody.add(
                    builder.
                            setActivity("BOOKOFF").
                            addEventTime(rawCrewDiagram.getHeader().getBookOff()).
                            setLocation(rawCrewDiagram.getBody().getBeans().get(rawCrewDiagram.getBody().getBeans().size() - 1).getLocationOrNote()).
                            buildAndReset());

            // Create the TimeLine
            CrewTimeLine timeLine = new CrewTimeLine(rawCrewDiagram.getHeader(), eventBody);

            // Et voila!
            return timeLine;
        }).collect(Collectors.toList());

        return timeLines;
    }

    /**
     * Returns the indices of those UnitDiagramBean objects with arrival or
     * departure times
     *
     * @param body
     * @return
     */
    private List<Integer> findMovementEventsPosition(CrewDiagramBodyBeans body) {
        List<Integer> positions = body.getBeans().
                stream().
                filter((bean) -> {
                    // Filter out only those with times and locations
                    return (!StringUtils.isEmpty(bean.getArr())
                            || !StringUtils.isEmpty(bean.getDep()))
                            && !StringUtils.isEmpty(bean.getLocationOrNote());
                }).
                map((bean) -> {
                    // And now find out where those beans appear in the body
                    return body.getBeans().indexOf(bean);
                }).
                collect(Collectors.toList());

        // Add the first position
        if (!positions.contains(0)) {
            positions.add(0, 0);
        }

        // And the final position
        if (!positions.contains(body.getBeans().size() - 1)) {
            positions.add(body.getBeans().size() - 1);
        }

        return positions;
    }

    /**
     * Creates a run of subLists for which the first item contains departure
     * events, the last item arrival events and everything in between is a an
     * activity / note
     *
     * @param body
     * @param positions
     * @return
     */
    private List<List<CrewDiagramBodyBean>> findMovementEvents(CrewDiagramBodyBeans body, List<Integer> positions) {
        List<List<CrewDiagramBodyBean>> subLists
                = IntStream.
                        range(0, positions.size() - 1).
                        mapToObj((i) -> {
                            // Create pairs of integers to create a range
                            Integer positionA = positions.get(i);
                            Integer positionB = positions.get(i + 1);

                            return new IntegerTuple(positionA, positionB);
                        }).
                        map((t) -> {
                            // The plus 1 is required as subList always excludes the last element
                            List<CrewDiagramBodyBean> subList;

                            try {
                                subList = body.getBeans().subList(t.getA(), t.getB() + 1);
                            } catch (IllegalArgumentException e) {
                                subList = new ArrayList<>();
                                logger.warn("IllegalArgumentException in creating subLists: from Index " + t.getA() + " - " + t.getB() + 1);
                                //throw e;
                            }

                            return subList;
                        }).
                        collect(Collectors.toList());

        return subLists;
    }

    private List<List<CrewDiagramBodyBean>> findMovementEvents(RawCrewDiagram diagram, List<Integer> positions) {
        return findMovementEvents(diagram.getBody(), positions);
    }

    /**
     * Performs the actual creation of the ConcreteCrewDiagramEvents
     *
     * @param subLists
     * @return
     */
    private List<ConcreteCrewDiagramEvent> createConcreteEvents(List<List<CrewDiagramBodyBean>> subLists) {
        List<ConcreteCrewDiagramEvent> fullTimelineBody
                = subLists.
                        stream().
                        map((event) -> {
                            CrewDiagramBodyBean firstBean = event.get(0);
                            List<CrewDiagramBodyBean> midSection = event.subList(1, event.size() - 1);
                            CrewDiagramBodyBean lastBean = event.get(event.size() - 1);

                            List<ConcreteCrewDiagramEvent> events = new ArrayList<>();

                            if (!Strings.isEmpty(firstBean.getDep())) {
                                ConcreteCrewDiagramEvent departureEvent = createDepartureEvent(firstBean);
                                events.add(departureEvent);
                            }

                            List<ConcreteCrewDiagramEvent> middle = midSection.
                                    stream().
                                    map((middleBean) -> {
                                        return createMiddleEvent(middleBean);
                                    }).
                                    collect(Collectors.toList());

                            events.addAll(middle);

                            if (!Strings.isBlank(lastBean.getArr())) {
                                ConcreteCrewDiagramEvent arrivalEvent = createArrivalEvent(lastBean);
                                events.add(arrivalEvent);
                            }

                            // If the event happens to have an activity, create a seperate event for it
                            if (!StringUtils.isEmpty(lastBean.getActivity())) {
                                ConcreteCrewDiagramEvent arrivalActivityEvent = createArrivalActivityEvent(lastBean);
                                events.add(arrivalActivityEvent);
                            }

                            return events;
                        }).flatMap((events) -> {
                    // Now collapse into a single List<ConcreteCrewDiagramEvent>
                    return events.stream();
                }).collect(Collectors.toList());

        // Add a departure event to the very start to catch the first activity
        fullTimelineBody.add(0, createDepartureActivityEvent(subLists.get(0).get(0)));

        return fullTimelineBody;
    }

    private ConcreteCrewDiagramEvent createDepartureActivityEvent(CrewDiagramBodyBean firstBean) {
        // If the event is REL, be sure to capture the turn number. Presently turn number is swallowed!

        if (firstBean.getActivity().equals("REL") || firstBean.getActivity().equals("RELD")) {
            builder.setRelief(firstBean.getLocationOrNote());
        }

        builder.
                setUnitRes(firstBean.getTraction()).
                setActivity(firstBean.getActivity()).
                setLocation(firstBean.getLocationOrNote()).
                setRef(firstBean.getRefs());

        if (builder.isLocationEmpty()) {
            builder.setNote(firstBean.getLocationOrNote());
        }

        return builder.buildAndReset();
    }

    private ConcreteCrewDiagramEvent createDepartureEvent(CrewDiagramBodyBean firstBean) {
        if (firstBean.getActivity().equals("REL") || firstBean.getActivity().equals("RELD")) {
            builder.setRelief(firstBean.getLocationOrNote());
            //logger.warn("createDepartureEvent: " + firstBean.getActivity() + " found for " + firstBean.getLocationOrNote());
        }

        builder.
                setUnitRes(firstBean.getTraction()).
                setActivity("DEP").
                setLocation(firstBean.getLocationOrNote()).
                addEventTime(firstBean.getDep()).
                setWttid(firstBean.getWttid()).
                setRoute(firstBean.getRoute()).
                setGSMR(firstBean.getGsmr()).
                setCross(firstBean.getCross()).
                setRef(firstBean.getRefs());

        return builder.buildAndReset();
    }

    private ConcreteCrewDiagramEvent createMiddleEvent(CrewDiagramBodyBean middleBean) {
        // Set the bits common to all middle events
        builder.
                setActivity(middleBean.getActivity()).
                setUnitRes(middleBean.getTraction()).
                setRef(middleBean.getRefs());

        // Relief line?
        if (middleBean.getActivity().equals("REL") || middleBean.getActivity().equals("RELD")) {
            builder.setRelief(middleBean.getLocationOrNote());
        }

        // If it is an activity with just times
        if (!middleBean.getArr().trim().isEmpty() && !middleBean.getDep().trim().isEmpty()) {
            ConcreteCrewDiagramEvent timedActivityEvent = builder.
                    addEventTime(middleBean.getArr()).
                    addEventTime(middleBean.getDep()).
                    buildAndReset();

            return timedActivityEvent;
        }

        // If we did not pick up a location, there might be a note
        if (builder.isLocationEmpty()) {
            builder.
                    setNote(middleBean.getLocationOrNote());
        }

        return builder.buildAndReset();
    }

    private ConcreteCrewDiagramEvent createArrivalEvent(CrewDiagramBodyBean lastBean) {
        if (lastBean.getActivity().equals("REL") || lastBean.getActivity().equals("RELD")) {
            builder.
                    setRelief(lastBean.getLocationOrNote());
        }

        builder.
                setActivity("ARR").
                setLocation(lastBean.getLocationOrNote()).
                addEventTime(lastBean.getArr());

        return builder.buildAndReset();
    }

    private ConcreteCrewDiagramEvent createArrivalActivityEvent(CrewDiagramBodyBean lastBean) {
        if (lastBean.getActivity().equals("REL") || lastBean.getActivity().equals("RELD")) {
            builder.setRelief(lastBean.getLocationOrNote());
        }

        builder.
                setActivity(lastBean.getActivity());

        return builder.buildAndReset();
    }
}
