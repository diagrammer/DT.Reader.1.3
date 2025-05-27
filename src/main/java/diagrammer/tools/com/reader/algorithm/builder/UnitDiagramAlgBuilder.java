/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.algorithm.builder;

import diagrammer.tools.com.diagram.UnitDiagramHeader;
import diagrammer.tools.com.reader.algorithm.UnitDiagramExtractorAlgorithm;
import diagrammer.tools.com.reader.parsing.portion.StringDiagramPortionExtractor;
import diagrammer.tools.com.reader.di.DiagramLoader;
import diagrammer.tools.com.reader.di.FetchFromDocX;
import diagrammer.tools.com.reader.marshaller.Marshaller;
import diagrammer.tools.com.reader.parsing.splitting.DiagramSplitter;
import diagrammer.tools.com.reader.parsing.splitting.RegexDiagramSplitter;
import diagrammer.tools.com.reader.diagram.unit.UnitDiagramBodyBeans;
import diagrammer.tools.com.reader.marshaller.unit.OpenCSVUnitBodyMarshaller;
import diagrammer.tools.com.reader.marshaller.unit.RegexUnitHeaderMarshaller;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * <p>
 * A builder for the Extraction Algorithm. Default values are set, so calling
 * build() without setting anything will create a default implementation</p>
 *
 * <p>
 * Here is a copy of the constructor which sets up the default implementation.
 * Calling <code>resetToDefault()</code> will reset the builder to the following
 * state</p>
 *
 * <pre>
 *  public final void resetToDefault() {
 *      this.diagramSplitter = new RegexDiagramSplitter(
 *              "(?:WORKS\\s+:\\s+\\d+)", "Splits into diagrams at the \"WORKS : xxx\" point from a VP Diagram Print"
 *      );
 *
 *      this.diagramLoader = new FetchFromDocX(
 *              "C:\\Users\\User\\Documents\\Diagram Print.docx",
 *              "Reads a .docx document line-by-line"
 *      );
 *
 *      this.bodyMarshaller = new NewerUnitBodyMarshaller(
 *              "Marshals bodies by using OpenCSV and parsing each line as 'tab' character"
 *      );
 *
 *      this.bodyExtractor = new StringDiagramPortionExtractor(
 *              (diagram) -> {
 *                  // Remove the header
 *                  // (First 8 lines will be header info, so we want everything *after* line 8)
 *                  return diagram.subList(8, diagram.size());
 *              },
 *              "Returns everything after the 8th line to extract the body"
 *      );
 *
 *      this.headerMarshaller = new OpenCSVUnitHeaderMarshaller(
 *              "OpenCSV implementation of Unit Header Marshaller");
 *
 *      this.headerExtractor = new StringDiagramPortionExtractor(
 *              (diagram) -> {
 *                  // Remove the body
 *                  // (First 8 lines will be header info, so we want everything *before* line 8)
 *                  return diagram.subList(0, 7);
 *              },
 *              "Returns the first 8 lines to extract the header");
 *  }
 * }</pre>
 *
 * @author User
 */
public class UnitDiagramAlgBuilder {

    private StringDiagramPortionExtractor headerExtractor;

    private Marshaller<List<UnitDiagramHeader>> headerMarshaller;

    private StringDiagramPortionExtractor bodyExtractor;

    private Marshaller<List<UnitDiagramBodyBeans>> bodyMarshaller;

    private DiagramLoader diagramLoader;

    private DiagramSplitter diagramSplitter;

    private final Logger logger;

    public UnitDiagramAlgBuilder() {
        this.logger = LogManager.getLogger(UnitDiagramAlgBuilder.class);
        resetToDefault();
    }

