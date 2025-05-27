/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.timeline.events.builder;

import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBean;
import diagrammer.tools.com.timeline.dictionary.activity.CrewActivityDictionary;
import diagrammer.tools.com.timeline.dictionary.activity.CrewDiagramActivity;
import diagrammer.tools.com.timeline.dictionary.location.Location;
import diagrammer.tools.com.timeline.dictionary.location.LocationDictionary;
import diagrammer.tools.com.timeline.dictionary.resource.units.UnitResource;
import diagrammer.tools.com.timeline.dictionary.resource.units.UnitResourceDictionary;
import diagrammer.tools.com.timeline.dictionary.route.Route;
import diagrammer.tools.com.timeline.dictionary.route.RouteDictionary;
import diagrammer.tools.com.timeline.events.ConcreteCrewDiagramEvent;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author User
 */
public class ConcreteCrewDiagramEventBuilder {

    private UnitResource unitRes;
    private CrewDiagramActivity activity;
    private Location location;
    private String note;
    private List<LocalTime> eventTimes;
    private Boolean indicativeTimes;
    private String timeSeparator;
    private String wttid;
    private Route route;
    private String GSMR;
    private String cross;
    private String refs;
    private String relief;

    private final LocationDictionary locationDictionary;
    private final CrewActivityDictionary activityDictionary;
    private final RouteDictionary routeDictionary;
    private final UnitResourceDictionary unitResDictionary;

    private final Logger logger;

    private final Pattern timePattern;

    public ConcreteCrewDiagramEventBuilder(LocationDictionary locationDictionary,
            CrewActivityDictionary activityDictionary,
            RouteDictionary routeDictionary,
            UnitResourceDictionary unitResDictionary) {
        this.locationDictionary = locationDictionary;
        this.activityDictionary = activityDictionary;
        this.routeDictionary = routeDictionary;
        this.unitResDictionary = unitResDictionary;
        this.logger = LogManager.getLogger(ConcreteCrewDiagramEventBuilder.class);
        this.timePattern = Pattern.compile("(\\d\\d)([+.|:])\\|?(\\d\\d)");
        reset();
    }

    /**
     * @param unitRes the unitRes to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setUnitRes(UnitResource unitRes) {
        this.unitRes = unitRes;
        return this;
    }

    /**
     * @param activity the activity to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setActivity(CrewDiagramActivity activity) {
        this.activity = activity;
        return this;
    }

    /**
     * @param location the location to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setLocation(Location location) {
        this.location = location;
        return this;
    }

    /**
     * @param note the note to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setNote(String note) {
        this.note = note;
        return this;
    }

    /**
     * @param eventTime the eventTime to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder addEventTime(LocalTime eventTime) {
        this.eventTimes.add(eventTime);
        return this;
    }
    
    /**
     * Sets whether or not times are indicative (e.g. for an activity like MOB then Relief, ot PREP and IMM for later.)
     * @param isIndicative
     * @return 
     */
    public ConcreteCrewDiagramEventBuilder setIndicativeTiming(Boolean isIndicative) {
        this.indicativeTimes = isIndicative;
        return this;
    }

    /**
     * @param wttid the wttid to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setWttid(String wttid) {
        this.wttid = wttid;
        return this;
    }

    /**
     * @param route the route to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setRoute(Route route) {
        this.route = route;
        return this;
    }

    /**
     * @param GSMR the GSMR to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setGSMR(String GSMR) {
        this.GSMR = GSMR;
        return this;
    }

    /**
     * @param cross the cross to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setCross(String cross) {
        this.cross = cross;
        return this;
    }

    /**
     * @param ref the ref to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setRef(String ref) {
        this.refs = ref;
        return this;
    }

    /**
     * @param relief the relief to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setRelief(String relief) {
        this.relief = relief;
        return this;
    }

    /**
     * @param unitRes the unitRes to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setUnitRes(String unitRes) {
        this.unitRes = unitResDictionary.lookUpUsingString(unitRes);
        return this;
    }

    /**
     * @param activity the activity to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setActivity(String activity) {
        this.activity = activityDictionary.lookUpUsingString(activity);
        return this;
    }

    /**
     * @param location the location to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setLocation(String location) {
        this.location = locationDictionary.lookUpUsingString(location);
        return this;
    }

    /**
     * @param eventTime the eventTime to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder addEventTime(String eventTime) {
        return addEventTime(parseStringToLocalTime(eventTime));
    }

    /**
     * @param route the route to set
     * @return
     */
    public ConcreteCrewDiagramEventBuilder setRoute(String route) {
        this.route = routeDictionary.lookUpUsingString(route);
        return this;
    }

