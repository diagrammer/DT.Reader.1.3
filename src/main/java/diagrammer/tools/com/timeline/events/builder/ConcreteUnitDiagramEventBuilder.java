/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.timeline.events.builder;

import diagrammer.tools.com.timeline.dictionary.activity.UnitActivityDictionary;
import diagrammer.tools.com.timeline.dictionary.activity.UnitDiagramActivity;
import diagrammer.tools.com.timeline.dictionary.location.Location;
import diagrammer.tools.com.timeline.dictionary.location.LocationDictionary;
import diagrammer.tools.com.timeline.dictionary.route.Route;
import diagrammer.tools.com.timeline.dictionary.route.RouteDictionary;
import diagrammer.tools.com.timeline.events.ConcreteUnitDiagramEvent;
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
 * This is use to create ConcreteUnitDiagramEvent's by setting various
 * properties.
 *
 * Once an event is built, the builder resets it fields to an empty
 * representation for that field, eg for fields populated by Dictionary lookup,
 * the field will be populated by dictionary.getEmptyEntry()
 *
 * @author User
 */
public class ConcreteUnitDiagramEventBuilder {

    private String unitRes;
    private UnitDiagramActivity activity;
    private Location location;
    private String note;
    private List<LocalTime> eventTimes;
    private String wttid;
    private Route route;
    private String coupled;
    private Float mileage;

    private final LocationDictionary locationDictionary;
    private final UnitActivityDictionary activityDictionary;
    private final RouteDictionary routeDictionary;

    private final Pattern timePattern;
    //private final UnitResourceDictionary unitResDictionary;

    private final Logger logger;

    public ConcreteUnitDiagramEventBuilder(LocationDictionary locationDictionary,
            UnitActivityDictionary activityDictionary,
            RouteDictionary routeDictionary) {
        this.locationDictionary = locationDictionary;
        this.activityDictionary = activityDictionary;
        this.routeDictionary = routeDictionary;
        this.timePattern = Pattern.compile("(\\d\\d)[+.|:]\\|?(\\d\\d)");
        this.logger = LogManager.getLogger(ConcreteUnitDiagramEventBuilder.class);
        reset();
    }

    /**
     * @param activity the activity to set
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setActivity(UnitDiagramActivity activity) {
        this.activity = activity;
        return this;
    }

    /**
     * @param location the location to set
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setLocation(Location location) {
        this.location = location;
        return this;
    }

    /**
     * @param note the note to set
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setNote(String note) {
        this.note = note;
        return this;
    }

    /**
     * @param eventTime the eventTime to set
     * @return
     */
    public ConcreteUnitDiagramEventBuilder addEventTime(LocalTime eventTime) {
        this.eventTimes.add(eventTime);
        return this;
    }

    /**
     * @param wttid the wttid to set
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setWttid(String wttid) {
        this.wttid = wttid;
        return this;
    }

    /**
     * @param route the route to set
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setRoute(Route route) {
        this.route = route;
        return this;
    }

    /**
     *
     * @param sodMileage Start of day mileage for the diagram as Float
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setSodMileage(Float sodMileage) {
        this.mileage = sodMileage;
        return this;
    }

    /**
     * @param unitRes Looks up the unitRes from a UnitResourceDictionary and
     * populates with that value
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setUnitRes(String unitRes) {
        this.unitRes = unitRes;
        return this;
    }

    /**
     * @param activity Looks up the activity from an ActivityDictionary and
     * populates with that value
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setActivity(String activity) {
        this.activity = activityDictionary.lookUpUsingString(activity);
        return this;
    }

    /**
     * @param location Looks up the location from a LocationDictionary and
     * populates with that value
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setLocation(String location) {
        this.location = locationDictionary.lookUpUsingString(location);
        return this;
    }

    /**
     * @param eventTime Parses the String representation into a LocalTime and
     * sets the field to that
     * @return
     */
    public ConcreteUnitDiagramEventBuilder addEventTime(String eventTime) {
        return this.addEventTime(parseStringToLocalTime(eventTime));
    }

