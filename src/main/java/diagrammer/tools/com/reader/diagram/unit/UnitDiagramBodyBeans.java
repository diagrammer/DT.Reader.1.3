/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.diagram.unit;

import java.util.List;

/**
 *  Container class for a List&lt;UnitDiagramBodyBean&gt;
 * @author User
 */
public class UnitDiagramBodyBeans {
    private final List<UnitDiagramBodyBean> beans;

    public UnitDiagramBodyBeans(List<UnitDiagramBodyBean> beans) {
        this.beans = beans;
    }

    /**
     * @return the beans
     */
    public List<UnitDiagramBodyBean> getBeans() {
        return beans;
    }
}
