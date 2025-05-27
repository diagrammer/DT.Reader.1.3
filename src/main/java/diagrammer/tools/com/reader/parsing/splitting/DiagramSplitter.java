/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.parsing.splitting;

import java.util.List;

/**
 *
 * @author User
 */
public interface DiagramSplitter {
    public List<String> splitDiagrams(String diagrams);
    public String getDescription();
}
