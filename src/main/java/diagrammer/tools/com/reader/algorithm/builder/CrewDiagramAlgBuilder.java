/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package diagrammer.tools.com.reader.algorithm.builder;

import diagrammer.tools.com.diagram.CrewDiagramHeader;
import diagrammer.tools.com.reader.algorithm.CrewDiagramExtractorAlgorithm;
import diagrammer.tools.com.reader.parsing.portion.StringDiagramPortionExtractor;
import diagrammer.tools.com.reader.di.DiagramLoader;
import diagrammer.tools.com.reader.di.FetchFromDocX;
import diagrammer.tools.com.reader.marshaller.crew.OpenCSVCrewBodyMarshaller;
import diagrammer.tools.com.reader.marshaller.Marshaller;
import diagrammer.tools.com.reader.parsing.splitting.DiagramSplitter;
import diagrammer.tools.com.reader.parsing.splitting.RegexDiagramSplitter;
import diagrammer.tools.com.reader.diagram.crew.CrewDiagramBodyBeans;
import diagrammer.tools.com.reader.marshaller.crew.NewerRegexCrewHeaderMarshaller;
import diagrammer.tools.com.reader.parsing.portion.DiagramPortionExtractor;
import java.util.List;
import java.util.regex.Pattern;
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
 * public CrewDiagramAlgSetupBuilder() {
 *      this.diagramSplitter = new RegexDiagramSplitter("Routes\\s+(?:[A-Z][A-Z][A-Z]\\s+)+Circuit\\s+Lodge Turn");
 *      this.diagramLoader = new FetchFromDocX("C:\\Users\\User\\Documents\\All SX Dvrs.docx");
 *      this.bodyMarshaller = new CrewBodyMarshaller();
 *      this.bodyExtractor = new StringDiagramExtractor((diagram) -> {
 *          // Remove the header
 *          // (First 8 lines will be header info, so we want everything *after* line 8)
 *          return diagram.subList(5, diagram.size());
 *      });
 *      this.headerMarshaller = new CrewHeaderMarshaller();
 *      this.headerExtractor = new StringDiagramExtractor((diagram) -> {
 *      // Remove the body
 *      // (First 12 lines will contain the header info -- the crew diagram body and header is mangled together)
 *      return diagram.subList(0, 13);
 *  });
 * }</pre>
 *
 * @author User
 */
public class CrewDiagramAlgBuilder {

    private DiagramPortionExtractor headerExtractor;

    private Marshaller<List<CrewDiagramHeader>> headerMarshaller;

    private DiagramPortionExtractor bodyExtractor;

    private Marshaller<List<CrewDiagramBodyBeans>> bodyMarshaller;

    private DiagramLoader diagramLoader;

    private DiagramSplitter diagramSplitter;

    private final Logger logger;

    public CrewDiagramAlgBuilder() {
        this.logger = LogManager.getLogger(CrewDiagramAlgBuilder.class);
        resetToDefault();
    }

    /**
     * <p>
     * Resets the builder to it's initially constructed state, as shown below:
     * </p>
     *
     * <pre>
     *
     * public final void resetToDefault() {
     *      this.diagramSplitter = new RegexDiagramSplitter(
     *          "(?:\\s+Turn No\\s+Loco\\/\\s+Acti\\s+Train Working\\s+Train\\s+GSMR\\s+Cross\\s+Days)",
     *          "Splits crew diagrams by header by regex");
     *
     *      this.diagramLoader = new FetchFromDocX(
     *          "C:\\Users\\User\\Documents\\All SX Dvrs.docx",
     *          "Reads a .docx file line by line"
     *      );
     *
     *      this.bodyMarshaller = new CrewBodyMarshaller(
     *          "Marshals bodies by using OpenCSV and parsing each line as 'tab' character"
     *      );
     *
     *      this.bodyExtractor = new StringDiagramPortionExtractor(
     *          (diagram) -> {
     *              // Remove the header
     *              // (First 5 lines will be header info, so we want everything *after* line 5)
     *              return diagram.subList(4, diagram.size() - 1);
     *          },
     *          "Removes first 5 lines of the diagram to get the header"
     *      );
     *
     *      this.headerMarshaller = new OpenCSVCrewHeaderMarshaller(
     *      "Uses OpenCSV to marshal headers");
     *
     *      this.headerExtractor = new StringDiagramPortionExtractor(
     *          (diagram) -> {
     *              // Remove the body
     *              // (Lines 2 - 12 -- the crew diagram body and header is mangled together)
     *              return diagram.subList(2, 11);
     *          },
     *          "Returns lines 2 - 12 lines for the header extraction");
     *      }
     * </pre>
     */
    public final void resetToDefault() {
        this.diagramSplitter = new RegexDiagramSplitter(
                "(?:\\s+Turn No\\s+Loco\\/\\s+Acti\\s+Train Working\\s+Train\\s+GSMR\\s+Cross\\s+Days)",
                "Splits crew diagrams by header by regex");

        this.diagramLoader = new FetchFromDocX(
                "C:\\Users\\User\\Documents\\All SX Dvrs.docx",
                "Reads a .docx file line by line"
        );
        this.bodyMarshaller = new OpenCSVCrewBodyMarshaller(
                "Marshals bodies by using OpenCSV and parsing each line as 'tab' character"
        );

        this.bodyExtractor = new StringDiagramPortionExtractor(
                (diagram) -> {
                    // Remove the header
                    // (First 5 lines will be header info, so we want everything *after* line 5)
                    return diagram.subList(4, diagram.size() - 1);
                },
                "Removes first 5 lines of the diagram to get the header"
        );

        this.headerMarshaller = new NewerRegexCrewHeaderMarshaller(
                "Uses regex to pickout the header detail");

        this.headerExtractor = new StringDiagramPortionExtractor(
                (diagram) -> {
                    // Take as many lines until a "To dd/mm/yyyy" is encountered
                    List<String> lines = diagram.
                            stream().
                            takeWhile((t) -> {
                                return !Pattern.
                                        compile(
                                                "^(?:\\s+To\\s+\\d\\d\\/\\d\\d\\/\\d\\d\\d\\d)"
                                        ).
                                        asPredicate().
                                        test(t);
                            }).
                            collect(Collectors.toList());
                    
                    // Add the line containing the date
                    lines.add(diagram.get(lines.size()));

                    return lines;

                    //return diagram.subList(2, diagram.size() > 12 ? 13 : 11);
                },
                "Reads until a 'To dd/mm/yyyy' is encountered");
    }

