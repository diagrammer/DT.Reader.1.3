/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.timeline.factory;

import diagrammer.tools.com.diagram.UnitTimeLine;
import diagrammer.tools.com.reader.algorithm.builder.UnitDiagramAlgBuilder;
import diagrammer.tools.com.reader.diagram.unit.RawUnitDiagram;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBean;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBeans;
import diagrammer.tools.com.reader.dictionary.LocationDictionaryFromRawUnitDiagrams;
import diagrammer.tools.com.reader.dictionary.RouteDictionaryFromRawUnitDiagrams;
import diagrammer.tools.com.timeline.dictionary.activity.UnitActivityDictionary;
import diagrammer.tools.com.timeline.dictionary.activity.UnitActivityDictionaryHardCoded;
import diagrammer.tools.com.timeline.dictionary.location.LocationDictionary;
import diagrammer.tools.com.timeline.dictionary.route.RouteDictionary;
import diagrammer.tools.com.timeline.events.ConcreteUnitDiagramEvent;
import diagrammer.tools.com.timeline.events.builder.ConcreteUnitDiagramEventBuilder;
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
public class CompleteUnitTimeLineFactoryWithSegments implements AbstractTimelineFactory<UnitTimeLine> {

    private final Logger logger;

    private final UnitDiagramAlgBuilder algBuilder;

    public CompleteUnitTimeLineFactoryWithSegments(UnitDiagramAlgBuilder algBuilder) {
        this.algBuilder = algBuilder;
        this.logger = LogManager.getLogger(CompleteUnitTimeLineFactoryWithSegments.class);
    }

    @Override
    public List<UnitTimeLine> createTimeLines() {
        logger.info("Creating Unit Timelines from Diagrams");

        // 0. Create the Raw Diagrams
        List<RawUnitDiagram> rawUnitDiagrams = algBuilder.build().createDiagrams();

        // Dictionaries
        LocationDictionary locationDictionaryB = new LocationDictionaryFromRawUnitDiagrams(rawUnitDiagrams).createDictionary();
        UnitActivityDictionary activityDictionaryB = new UnitActivityDictionaryHardCoded().createDictionary();
        RouteDictionary routeDictionaryB = new RouteDictionaryFromRawUnitDiagrams(rawUnitDiagrams, activityDictionaryB).createDictionary();

        ConcreteUnitDiagramEventBuilder builder = new ConcreteUnitDiagramEventBuilder(locationDictionaryB, activityDictionaryB, routeDictionaryB);

        // 1. Create a run of subLists to process
        List<UnitTimeLine> timeLines = rawUnitDiagrams.stream().map((rawUnitDiagram) -> {
            // Find out the indices of where the departure / arrival events occur
            List<Integer> positions = findMovementEventsPosition(rawUnitDiagram.getBody());

            // Now create sub lists of the unit diagram beans
            List<List<UnitDiagramBodyBean>> forProcessing = findMovementEvents(rawUnitDiagram, positions);

            // Marshal up the Concrete events
            List<ConcreteUnitDiagramEvent> eventBody = createConcreteEvents(forProcessing, builder);

            // Create the TimeLine
            UnitTimeLine timeLine = new UnitTimeLine(rawUnitDiagram.getHeader(), eventBody);

            // Log
            //logger.info(timeLine.toString());
            return timeLine;
        }).collect(Collectors.toList());

        // Segmenting Logic        
        for (UnitTimeLine timeline : timeLines) {
            String previousWttid = "";
            Integer segmentNo = 0;

            for (ConcreteUnitDiagramEvent event : timeline.getBody()) {
                if (event.getWttid().isBlank() || event.getWttid().equals(previousWttid)) {
                    // Either blank WTTID or the same as previous?
                    event.setSegmentNumber(segmentNo);
                } else {
                    // Different to previous WTTID
                    previousWttid = event.getWttid();
                    segmentNo++;
                    event.setSegmentNumber(segmentNo);
                }

                System.out.println("AFTER SET EVENT: " + event);
            }

            for (ConcreteUnitDiagramEvent e : timeline.getBody()) {
                System.out.println(
                        "BODY CHECK id=" + System.identityHashCode(e)
                        + " seg=" + e.getSegmentNumber()
                        + " text=" + e
                );
            }
        }

        return timeLines;
    }

