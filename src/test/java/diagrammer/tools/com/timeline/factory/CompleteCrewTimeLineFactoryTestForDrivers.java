/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package diagrammer.tools.com.timeline.factory;

import diagrammer.tools.com.diagram.CrewDiagramHeader;
import diagrammer.tools.com.diagram.CrewTimeLine;
import diagrammer.tools.com.reader.algorithm.builder.CrewDiagramAlgBuilder;
import diagrammer.tools.com.reader.di.FetchFromDocX;
import diagrammer.tools.com.timeline.events.ConcreteCrewDiagramEvent;
import diagrammer.tools.com.util.daysrun.DaysRunUtil;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author supershaun
 */
public class CompleteCrewTimeLineFactoryTestForDrivers {

    private static CompleteCrewTimeLineFactory factory;
    private static List<CrewTimeLine> timeLines;

    public CompleteCrewTimeLineFactoryTestForDrivers() {
    }

    @BeforeAll
    public static void setUpClass() {
        CrewDiagramAlgBuilder algBuilder = new CrewDiagramAlgBuilder();

        // Path relative to /mnt/Stuff/Documents/NetBeansProjecs/DT.Application/DT.Reader1.2.1
        algBuilder.setDiagramLoader(new FetchFromDocX("src/main/resources/Test Input #1.docx", "Driver test diagram set"));
        factory = new CompleteCrewTimeLineFactory(algBuilder);
        timeLines = factory.createTimeLines();
    }

    @AfterAll
    public static void tearDownClass() {
    }

    @BeforeEach
    public void setUp() {
    }

    @AfterEach
    public void tearDown() {
    }
    
    @Test
    public void testHeaders() {
        CrewDiagramHeader PL62Header = timeLines.get(0).getHeader();
        CrewDiagramHeader RG410Header = timeLines.get(1).getHeader();
        CrewDiagramHeader OX208Header = timeLines.get(2).getHeader();
        CrewDiagramHeader WY800Header = timeLines.get(3).getHeader();

        // Header Tests for PL 62
        assertEquals(PL62Header.getDepot(), "PL");
        assertEquals(PL62Header.getDiagNumber(), 62);
        assertEquals(PL62Header.getResource(), "DVR");
        assertEquals(PL62Header.getPlanType(), "STP");
        assertEquals(PL62Header.getBookOn(), LocalTime.of(4, 36));
        assertEquals(PL62Header.getBookOff(), LocalTime.of(13, 00));
        assertEquals(PL62Header.getDaysRun(), DaysRunUtil.getDaysRunFromString("WO"));

        // Header Tests for RG 410
        assertEquals(RG410Header.getDepot(), "RG");
        assertEquals(RG410Header.getDiagNumber(), 410);
        assertEquals(RG410Header.getResource(), "DVR");
        assertEquals(RG410Header.getPlanType(), "STP");
        assertEquals(RG410Header.getBookOn(), LocalTime.of(3, 45));
        assertEquals(RG410Header.getBookOff(), LocalTime.of(12, 10));
        assertEquals(RG410Header.getDaysRun(), DaysRunUtil.getDaysRunFromString("TWThO"));

        // Header Tests for OX 208
        assertEquals(OX208Header.getDepot(), "OX");
        assertEquals(OX208Header.getDiagNumber(), 208);
        assertEquals(OX208Header.getResource(), "DVR");
        assertEquals(OX208Header.getPlanType(), "STP");
        assertEquals(OX208Header.getBookOn(), LocalTime.of(4, 40));
        assertEquals(OX208Header.getBookOff(), LocalTime.of(13, 14));
        assertEquals(OX208Header.getDaysRun(), DaysRunUtil.getDaysRunFromString("TWThO"));

        // Header Tests for WY 800
        assertEquals(WY800Header.getDepot(), "WY");
        assertEquals(WY800Header.getDiagNumber(), 800);
        assertEquals(WY800Header.getResource(), "DVR");
        assertEquals(WY800Header.getPlanType(), "STP");
        assertEquals(WY800Header.getBookOn(), LocalTime.of(22, 00));
        assertEquals(WY800Header.getBookOff(), LocalTime.of(06, 00));
        assertEquals(WY800Header.getDaysRun(), DaysRunUtil.getDaysRunFromString("WO"));
    }
    
