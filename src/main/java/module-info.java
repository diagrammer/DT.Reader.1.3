/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

module DTReader {
    requires DTCore;
    requires org.apache.poi.ooxml;
    requires org.apache.logging.log4j;
    requires opencsv;
    exports diagrammer.tools.com.reader.algorithm;
    exports diagrammer.tools.com.reader.algorithm.builder;
    exports diagrammer.tools.com.reader.dictionary;
    exports diagrammer.tools.com.reader.di;
    exports diagrammer.tools.com.reader.diagram.crew;
    exports diagrammer.tools.com.reader.diagram.unit;
    exports diagrammer.tools.com.timeline.events.builder;
    exports diagrammer.tools.com.timeline.factory;
    exports diagrammer.tools.com.reader.factory;
    exports diagrammer.tools.com.reader.marshaller;
    exports diagrammer.tools.com.reader.parsing.portion;
    exports diagrammer.tools.com.reader.parsing.splitting;
}