    /**
     * @param route Looks up the route from a RouteDictionary and populates with
     * that value
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setRoute(String route) {
        this.route = routeDictionary.lookUpUsingString(route);
        return this;
    }

    /**
     * @param coupled The units coupled to this one
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setCoupled(String coupled) {
        this.coupled = coupled;
        return this;
    }

    /**
     *
     * @param sodMileage Start of day mileage for the diagram as Float
     * @return
     */
    public ConcreteUnitDiagramEventBuilder setMileage(String sodMileage) {
        this.mileage = NumberUtils.isParsable(note)
                ? Float.parseFloat(StringUtils.isEmpty(sodMileage) ? sodMileage : "0.0F")
                : 0.0F;
        return this;
    }

    /**
     * Builds the event using the current state and resets builder to initial
     * state by calling reset()
     *
     * @return
     */
    public ConcreteUnitDiagramEvent bulidAndReset() {
        var event = buildTimedEventEvent();
        reset();

        return event;
    }

    public ConcreteUnitDiagramEventBuilder clearEventTimes() {
        this.eventTimes = new ArrayList<>();
        return this;
    }
    
    /**
     * Retained for compatibility with CompleteUnitDiagramFactory
     * @return 
     */
    public ConcreteUnitDiagramEvent build() {
        ConcreteUnitDiagramEvent event = new ConcreteUnitDiagramEvent(activity,
                location,
                note,
                eventTimes,
                wttid,
                route,
                mileage,
                coupled);
        
        reset();
        
        return event;
    }

    public ConcreteUnitDiagramEvent buildTimedEventEvent() {
        ConcreteUnitDiagramEvent event = new ConcreteUnitDiagramEvent(activity,
                location,
                note,
                eventTimes,
                wttid,
                route,
                mileage,
                coupled);
        
        eventTimes = new ArrayList();

        return event;
    }

    public ConcreteUnitDiagramEvent buildActivityEvent() {
        ConcreteUnitDiagramEvent event = new ConcreteUnitDiagramEvent(activity,
                locationDictionary.getEmptyEntry(),
                note,
                List.of(),
                "",
                routeDictionary.getEmptyEntry(),
                0.0F,
                coupled);
        
        note = "";

        return event;
    }

    private LocalTime parseStringToLocalTime(String timeString) {
        /*String hours = StringUtils.left(timeString, 2);
        String minutes = StringUtils.right(timeString, 2);
        if (!StringUtils.isEmpty(timeString)
        && (!NumberUtils.isParsable(hours) || !NumberUtils.isParsable(hours))) {
        logger.warn("'" + timeString + "' can not be parsed as an integer, so using a midnight LocalTime object instead");
        }*/

        Matcher timeMatcher = timePattern.matcher(timeString);

        int hours = 0;
        int minutes = 0;

        if (timeMatcher.find()) {
            int parsedHours = NumberUtils.toInt(timeMatcher.group(1));
            int parsedMinutes = NumberUtils.toInt(timeMatcher.group(2));
            if (parsedHours < 24 && parsedMinutes < 60) {
                hours = parsedHours;
                minutes = parsedMinutes;
            } else {
                logger.warn("Value extracted but meaningless:" + timeString + ". Using midnight instead");
            }
        } else {
            logger.warn("Unable to parse value " + timeString + ". Using midnight instead");
        }

        return LocalTime.of(
                hours, minutes
        );
    }

    public Boolean isUnitResEmpty() {
        return StringUtils.isEmpty(unitRes);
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

    /**
     * Resets the builder to a starting state. Automatically called after
     * build()
     *
     * <pre>
     * unitRes = unitResDictionary.getEmptyEntry();
     * activity = activityDictionary.getEmptyEntry();
     * location = locationDictionary.getEmptyEntry();
     * note = "";
     * eventTime = null;
     * wttid = "";
     * route = routeDictionary.getEmptyEntry();
     * coupled = "";
     * mileage = 0.0F;
     * </pre>
     *
     */
    public final void reset() {
        unitRes = "";
        activity = activityDictionary.getEmptyEntry();
        location = locationDictionary.getEmptyEntry();
        note = "";
        eventTimes = new ArrayList<>();
        wttid = "";
        route = routeDictionary.getEmptyEntry();
        coupled = "";
        mileage = 0.0F;
    }
}
