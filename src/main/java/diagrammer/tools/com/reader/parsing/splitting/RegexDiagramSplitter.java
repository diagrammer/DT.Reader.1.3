/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.parsing.splitting;

import java.util.Arrays;
import java.util.List;

/**
 *
 * @author User
 */
public class RegexDiagramSplitter implements DiagramSplitter {

    private final String regex;
    private final String description;

    public RegexDiagramSplitter(String regex, String description) {
        this.regex = regex;
        this.description = description;
    }

    @Override
    public List<String> splitDiagrams(String diagramString) {
        String[] diagrams = diagramString.split(regex);

        return Arrays.asList(diagrams);
    }

    @Override
    public String getDescription() {
        return description;
    }
}