    @Test
    public void testEndToEndJourney() {
        // Body Tests
        List<ConcreteCrewDiagramEvent> PL62Body = timeLines.get(0).getBody();
        List<ConcreteCrewDiagramEvent> RG410Body = timeLines.get(1).getBody();
        List<ConcreteCrewDiagramEvent> OX208Body = timeLines.get(2).getBody();
        List<ConcreteCrewDiagramEvent> WY800Body = timeLines.get(3).getBody();

        // Test an end to end arrival and departure - find 2G75
        assertEquals(PL62Body.get(15).getActivity().getDiagramActivity(), "DEP");
        assertEquals(PL62Body.get(15).getLocation().getShortDesc(), "Plymouth");
        assertEquals(PL62Body.get(15).getWttid(), "2G75");

        assertEquals(PL62Body.get(16).getActivity().getDiagramActivity(), "ARR");
        assertEquals(PL62Body.get(16).getLocation().getShortDesc(), "Gunislake");
        assertEquals(PL62Body.get(16).getWttid(), "");

        // Test an end to end arrival and departure - find 1K03
        assertEquals(RG410Body.get(12).getActivity().getDiagramActivity(), "DEP");
        assertEquals(RG410Body.get(12).getEventTimes().get(0), LocalTime.of(06, 11));
        assertEquals(RG410Body.get(12).getLocation().getShortDesc(), "Bedwyn");
        assertEquals(RG410Body.get(12).getWttid(), "1K03");
        
        assertEquals(RG410Body.get(13).getActivity().getDiagramActivity(), "ARR");
        assertEquals(RG410Body.get(13).getEventTimes().get(0), LocalTime.of(06, 27));
        assertEquals(RG410Body.get(13).getLocation().getShortDesc(), "Newbury");
        assertEquals(RG410Body.get(13).getWttid(), "");
        
        assertEquals(RG410Body.get(14).getActivity().getDiagramActivity(), "DEP");
        assertEquals(RG410Body.get(14).getEventTimes().get(0), LocalTime.of(06, 28));
        assertEquals(RG410Body.get(14).getLocation().getShortDesc(), "Newbury");
        assertEquals(RG410Body.get(14).getWttid(), "1K03");

        assertEquals(RG410Body.get(15).getActivity().getDiagramActivity(), "ARR");
        assertEquals(RG410Body.get(15).getEventTimes().get(0), LocalTime.of(06, 51));
        assertEquals(RG410Body.get(15).getLocation().getShortDesc(), "Reading");
        assertEquals(RG410Body.get(15).getWttid(), "");
        
        // Test an end to end arrival and departure - find 2P24
        assertEquals(OX208Body.get(19).getActivity().getDiagramActivity(), "DEP");
        assertEquals(OX208Body.get(19).getEventTimes().get(0), LocalTime.of(07, 52));
        assertEquals(OX208Body.get(19).getLocation().getShortDesc(), "Didcot P.");
        assertEquals(OX208Body.get(19).getWttid(), "2P24");
        
        assertEquals(OX208Body.get(20).getActivity().getDiagramActivity(), "ARR");
        assertEquals(OX208Body.get(20).getEventTimes().get(0), LocalTime.of(8, 15));
        assertEquals(OX208Body.get(20).getLocation().getShortDesc(), "Reading");
        assertEquals(OX208Body.get(20).getWttid(), "");
        
        assertEquals(OX208Body.get(21).getActivity().getDiagramActivity(), "DEP");
        assertEquals(OX208Body.get(21).getEventTimes().get(0), LocalTime.of(8, 17));
        assertEquals(OX208Body.get(21).getLocation().getShortDesc(), "Reading");
        assertEquals(OX208Body.get(21).getWttid(), "2P24");

        assertEquals(OX208Body.get(22).getActivity().getDiagramActivity(), "ARR");
        assertEquals(OX208Body.get(22).getEventTimes().get(0), LocalTime.of(9, 06));
        assertEquals(OX208Body.get(22).getLocation().getShortDesc(), "Paddingtn");
        assertEquals(OX208Body.get(22).getWttid(), "");
        
        // Test an end to end arrival and departure - find 2P24
        assertEquals(WY800Body.get(11).getActivity().getDiagramActivity(), "DEP");
        assertEquals(WY800Body.get(11).getEventTimes().get(0), LocalTime.of(23, 54));
        assertEquals(WY800Body.get(11).getLocation().getShortDesc(), "WestburyE");
        assertEquals(WY800Body.get(11).getWttid(), "5C36");
        
        assertEquals(WY800Body.get(12).getActivity().getDiagramActivity(), "ARR");
        assertEquals(WY800Body.get(12).getEventTimes().get(0), LocalTime.of(23, 56));
        assertEquals(WY800Body.get(12).getLocation().getShortDesc(), "WtbyGd722");
        assertEquals(WY800Body.get(12).getWttid(), "");
        
        assertEquals(WY800Body.get(13).getActivity().getDiagramActivity(), "DEP");
        assertEquals(WY800Body.get(13).getEventTimes().get(0), LocalTime.of(23, 59));
        assertEquals(WY800Body.get(13).getLocation().getShortDesc(), "WtbyGd722");
        assertEquals(WY800Body.get(13).getWttid(), "5C36");

        assertEquals(WY800Body.get(14).getActivity().getDiagramActivity(), "ARR");
        assertEquals(WY800Body.get(14).getEventTimes().get(0), LocalTime.of(00, 02));
        assertEquals(WY800Body.get(14).getLocation().getShortDesc(), "WestbryDS");
        assertEquals(WY800Body.get(14).getWttid(), "");
        
        // Find 
    }
    
