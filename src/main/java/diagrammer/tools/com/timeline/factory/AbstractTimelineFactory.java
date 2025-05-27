/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.timeline.factory;

import java.util.List;

/**
 *
 * @author User
 * @param <T> - The kind of TimeLines being produced
 */
public interface AbstractTimelineFactory<T> {
    List<T> createTimeLines();    
}