    public CrewDiagramExtractorAlgorithm build() {
        CrewDiagramExtractorAlgorithm factory = new CrewDiagramExtractorAlgorithm(
                getDiagramLoader(), getDiagramSplitter(), getHeaderExtractor(), getBodyExtractor(), getHeaderMarshaller(), getBodyMarshaller());

        logger.info(factory.getConfigurationLogMessage());

        return factory;
    }

    /**
     * @param headerExtractor the headerExtractor to set
     * @return this
     */
    public CrewDiagramAlgBuilder setHeaderExtractor(DiagramPortionExtractor headerExtractor) {
        logger.info("Crew Header extractor updated");
        this.headerExtractor = headerExtractor;
        return this;
    }

    /**
     * @param headerMarshaller the headerMarshaller to set
     * @return this
     */
    public CrewDiagramAlgBuilder setHeaderMarshaller(Marshaller<List<CrewDiagramHeader>> headerMarshaller) {
        logger.info("Crew Header marshaller updated");
        this.headerMarshaller = headerMarshaller;
        return this;
    }

    /**
     * @param bodyExtractor the bodyExtractor to set
     * @return this
     */
    public CrewDiagramAlgBuilder setBodyExtractor(DiagramPortionExtractor bodyExtractor) {
        logger.info("Crew Body extractor updated");
        this.bodyExtractor = bodyExtractor;
        return this;
    }

    /**
     * @param bodyMarshaller the bodyMarshaller to set
     * @return this
     */
    public CrewDiagramAlgBuilder setBodyMarshaller(Marshaller<List<CrewDiagramBodyBeans>> bodyMarshaller) {
        logger.info("Crew Body marshaller updated");
        this.bodyMarshaller = bodyMarshaller;
        return this;
    }

    /**
     * @param diagramLoader the diagramLoader to set
     * @return this
     */
    public CrewDiagramAlgBuilder setDiagramLoader(DiagramLoader diagramLoader) {
        logger.info("Crew Diagram loader updated");
        this.diagramLoader = diagramLoader;
        return this;
    }

    /**
     * @param diagramSplitter the diagramSplitter to set
     * @return this
     */
    public CrewDiagramAlgBuilder setDiagramSplitter(DiagramSplitter diagramSplitter) {
        logger.info("Crew Diagram splitter updated");
        this.diagramSplitter = diagramSplitter;
        return this;
    }

    /**
     * @return the headerExtractor
     */
    public DiagramPortionExtractor getHeaderExtractor() {
        return headerExtractor;
    }

    /**
     * @return the headerMarshaller
     */
    public Marshaller<List<CrewDiagramHeader>> getHeaderMarshaller() {
        return headerMarshaller;
    }

    /**
     * @return the bodyExtractor
     */
    public DiagramPortionExtractor getBodyExtractor() {
        return bodyExtractor;
    }

    /**
     * @return the bodyMarshaller
     */
    public Marshaller<List<CrewDiagramBodyBeans>> getBodyMarshaller() {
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