     /**
     * Test of createTimeLines method, of class CompleteCrewTimeLineFactory.
     */
    @Test
    public void testIndicativeEvents() {
        // Body Tests
        List<ConcreteCrewDiagramEvent> PL62Body = timeLines.get(0).getBody();
        List<ConcreteCrewDiagramEvent> RG410Body = timeLines.get(1).getBody();
        List<ConcreteCrewDiagramEvent> OX208Body = timeLines.get(2).getBody();
        List<ConcreteCrewDiagramEvent> WY800Body = timeLines.get(3).getBody();

        // Tests for PL62
        // Test an indicative arrival - (08.14) arrival for 2G75
        assertEquals(PL62Body.get(14).getActivity().getDiagramActivity(), "ARR");
        assertEquals(PL62Body.get(14).isIndicativeTime(), true);
        assertEquals(PL62Body.get(14).getEventTimes().get(0), LocalTime.of(8, 14));
        assertEquals(PL62Body.get(14).getTimeSeparator(), ".");

        // Test an individual departure (06+52) from Plymouth on non WTTID line
        assertEquals(PL62Body.get(4).getActivity().getDiagramActivity(), "DEP");
        assertEquals(PL62Body.get(4).isIndicativeTime(), true);
        assertEquals(PL62Body.get(4).getEventTimes().get(0), LocalTime.of(06, 52));
        assertEquals(PL62Body.get(4).getTimeSeparator(), ".");
        
        //Tests for RG410 - Reading arr (08+34)
        assertEquals(RG410Body.get(27).getActivity().getDiagramActivity(), "ARR");
        assertEquals(RG410Body.get(27).isIndicativeTime(), true);
        assertEquals(RG410Body.get(27).getEventTimes().get(0), LocalTime.of(8, 34));
        assertEquals(RG410Body.get(27).getTimeSeparator(), ".");
        
        //Tests for OX410 - Oxford arr (06+37)
        assertEquals(OX208Body.get(11).getActivity().getDiagramActivity(), "ARR");
        assertEquals(OX208Body.get(11).isIndicativeTime(), true);
        assertEquals(OX208Body.get(11).getEventTimes().get(0), LocalTime.of(6, 37));
        assertEquals(OX208Body.get(11).getTimeSeparator(), "+");
        
        //Tests for WY800 - WestbryDS dep (04+49) for 3O71
        assertEquals(WY800Body.get(33).getActivity().getDiagramActivity(), "DEP");
        assertEquals(WY800Body.get(33).isIndicativeTime(), true);
        assertEquals(WY800Body.get(33).getEventTimes().get(0), LocalTime.of(4, 49));
        assertEquals(WY800Body.get(33).getTimeSeparator(), "+");
        assertEquals(WY800Body.get(33).getWttid(), "3O71");
        // TODO review the generated test code and remove the default call to fail.
        //fail("The test case is a prototype.");
    }
    
