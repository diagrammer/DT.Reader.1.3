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
import diagrammer.tools.com.reader.dictionary.LocationDictionaryFromRawUnitDiagrams;
import diagrammer.tools.com.reader.dictionary.RouteDictionaryFromRawUnitDiagrams;
import diagrammer.tools.com.timeline.dictionary.activity.UnitActivityDictionary;
import diagrammer.tools.com.timeline.dictionary.activity.UnitActivityDictionaryHardCoded;
import diagrammer.tools.com.timeline.dictionary.location.LocationDictionary;
import diagrammer.tools.com.timeline.dictionary.route.RouteDictionary;
import diagrammer.tools.com.timeline.events.ConcreteUnitDiagramEvent;
import diagrammer.tools.com.timeline.events.builder.ConcreteUnitDiagramEventBuilder;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author User
 */
public class UpdatedCompleteUnitTimeLineFactory implements AbstractTimelineFactory<UnitTimeLine> {
    
    private ConcreteUnitDiagramEventBuilder builder;
    private final Logger logger;
    
    private final UnitDiagramAlgBuilder algBuilder;
    
    public UpdatedCompleteUnitTimeLineFactory(UnitDiagramAlgBuilder algBuilder) {
        this.algBuilder = algBuilder;
        this.logger = LogManager.getLogger(UpdatedCompleteUnitTimeLineFactory.class);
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
        
        builder = new ConcreteUnitDiagramEventBuilder(locationDictionaryB, activityDictionaryB, routeDictionaryB);
        
        List<ConcreteUnitDiagramEvent> bodyEvents = new ArrayList<>();
        List<UnitTimeLine> timeLines = new ArrayList<>();
        
        for(RawUnitDiagram rawDiagram : rawUnitDiagrams) {
            for(UnitDiagramBodyBean bean : rawDiagram.getBody().getBeans()) {
                if(bean.hasDwell()) {
                    bodyEvents.add(createArrivalEvent(bean));
                    bodyEvents.add(createDepartureEvent(bean));
                } else if (bean.hasArrival()) {
                    bodyEvents.add(createArrivalEvent(bean));
                    
                    if(bean.hasActivity()) {
                        bodyEvents.add(createArrivalActivityEvent(bean));
                    }
                } else if (bean.hasDeparture()) {
                    bodyEvents.add(createDepartureEvent(bean));
                } else {
                    bodyEvents.add(createMiddleEvent(bean));
                }
            }
            timeLines.add(new UnitTimeLine(rawDiagram.getHeader(), bodyEvents));
            bodyEvents = new ArrayList<>();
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
    
    private ConcreteUnitDiagramEvent createDepartureEvent(UnitDiagramBodyBean firstBean) {
        builder.
                setActivity("DEP").
                setLocation(firstBean.getLocationOrNote()).
                addEventTime(firstBean.getDeparture()).
                setRoute(firstBean.getActivityOrRoute()).
                setWttid(firstBean.getWttid()).
                setMileage(firstBean.getMiles()).
                setCoupled(firstBean.getCoupled());

        return builder.buildTimedEventEvent();
    }

    private ConcreteUnitDiagramEvent createMiddleEvent(UnitDiagramBodyBean middleBean) {
        builder.
                setActivity(middleBean.getActivityOrRoute()).
                setNote(middleBean.getLocationOrNote());

        return builder.buildActivityEvent();
    }

    private ConcreteUnitDiagramEvent createArrivalEvent(UnitDiagramBodyBean lastBean) {
        builder.
                setActivity("ARR").
                setLocation(lastBean.getLocationOrNote()).addEventTime(lastBean.getArrival()).
                setMileage(lastBean.getMiles()).
                setCoupled(lastBean.getCoupled());

        return builder.buildTimedEventEvent();
    }

    private ConcreteUnitDiagramEvent createArrivalActivityEvent(UnitDiagramBodyBean lastBean) {
        builder.
                setActivity(lastBean.getActivityOrRoute()).
                setLocation(lastBean.getLocationOrNote());

        return builder.buildActivityEvent();
    }
}
