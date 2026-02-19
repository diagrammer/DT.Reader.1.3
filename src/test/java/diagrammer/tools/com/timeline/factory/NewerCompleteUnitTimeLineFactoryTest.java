/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package diagrammer.tools.com.timeline.factory;

import diagrammer.tools.com.diagram.UnitTimeLine;
import diagrammer.tools.com.reader.algorithm.builder.UnitDiagramAlgBuilder;
import diagrammer.tools.com.reader.config.DTReaderConfig;
import diagrammer.tools.com.reader.di.FetchFromDocX;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 *
 * @author supershaun
 */
public class NewerCompleteUnitTimeLineFactoryTest {

    public NewerCompleteUnitTimeLineFactoryTest() {
    }

    /**
     * Test of createTimeLines method, of class CompleteUnitTimeLineFactory.
     */
    @Test
    public void testCreateTimeLines() {
        final String PATH = DTReaderConfig.get("diagrams.input.path") + DTReaderConfig.get("unitdiagrams.filename");

        UnitDiagramAlgBuilder algBuilder = new UnitDiagramAlgBuilder().setDiagramLoader(new FetchFromDocX(PATH, "Just a loader"));

        var factory = new UpdatedCompleteUnitTimeLineFactory(algBuilder);
        
        List<UnitTimeLine> unitTimeLines = factory.createTimeLines();

        unitTimeLines.stream().forEach((t) -> {
            System.out.println(t.getHeader());
            
            t.getBody().forEach((u) -> {
                System.out.println(u);
            });
        });
    }
}