    /**
     * Build and returns the event as is, without resetting the builder
     *
     * @return
     */
    public ConcreteCrewDiagramEvent build() {
        return new ConcreteCrewDiagramEvent(unitRes,
                activity,
                location,
                note,
                eventTimes,
                indicativeTimes,
                timeSeparator,
                wttid,
                route,
                GSMR,
                cross,
                refs,
                relief);
    }

    /**
     * Build and returns the event as is, then reset the builder
     *
     * @return
     */
    public ConcreteCrewDiagramEvent buildAndReset() {
        ConcreteCrewDiagramEvent event = build();

        reset();

        return event;
    }

    public ConcreteCrewDiagramEventBuilder createNewBuilder() {
        return new ConcreteCrewDiagramEventBuilder(locationDictionary, activityDictionary, routeDictionary, unitResDictionary);
    }

    private LocalTime parseStringToLocalTime(String timeString) {        
        Matcher timeMatcher = timePattern.matcher(timeString);

        int hours = 0;
        int minutes = 0;

        if (timeMatcher.find()) {
            int parsedHours = NumberUtils.toInt(timeMatcher.group(1));
            timeSeparator = timeMatcher.group(2);
            int parsedMinutes = NumberUtils.toInt(timeMatcher.group(3));

            if (parsedHours < 24 && parsedMinutes < 60) {
                hours = parsedHours;
                minutes = parsedMinutes;
            } else {
                logger.warn("Value extracted but meaningless:" + timeString + ". Using midnight instead");
            }
        } else {
            logger.warn("Unable to parse value " + timeString + ". Using midnight instead");
        }
        
        // If the time is enclosed in brackets, note it as indicative
        indicativeTimes = timeString.charAt(0) == '(' && timeString.charAt(timeString.length() - 1) == ')';
        
        return LocalTime.of(
                hours, minutes
        );
    }

    public Boolean isUnitResEmpty() {
        return unitRes == unitResDictionary.getEmptyEntry();
    }

    public Boolean isActivityEmpty() {
        return activity == activityDictionary.getEmptyEntry();
    }

    public Boolean isLocationEmpty() {
        return location == locationDictionary.getEmptyEntry();
    }

    public Boolean isNoteEmpty() {
        return StringUtils.isEmpty(note);
    }

    public Boolean isEventTimeEmpty() {
        return eventTimes == null;
    }

    public Boolean isRouteEmpty() {
        return route == routeDictionary.getEmptyEntry();
    }

    public Boolean isGSMREmpty() {
        return StringUtils.isEmpty(GSMR);
    }

    public Boolean isCrossEmpty() {
        return StringUtils.isEmpty(cross);
    }

    public Boolean isRefsEmpty() {
        return StringUtils.isEmpty(refs);
    }

    public Boolean isReliefEmpty() {
        return StringUtils.isEmpty(relief);
    }

    public final void reset() {
        unitRes = unitResDictionary.getEmptyEntry();
        activity = activityDictionary.getEmptyEntry();
        location = locationDictionary.getEmptyEntry();
        note = "";
        eventTimes = new ArrayList<>();
        timeSeparator = ".";
        indicativeTimes = false;
        wttid = "";
        route = routeDictionary.getEmptyEntry();
        GSMR = "";
        cross = "";
        refs = "";
        relief = "";
    }

    public ConcreteCrewDiagramEventBuilder createDepartureEventFromBean(CrewDiagramBodyBean bean) {
        String activity = StringUtils.isNoneBlank(bean.getActivity()) ? "DEP" : "DEP|" + bean.getActivity();
        setActivity(activity);
        setUnitRes(bean.getTraction());
        setLocation(bean.getLocationOrNote());
        addEventTime(bean.getDep());
        setRef(bean.getRefs());
        setGSMR(bean.getGsmr());
        setCross(bean.getCross());
        setRoute(bean.getRoute());

        return this;
    }
    
    public ConcreteCrewDiagramEventBuilder createArrivalEventFromBean(CrewDiagramBodyBean bean) {
        String activity = StringUtils.isNoneBlank(bean.getActivity()) ? "ARR" : "ARR|" + bean.getActivity();
        //setUnitRes(bean.getTraction());
        setLocation(bean.getLocationOrNote());
        addEventTime(bean.getArr());
        //setRef(bean.getRefs());
        //setGSMR(bean.getGsmr());
        //setCross(bean.getCross());
        //setRoute(bean.getRoute());

        return this;
    }
    
    public ConcreteCrewDiagramEventBuilder createNoteLine(CrewDiagramBodyBean bean) {
        String activity = bean.getActivity();
        setActivity(activity);
        //setUnitRes(bean.getTraction());
        setNote(bean.getLocationOrNote());
        addEventTime(bean.getArr());
        //setRef(bean.getRefs());
        //setGSMR(bean.getGsmr());
        //setCross(bean.getCross());
        //setRoute(bean.getRoute());

        return this;
    }
}
