/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.parsing.portion;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Takes a diagram which is represented as List&gt;String&lt;
 * @author User
 */

public class StringDiagramPortionExtractor implements DiagramPortionExtractor {
    private final Function<List<String>, List<String>> getter;
    private final String description;

    /**
     * The Function is for applying to a diagram which is in List&gt;String&lt;
     * @param getter
     * @param description - A simple String description for logging purposes
     */
    public StringDiagramPortionExtractor(Function<List<String>, List<String>> getter, String description) {
        this.getter = getter;
        this.description = description;
    }
    
    /**
     * This trims a full String diagram, splits it out in a List&gt;String&lt; where
     * each element is a line from the full diagram, filters out anything that
     * might not be a diagram (Anything less that 8 lines is what has been used
     * here), and finally creates a takes a getter function to determine which
     * lines are to be taken from the diagram.
     *
     * e.g. for headers
     * <pre>
     * // Remove the body
     * // (First 8 lines will be header info, so we want everything *before* line 8)
     * return diagram.subList(0, 7);</pre>
     *
     * for the body // Remove the header // (First 8 lines will be header info,
     * so we want everything *after* line 8) return diagram.subList(8,
     * diagram.size());
     *
     * @param diagramArray - a full string representation of a diagram (see
     * start of class for what this looks like)
     * diagram to retrieve
     * @return
     */
    @Override
    public List<List<String>> extractFromDiagram(List<String> diagramArray) {
        // Creates the diagram bodies for 'CSV' parsing
        List<List<String>> extraction = diagramArray.
                stream().
                map((diagram) -> {
                    // Trim the leading white space from the diagram
                    return diagram.trim();
                }).
                map((diagram) -> {
                    // Split back out into lines (creates a List<String> where the index is the line number in the diagram)
                    return Arrays.asList(diagram.split("\\r\\n"));
                }).
                filter((diagram) -> {
                    // Make sure there are no potential errant diagram entries 
                    // Used to filter out "End of report" which 1 or 2 lines which would
                    // make the next operation fail!
                    return diagram.size() > 8;
                }).
                map(getter).
                collect(Collectors.toList());

        // Best be safe than sorry
        assert !extraction.contains(null);

        //bodyToBean(diagrams.get(0));
        return extraction;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
