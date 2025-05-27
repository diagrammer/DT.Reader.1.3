/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.marshaller.unit;

import com.opencsv.bean.CsvToBeanBuilder;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBeans;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBean;
import diagrammer.tools.com.reader.marshaller.Marshaller;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;

/**
 * <p>Marshaller to marshal List&lt;List&lt;String&gt;&gt; (Each List&lt;String&gt;&gt; represents a chunk of a diagram) and marshals it
 * into a <code>List&lt;UnitDiagramBodyBeans&gt;</code></p>
 * 
 * <p>Each <code>UnitDiagramBodyBeans</code> is actually a List&lt;UnitDiagramBodyBean&gt; representing each line of a diagram as a bean.</p>
 * @author User
 */
public class OpenCSVUnitBodyMarshaller implements Marshaller<List<UnitDiagramBodyBeans>> {
    
    private final String description;

    public OpenCSVUnitBodyMarshaller(String description) {
        this.description = description;
    }

    @Override
    public List<UnitDiagramBodyBeans> marshal(List<List<String>> diagrams) {
        List<UnitDiagramBodyBeans> diagramsAsBeans = diagrams.
                stream().
                map((diagram) -> {
                    return new UnitDiagramBodyBeans(bodyToBean(diagram));
                }).
                collect(Collectors.toList());
        
        return diagramsAsBeans;
    }

    /**
     * Takes a full diagram String and reads it as a tab separated CSV. Each
     * line in the body is put into it's own bean for further processing.
     *
     * @param diagramBody
     * @return List&lt;UnitDiagramBodyBean&gt; - Lines of the diagram string a
     * bean with the fields populated with depot, diagram no etc
     */
    private List<UnitDiagramBodyBean> bodyToBean(String diagramBody) {        
        Reader bodyReader = new StringReader(diagramBody);

        // Apparently, this is how the 'tab' character ('\\t') is represented as a char
        char separator = (char) 9;

        // Do the work!
        List<UnitDiagramBodyBean> theBody = new CsvToBeanBuilder(bodyReader).
                withSeparator(separator).
                withType(UnitDiagramBodyBean.class).
                build().
                parse();

        return theBody;
    }

    /**
     * Helper function for joining together List&gt;String&lt; into a full
     * diagram string for processing.
     *
     * @param bodyList
     * @return
     */
    private List<UnitDiagramBodyBean> bodyToBean(List<String> bodyList) {
        String fullBody = bodyList.
                stream().
                map((diagramBody) -> {
                    return 
                            StringUtils.isAllEmpty(diagramBody) ? // If it an empty string
                            diagramBody.trim() : // Trim the whitespace
                            diagramBody; // Do nothing
                }).collect(Collectors.joining("\r\n"));

        return bodyToBean(fullBody);
    }

    @Override
    public String getDescription() {
        return description;
    }
}