/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.marshaller.crew;

import diagrammer.tools.com.reader.marshaller.Marshaller;
import com.opencsv.bean.CsvToBeanBuilder;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBean;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Marshals the Crew Diagram body into a List&lt;CrewDiagramBodyBeans&gt; 
 * @author User
 */
public class OpenCSVCrewBodyMarshaller implements Marshaller<List<CrewDiagramBodyBeans>> {
    /**
     * Takes a List of diagrams represented as a List of Strings (Individual lines) and returns them as fully marshalled
     * diagram bodies using OpenCSV
     * 
     * Helper class is CrewDiagramBodyBean.class which sets which field is which. The first 3 columns / fields are
     * ignored as they only contain header data which is dealt with by CrewHeaderMarshaller.
     * 
     * @param bodies - List&gt;List&gt;String&lt;&lt; a List of List of diagrams represented as Strings
     * @return 
     */
    private final String description;

    public OpenCSVCrewBodyMarshaller(String description) {
        this.description = description;
    }
    
    @Override
    public List<CrewDiagramBodyBeans> marshal(List<List<String>> bodies) {
        List<CrewDiagramBodyBeans> marshalledBodies = bodies.
                stream().
                map((body) -> {
                    // Turn the List<String> into a single String, each line terminated by a carriage return
                    return body.stream().collect(Collectors.joining("\r\n"));
                }).
                map((bodyString) -> {
                    // Marshall!
                    return bodyToBean(bodyString);
                }).
                collect(Collectors.toList());

        return marshalledBodies;
    }

    private CrewDiagramBodyBeans bodyToBean(String bodyString) {
        Reader bodyReader = new StringReader(bodyString);

        // Apparently, this is how the 'tab' character ('\\t') is represented as a char
        char separator = (char) 9;

        // Do the work!
        List<CrewDiagramBodyBean> theBody = new CsvToBeanBuilder(bodyReader).
                withSeparator(separator).
                withType(CrewDiagramBodyBean.class).
                build().
                parse();

        return new CrewDiagramBodyBeans(theBody);
    }

    @Override
    public String getDescription() {
        return description;
    }
}