     /**
     * Test of createTimeLines method, of class CompleteCrewTimeLineFactory.
     */
    @Test
    public void testDOO() {
        // Body Tests
        //List<ConcreteCrewDiagramEvent> PL62Body = timeLines.get(0).getBody();
        //List<ConcreteCrewDiagramEvent> RG410Body = timeLines.get(1).getBody();
        List<ConcreteCrewDiagramEvent> OX208Body = timeLines.get(2).getBody();
        List<ConcreteCrewDiagramEvent> WY800Body = timeLines.get(3).getBody();

        //Tests for OX410 - Oxford arr (06+37)
        assertEquals(OX208Body.get(12).getCross(), "DOO");
        assertEquals(OX208Body.get(23).getCross(), "DOO");
        assertEquals(OX208Body.get(40).getCross(), "DOO");
        assertEquals(OX208Body.get(42).getCross(), "DOO");
        
        //Tests for WY800 - WestbryDS dep (04+49) for 3O71
        assertEquals(WY800Body.get(11).getCross(), "DOO");
        assertEquals(WY800Body.get(20).getCross(), "DOO");
        assertEquals(WY800Body.get(33).getCross(), "D PREP");
        assertEquals(WY800Body.get(38).getCross(), "D PREP");
        assertEquals(WY800Body.get(48).getCross(), "D PREP");
        assertEquals(WY800Body.get(53).getCross(), "DOO");
        
        fail("DOO found in GSMR column, not Refs column");
        
        // New bug found! DOO being populated in GSMR vice Refs!
        
        // TODO review the generated test code and remove the default call to fail.
        //fail("The test case is a prototype.");
    }
     
    /**
     * Test of createTimeLines method, of class CompleteCrewTimeLineFactory.
     */
    @Test
    public void testPNB() {
        List<ConcreteCrewDiagramEvent> PL62Body = timeLines.get(0).getBody();
        List<ConcreteCrewDiagramEvent> RG410Body = timeLines.get(1).getBody();
        List<ConcreteCrewDiagramEvent> OX208Body = timeLines.get(2).getBody();
        List<ConcreteCrewDiagramEvent> WY800Body = timeLines.get(3).getBody();

        // BREAK 0739 - 0809
        assertEquals(PL62Body.get(10).getActivity().getDiagramActivity(), "BREAK");
        assertEquals(PL62Body.get(10).getEventTimes().get(0), LocalTime.of(7, 39));
        assertEquals(PL62Body.get(10).getEventTimes().get(1), LocalTime.of(8, 9));
        
        // PNB 0806 - 0836
        assertEquals(RG410Body.get(24).getActivity().getDiagramActivity(), "PNB");
        assertEquals(RG410Body.get(24).getEventTimes().get(0), LocalTime.of(8, 6));
        assertEquals(RG410Body.get(24).getEventTimes().get(1), LocalTime.of(8, 36));
        
        // PNB 1029 - 1059
        assertEquals(OX208Body.get(28).getActivity().getDiagramActivity(), "PNB");
        assertEquals(OX208Body.get(28).getEventTimes().get(0), LocalTime.of(10, 29));
        assertEquals(OX208Body.get(28).getEventTimes().get(1), LocalTime.of(10, 59));
        
        // PNB AS REQUIRED
        assertEquals(WY800Body.get(59).getActivity().getDiagramActivity(), "PNB");
        assertEquals(WY800Body.get(59).getNote(), "AS REQUIRED");

    }
    
    @Test
    public void test() {
        assertNull(null);
    }
}
