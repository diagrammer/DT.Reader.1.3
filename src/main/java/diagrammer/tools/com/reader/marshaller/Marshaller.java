/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.marshaller;

import java.util.List;

/**
 * <p>Interface used to marshal List&lt;List&lt;String&gt;&gt; (Each List&lt;String&gt;&gt; represents a chunk of a diagram, typically
 * a header or a body</p>
 * @author User
 * @param <T> - Output type (typically List&lt;CrewDiagramHeadr&gt;
 * 
 */
public interface Marshaller<T> {
    public T marshal(List<List<String>> diagram);
    public String getDescription();
}
