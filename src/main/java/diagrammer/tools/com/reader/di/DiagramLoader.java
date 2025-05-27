/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.di;

import java.util.List;

/**
 *  Dependency injector for fetching diagrams
 * @author User
 */
public interface DiagramLoader {
    /**
     * Concrete implementation of fetching the diagrams
     * @return 
     */
    public List<String> fetchDiagrams();
    
    /**
     * A simple descriptor for logging configuration info
     * @return 
     */
    public String getDescription();
}