    /**
     * Returns the indices of those UnitDiagramBean objects with arrival or
     * departure times
     *
     * @param body
     * @return
     */
    private List<Integer> findMovementEventsPosition(UnitDiagramBodyBeans body) {
        List<Integer> positions = body.getBeans().
                stream().
                filter((bean) -> {
                    // Filter out only those with times
                    return !StringUtils.isEmpty(bean.getArrival())
                            || !StringUtils.isEmpty(bean.getDeparture());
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
     * events, the last item arrival events and everything in between is an
     * activity / note
     *
     * @param body
     * @param positions
     * @return
     */
    private List<List<UnitDiagramBodyBean>> findMovementEvents(UnitDiagramBodyBeans body, List<Integer> positions) {
        List<List<UnitDiagramBodyBean>> subLists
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
                            List<UnitDiagramBodyBean> subList;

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

    private List<List<UnitDiagramBodyBean>> findMovementEvents(RawUnitDiagram diagram, List<Integer> positions) {
        return findMovementEvents(diagram.getBody(), positions);
    }

    /**
     * Performs the actual creation of the ConcreteUnitDiagramEvents
     *
     * @param subLists
     * @return
     */
    private List<ConcreteUnitDiagramEvent> createConcreteEvents(List<List<UnitDiagramBodyBean>> subLists, ConcreteUnitDiagramEventBuilder builder) {
        List<ConcreteUnitDiagramEvent> fullTimelineBody = subLists.stream().map((event) -> {
            UnitDiagramBodyBean firstBean = event.get(0);
            List<UnitDiagramBodyBean> midSection = event.subList(1, event.size() - 1);
            UnitDiagramBodyBean lastBean = event.get(event.size() - 1);

            List<ConcreteUnitDiagramEvent> events = new ArrayList<>();

            if (!Strings.isEmpty(firstBean.getDeparture())) {
                ConcreteUnitDiagramEvent departureEvent = createDepartureEvent(firstBean, builder);
                events.add(departureEvent);
            }

            List<ConcreteUnitDiagramEvent> middle = midSection.stream().map((middleBean) -> {
                return createMiddleEvent(middleBean, builder);
            }).collect(Collectors.toList());

            events.addAll(middle);

            if (!Strings.isBlank(lastBean.getArrival())) {
                ConcreteUnitDiagramEvent arrivalEvent = createArrivalEvent(lastBean, builder);
                events.add(arrivalEvent);
            }

            // If the event happens to have an activity, create a seperate event for it
            ConcreteUnitDiagramEvent arrivalActivityEvent = createArrivalActivityEvent(lastBean, builder);

            if (!StringUtils.isEmpty(lastBean.getActivityOrRoute())) {
                events.add(arrivalActivityEvent);
            }

            return events;
        }).flatMap((events) -> {
            // Now collapse into a sinle List<ConcreteUnitDiagramEvent>
            return events.stream();
        }).collect(Collectors.toList());

        return fullTimelineBody;
    }

    private ConcreteUnitDiagramEvent createDepartureEvent(UnitDiagramBodyBean firstBean, ConcreteUnitDiagramEventBuilder builder) {
        builder.
                setActivity("DEP").
                setLocation(firstBean.getLocationOrNote()).
                addEventTime(firstBean.getDeparture()).
                setRoute(firstBean.getActivityOrRoute()).
                setWttid(firstBean.getWttid()).
                setMileage(firstBean.getMiles()).
                setCoupled(firstBean.getCoupled());

        return builder.buildAndReset();
    }

    private ConcreteUnitDiagramEvent createMiddleEvent(UnitDiagramBodyBean middleBean, ConcreteUnitDiagramEventBuilder builder) {
        builder.
                setActivity(middleBean.getActivityOrRoute()).
                setLocation(middleBean.getLocationOrNote()). // Empty entry?
                setCoupled(middleBean.getCoupled());

        return builder.buildAndReset();
    }

    private ConcreteUnitDiagramEvent createArrivalEvent(UnitDiagramBodyBean lastBean, ConcreteUnitDiagramEventBuilder builder) {
        builder.
                setActivity("ARR").
                setLocation(lastBean.getLocationOrNote()).addEventTime(lastBean.getArrival()).
                setMileage(lastBean.getMiles()).
                setCoupled(lastBean.getCoupled());

        return builder.buildAndReset();
    }

    private ConcreteUnitDiagramEvent createArrivalActivityEvent(UnitDiagramBodyBean lastBean, ConcreteUnitDiagramEventBuilder builder) {
        builder.
                setActivity(lastBean.getActivityOrRoute()).
                setLocation(lastBean.getLocationOrNote());

        return builder.buildAndReset();
    }
}