    /**
     * <p>
     * Resets the builder to it's initially constructed state, as shown below:
     * </p>
     *
     * <pre>
     *  public final void resetToDefault() {
     *      this.diagramSplitter = new RegexDiagramSplitter(
     *              "(?:WORKS\\s+:\\s+\\d+)", "Splits into diagrams at the \"WORKS : xxx\" point from a VP Diagram Print"
     *      );
     *
     *      this.diagramLoader = new FetchFromDocX(
     *              "C:\\Users\\User\\Documents\\Diagram Print.docx",
     *              "Reads a .docx document line-by-line"
     *      );
     *
     *      this.bodyMarshaller = new NewerUnitBodyMarshaller(
     *              "Marshals bodies by using OpenCSV and parsing each line as 'tab' character"
     *      );
     *
     *      this.bodyExtractor = new StringDiagramPortionExtractor(
     *              (diagram) -> {
     *                  // Remove the header
     *                  // (First 8 lines will be header info, so we want everything *after* line 8)
     *                  return diagram.subList(8, diagram.size());
     *              },
     *              "Returns everything after the 8th line to extract the body"
     *      );
     *
     *      this.headerMarshaller = new OpenCSVUnitHeaderMarshaller(
     *              "OpenCSV implementation of Unit Header Marshaller");
     *
     *      this.headerExtractor = new StringDiagramPortionExtractor(
     *              (diagram) -> {
     *                  // Remove the body
     *                  // (First 8 lines will be header info, so we want everything *before* line 8)
     *                  return diagram.subList(0, 7);
     *              },
     *              "Returns the first 8 lines to extract the header");
     *  }
     * }</pre>
     */
    public final void resetToDefault() {
        this.diagramSplitter = new RegexDiagramSplitter(
                "(?:WORKS\\s+:\\s+(?:\\d+)?)", "Splits into diagrams at the \"WORKS : xxx\" point from a VP Diagram Print"
        );

        this.diagramLoader = new FetchFromDocX(
                "C:\\Users\\User\\Documents\\Diagram Print.docx",
                "Reads a .docx document line-by-line"
        );

        this.bodyMarshaller = new OpenCSVUnitBodyMarshaller(
                "Marshals bodies by using OpenCSV and parsing each line as 'tab' character"
        );

        this.bodyExtractor = new StringDiagramPortionExtractor(
                (diagram) -> {
                    List<String> diagramBody = diagram.
                            stream().
                            dropWhile((t) -> {
                                boolean match = t.trim().matches(
                                        "^(?:Location\\s+Arr\\.\\s+Dep\\.\\s+Actvy\\s+I\\.D\\.\\s+Miles\\s+Coupled)"
                                );

                                return !match;
                            }).
                            collect(Collectors.toList());

                    return diagramBody.subList(1, diagramBody.size());
                },
                "Looks for the \"Locaion Arr Dep...\" header on the diagram, and takes everything after that point"
        );

        this.headerMarshaller = new RegexUnitHeaderMarshaller(
                "OpenCSV implementation of Unit Header Marshaller");

        this.headerExtractor = new StringDiagramPortionExtractor(
                (diagram) -> {
                    // Remove the body
                    // (First 8 lines will be header info, so we want everything *before* line 8)
                    return diagram.subList(0, 7);
                },
                "Returns the first 8 lines to extract the header");
    }

    public UnitDiagramExtractorAlgorithm build() {
        UnitDiagramExtractorAlgorithm algorithmBuild = new UnitDiagramExtractorAlgorithm(
                getDiagramLoader(), getDiagramSplitter(), getHeaderExtractor(), getBodyExtractor(), getHeaderMarshaller(), getBodyMarshaller());

        logger.info(algorithmBuild.getConfigurationLogMessage());

        return algorithmBuild;
    }

    /**
     * @param headerExtractor the headerExtractor to set
     * @return this
     */
    public UnitDiagramAlgBuilder setHeaderExtractor(StringDiagramPortionExtractor headerExtractor) {
        logger.info("Unit Header extractor updated");
        this.headerExtractor = headerExtractor;
        return this;
    }

    /**
     * @param headerMarshaller the headerMarshaller to set
     * @return this
     */
    public UnitDiagramAlgBuilder setHeaderMarshaller(Marshaller<List<UnitDiagramHeader>> headerMarshaller) {
        logger.info("Unit Header marshaller updated");
        this.headerMarshaller = headerMarshaller;
        return this;
    }

    /**
     * @param bodyExtractor the bodyExtractor to set
     * @return this
     */
    public UnitDiagramAlgBuilder setBodyExtractor(StringDiagramPortionExtractor bodyExtractor) {
        logger.info("Unit Body extractor updated");
        this.bodyExtractor = bodyExtractor;
        return this;
    }

    /**
     * @param bodyMarshaller the bodyMarshaller to set
     * @return this
     */
    public UnitDiagramAlgBuilder setBodyMarshaller(Marshaller<List<UnitDiagramBodyBeans>> bodyMarshaller) {
        logger.info("Unit Body marshaller updated");
        this.bodyMarshaller = bodyMarshaller;
        return this;
    }

    /**
     * @param diagramLoader the diagramLoader to set
     * @return this
     */
    public UnitDiagramAlgBuilder setDiagramLoader(DiagramLoader diagramLoader) {
        logger.info("Unit Diagram loader updated");
        this.diagramLoader = diagramLoader;
        return this;
    }

    /**
     * @param diagramSplitter the diagramSplitter to set
     * @return this
     */
    public UnitDiagramAlgBuilder setDiagramSplitter(DiagramSplitter diagramSplitter) {
        logger.info("Unit Diagram spltter updated");
        this.diagramSplitter = diagramSplitter;
        return this;
    }

    /**
     * @return the headerExtractor
     */
    public StringDiagramPortionExtractor getHeaderExtractor() {
        return headerExtractor;
    }

    /**
     * @return the headerMarshaller
     */
    public Marshaller<List<UnitDiagramHeader>> getHeaderMarshaller() {
        return headerMarshaller;
    }

    /**
     * @return the bodyExtractor
     */
    public StringDiagramPortionExtractor getBodyExtractor() {
        return bodyExtractor;
    }

    /**
     * @return the bodyMarshaller
     */
    public Marshaller<List<UnitDiagramBodyBeans>> getBodyMarshaller() {
        return bodyMarshaller;
    }

    /**
     * @return the diagramLoader
     */
    public DiagramLoader getDiagramLoader() {
        return diagramLoader;
    }

    /**
     * @return the diagramSplitter
     */
    public DiagramSplitter getDiagramSplitter() {
        return diagramSplitter;
    }
}
