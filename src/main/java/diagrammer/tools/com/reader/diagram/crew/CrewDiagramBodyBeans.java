/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.diagram.crew;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author User
 */
public class CrewDiagramBodyBeans {

    private final List<CrewDiagramBodyBean> beans;

    public CrewDiagramBodyBeans(List<CrewDiagramBodyBean> beans) {
        this.beans = beans;
    }

    /**
     * @return the beans
     */
    public List<CrewDiagramBodyBean> getBeans() {
        return beans;
    }

    @Override
    public String toString() {
        String body = beans.
                stream().
                map((t) -> {
                    return t.toString();
                }).
                collect(Collectors.joining("\t\n"));

        return body;
    }
;
}
