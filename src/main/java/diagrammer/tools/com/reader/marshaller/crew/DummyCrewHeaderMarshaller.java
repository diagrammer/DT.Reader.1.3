/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.marshaller.crew;

import diagrammer.tools.com.diagram.CrewDiagramHeader;
import diagrammer.tools.com.reader.marshaller.Marshaller;
import diagrammer.tools.com.util.daysrun.JodaDaysRun;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * This creates the a dummy header for each diagram with depot ZZ and number derived from the index
 * of where the diagram appears in the list
 *
 * @author User
 */
public class DummyCrewHeaderMarshaller implements Marshaller<List<CrewDiagramHeader>> {

    private final String description;

    public DummyCrewHeaderMarshaller(String description) {
        this.description = description;
    }

    @Override
    public List<CrewDiagramHeader> marshal(List<List<String>> diagrams) {
        // Make the diagram headers machine / OOP friendly
        List<CrewDiagramHeader> parsedHeaders = IntStream.
                range(0, diagrams.size()).
                mapToObj((diagNo) -> {
                    return new CrewDiagramHeader("STP", "ZZ", diagNo + 1, "DVR", LocalTime.of(0, 1), LocalTime.of(23, 59), new JodaDaysRun(0, "DUMMY", 7, new ArrayList<>()), LocalDate.parse("01/01/2020"), LocalDate.parse("01/01/2020"));
                }).
                collect(Collectors.toList());

        return parsedHeaders;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
