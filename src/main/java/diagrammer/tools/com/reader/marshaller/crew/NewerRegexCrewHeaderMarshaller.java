/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.marshaller.crew;

import diagrammer.tools.com.diagram.CrewDiagramHeader;
import diagrammer.tools.com.reader.marshaller.Marshaller;
import diagrammer.tools.com.util.daysrun.DaysRunUtil;
import diagrammer.tools.com.util.daysrun.JodaDaysRun;
import java.time.LocalDate;
import java.time.LocalTime;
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
public class NewerRegexCrewHeaderMarshaller implements Marshaller<List<CrewDiagramHeader>> {

    private final Pattern diagAndResPattern;
    private final Pattern resPattern;
    private final Pattern bookOnPattern;
    private final Pattern bookOffPattern;
    private final Pattern daysRunPattern;
    private final Pattern startDatePattern;
    private final Pattern untilDatePattern;
    private final String description;

    private final Logger logger;

    public NewerRegexCrewHeaderMarshaller(String description) {
        this.untilDatePattern = Pattern.compile("^(?:\\s+To\\s+(\\d\\d)\\/(\\d\\d)\\/(\\d\\d\\d?\\d?))", Pattern.MULTILINE);
        this.startDatePattern = Pattern.compile("^(?:\\s+From\\s+(\\d\\d)\\/(\\d\\d)\\/(\\d\\d\\d?\\d?))", Pattern.MULTILINE);
        this.daysRunPattern = Pattern.compile("^(?:\\s+Days\\s+(.+?)\\s+)", Pattern.MULTILINE);
        this.bookOffPattern = Pattern.compile("^(?:\\s+Off\\s+(\\d\\d)\\.(\\d\\d)\\s+)", Pattern.MULTILINE);
        this.bookOnPattern = Pattern.compile("^(?:\\s+On\\s+(\\d\\d)\\.(\\d\\d)\\s+)", Pattern.MULTILINE);
        this.resPattern = Pattern.compile("^\\s+([A-Z\\/]+)\\s+(\\w+)$");
        this.diagAndResPattern = Pattern.compile("^\\s+([LS]TP)\\s+([A-Z][A-Z])\\s+(\\d\\d?\\d?\\d?)\\s+(\\w+)", Pattern.MULTILINE);
        this.description = description;
        this.logger = LogManager.getLogger(NewerRegexCrewHeaderMarshaller.class);
    }

    @Override
    public List<CrewDiagramHeader> marshal(List<List<String>> diagrams) {
        List<CrewDiagramHeader> marshalledHeaders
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

    private CrewDiagramHeader extractHeaderDetail(List<String> diagram) {
        String fullDiagram = diagram.stream().collect(Collectors.joining("\r\n"));

        return extractHeaderDetail(fullDiagram);
    }

    private CrewDiagramHeader extractHeaderDetail(String headerString) {
        Matcher diagMatcher = diagAndResPattern.matcher(headerString);
        Matcher resMatcher = resPattern.matcher(headerString);
        Matcher bookOnMatcher = bookOnPattern.matcher(headerString);
        Matcher bookOffMatcher = bookOffPattern.matcher(headerString);
        Matcher daysRunMatcher = daysRunPattern.matcher(headerString);
        Matcher startDateMatcher = startDatePattern.matcher(headerString);
        Matcher untilDateMatcher = untilDatePattern.matcher(headerString);

        boolean findDiagAndRes = diagMatcher.find();
        boolean findRes = resMatcher.find();
        boolean findBookOn = bookOnMatcher.find();
        boolean findBookOff = bookOffMatcher.find();
        boolean findDaysRun = daysRunMatcher.find();
        boolean findStartDate = startDateMatcher.find();
        boolean findUntilDate = untilDateMatcher.find();

        // Matcher 1 : matcher diagAndResMatcher
        String planType = findDiagAndRes
                ? diagMatcher.group(1)
                : "LTP";

        String depot = findDiagAndRes
                ? diagMatcher.group(2)
                : "ZZ";

        Integer diagNo = findDiagAndRes
                ? Integer.parseInt(diagMatcher.group(3))
                : -1;
        
        String res = findDiagAndRes
                ? diagMatcher.group(4) :
                "UNKNOWN";

        if (!findDiagAndRes) {
            logger.warn("Unable to parse plan type, depot, diagram, number");
        }
        
        // Matcher : resMatcher
        /*String res = findRes ? 
                resMatcher.group(1) : 
                "UNKNOWN";*/

        // Matcher 2 : bookOnMatcher
        LocalTime bookOn = findBookOn
                ? LocalTime.of(
                        Integer.parseInt(bookOnMatcher.group(1)),
                        Integer.parseInt(bookOnMatcher.group(2))
                )
                : LocalTime.of(0, 0);

        if (!findBookOn) {
            logger.warn("Unable to parse book on time");
        }

        // Matcher 3 : bookOffMatcher
        LocalTime bookOff = findBookOff
                ? LocalTime.of(
                        Integer.parseInt(bookOffMatcher.group(1)),
                        Integer.parseInt(bookOffMatcher.group(2))
                )
                : LocalTime.of(0, 0);

        if (!findBookOff) {
            logger.warn("Unable to parse book off time");
        }

        // Matcher 4 : daysRunMatcher
        String daysRun = findDaysRun ? daysRunMatcher.group(1) : "";
        JodaDaysRun daysRunObject = DaysRunUtil.getDaysRunFromString(daysRun);

        if (!findDaysRun) {
            logger.warn("Unable to parse days run");
        }

        // Matcher 5 : startDateMatcher
        LocalDate startDate = findStartDate
                ? LocalDate.of(
                        Integer.parseInt(startDateMatcher.group(3)),
                        Integer.parseInt(startDateMatcher.group(2)),
                        Integer.parseInt(startDateMatcher.group(1))
                )
                : LocalDate.of(1970, 1, 1);

        if (!findStartDate) {
            logger.warn("Unable to parse start date");
        }

        // Matcher 6 : untilDateMatcher
        LocalDate untilDate = findUntilDate
                ? LocalDate.of(
                        Integer.parseInt(untilDateMatcher.group(3)),
                        Integer.parseInt(untilDateMatcher.group(2)),
                        Integer.parseInt(untilDateMatcher.group(1))
                )
                : LocalDate.of(1970, 1, 1);

        if (!findUntilDate) {
            logger.warn("Unable to parse until date");
        }
        
        // If there were any issues, log them
        if(findBookOff && findBookOff && findDaysRun && findDiagAndRes && findStartDate && findUntilDate) {
        
        } else {
            logger.warn(headerString);
        }

        return new CrewDiagramHeader(planType, depot, diagNo, res, bookOn, bookOff, daysRunObject, startDate, untilDate);
    }
}
