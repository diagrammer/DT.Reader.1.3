/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.factory;

import java.util.List;

/**
 * <p>This combines headers and bodies into full diagrams for further processing. The headers and bodies will be an output from
 * the <code>DiagramLoader</code></p> which are then used for further processing into other useable classes (eg <code>TimeLine</code>)
 * @author User
 * @param <T> - What this factory is producing (Crew or unit diagrams)
 */
public interface DiagramFactory<T> {
    public List<T> createDiagrams();
}
