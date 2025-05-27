/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.parsing.splitting;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author User
 */
public class TrimmingRegexDiagramSplitter implements DiagramSplitter {

    private final String regex;
    private final String description;

    public TrimmingRegexDiagramSplitter(String regex, String description) {
        this.regex = regex;
        this.description = description;
    }

    @Override
    public List<String> splitDiagrams(String diagramString) {
        String[] diagrams = diagramString.split(regex);

        List<String> trimmedDiagrams = Arrays.
                stream(diagrams).
                map((t) -> {
                    return t.trim(); //To change body of generated lambdas, choose Tools | Templates.
                }).
                collect(Collectors.toList());

        return trimmedDiagrams;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
