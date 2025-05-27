/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.marshaller.unit;

import diagrammer.tools.com.diagram.UnitDiagramHeader;
import diagrammer.tools.com.reader.marshaller.Marshaller;
import diagrammer.tools.com.util.daysrun.DaysRunUtil;
import diagrammer.tools.com.util.daysrun.JodaDaysRun;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author User
 */
public class RegexUnitHeaderMarshaller implements Marshaller<List<UnitDiagramHeader>> {

    private final Pattern diagramPattern;
    private final Pattern fleetPattern;
    private final Pattern fuelPattern;
    private final Pattern datePattern;
    private final String description;
    private final Logger logger;

    /**
     *
     * Diagram :	IW	910	(SO)	STP
     *
     * Fleet :	802/9	(Fuel Range	900) OFF :	921	(Miles from fuel	0.00) OPERATES
     * 18/01/2020 - 18/01/2020
     *
     * @param description Configuration description message
     * @param daysRunDictionary
     */
    public RegexUnitHeaderMarshaller(String description) {
        this.diagramPattern = Pattern.compile("^(?:Diagram\\s+:\\s+([A-Z][A-Z])\\s+(\\d+?)\\s+\\((.+?)\\))\\s+([LS]TP)", Pattern.MULTILINE);
        this.fleetPattern = Pattern.compile("^(?:\\s+Fleet\\s+:\\s+(.+?)\\s+\\(Fuel\\s+Range\\s+(\\d+)\\))", Pattern.MULTILINE);
        //this.fuelPattern = Pattern.compile("^(?:\\s+OFF\\s+:\\s+(\\d+?)\\s+\\(Miles\\s+from\\s+fuel\\s+(\\d+\\.\\d\\d)?\\s+\\))", Pattern.MULTILINE);
        this.fuelPattern = Pattern.compile("^\\s+OFF\\s+:\\s+(?:(\\d+))?\\s+\\(Miles\\s+from\\s+fuel\\s+(?:(\\d+\\.\\d+))?\\)", Pattern.MULTILINE);
        this.datePattern = Pattern.compile("^(?:\\s+OPERATES\\s+(\\d\\d)\\/(\\d\\d)\\/(\\d\\d\\d\\d)\\s+-\\s+(\\d\\d)\\/(\\d\\d)\\/(\\d\\d\\d\\d))", Pattern.MULTILINE);
        this.description = description;
        this.logger = LogManager.getLogger(RegexUnitHeaderMarshaller.class);
    }

    @Override
    public List<UnitDiagramHeader> marshal(List<List<String>> diagrams) {
        List<UnitDiagramHeader> marshalledHeaders
                = diagrams.
                        stream().
                        map((diagram) -> {
                            return extractHeaderDetail(diagram);
                        }).
                        collect(Collectors.toList());

        return marshalledHeaders;
    }

    @Override
    public String getDescription() {
        return description;
    }

    private UnitDiagramHeader extractHeaderDetail(List<String> diagram) {
        String fullDiagram = diagram.stream().collect(Collectors.joining("\r\n"));

        return extractHeaderDetail(fullDiagram);
    }

    private UnitDiagramHeader extractHeaderDetail(String headerString) {
        Matcher diagramMatcher = diagramPattern.matcher(headerString);
        Matcher fleetMatcher = fleetPattern.matcher(headerString);
        Matcher fuelMatcher = fuelPattern.matcher(headerString);
        Matcher dateMatcher = datePattern.matcher(headerString);

        boolean findDiagram = diagramMatcher.find();
        boolean findFleet = fleetMatcher.find();
        boolean findFuel = fuelMatcher.find();
        boolean findDate = dateMatcher.find();

        // First matcher diagramMatcher
        String depot = findDiagram
                ? diagramMatcher.group(1)
                : "XXX";

        Integer diagNo = findDiagram
                ? Integer.parseInt(diagramMatcher.group(2))
                : -1;

        String daysRun = findDiagram
                ? diagramMatcher.group(3)
                : "XXX";

        String planType = findDiagram
                ? diagramMatcher.group(4)
                : "LTP";

        // Matcher 2 : fleetMatcher
        String res = findFleet
                ? fleetMatcher.group(1)
                : "UNKWN";

        Integer fuelRange = findFleet
                ? Integer.parseInt(fleetMatcher.group(2))
                : 0;

        // Matcher 3 : fuelMatcher
        Integer previousJob = findFuel
                ? 
                Integer.parseInt(fuelMatcher.group(2) == null ? "0" : fuelMatcher.group(1))
                : 0;

        Float sodFuel = findFuel
                ? Float.parseFloat(fuelMatcher.group(2) == null ? "0.00" : fuelMatcher.group(2))
                : 0.00F;

        // Matcher 4 : dateMatcher
        Integer startDay = findDate
                ? Integer.parseInt(dateMatcher.group(1))
                : 1;

        Integer startMonth = findDate
                ? Integer.parseInt(dateMatcher.group(2))
                : 1;
        
        Integer startYear = findDate
                ? Integer.parseInt(dateMatcher.group(3))
                : 1980;

        LocalDate startDate = LocalDate.of(startYear, startMonth, startDay);

        Integer untilDay = findDate
                ? Integer.parseInt(dateMatcher.group(4))
                : 1;

        Integer untilMonth = findDate
                ? Integer.parseInt(dateMatcher.group(5))
                : 1;
        
        Integer untilYear = findDate
                ? Integer.parseInt(dateMatcher.group(6))
                : 1980;

        LocalDate endDate = LocalDate.of(untilYear, untilMonth, untilDay);
        
        JodaDaysRun daysRunObject = DaysRunUtil.getDaysRunFromString(daysRun);
        
        if(!(findDiagram && findFleet && findFuel && findDate)) {
            logger.warn("Failed to parse header");
            logger.warn("Found Diagram Numbers? : " + findDiagram);
            logger.warn("Found Fleet?           : " + findFleet);
            logger.warn("Found Fuel info?       : " + findFuel);
            logger.warn("Found Dates?           : " + findDate);
            logger.warn(headerString);
        }

        return new UnitDiagramHeader(planType, depot, diagNo, res, daysRunObject, sodFuel, startDate, endDate);
    }
}
