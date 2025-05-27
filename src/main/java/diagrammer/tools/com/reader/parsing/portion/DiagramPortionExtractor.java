/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.parsing.portion;

import java.util.List;

/**
 *
 * @author User
 */
public interface DiagramPortionExtractor {
    public List<List<String>> extractFromDiagram(List<String> diagramArray);
    public String getDescription();
}
