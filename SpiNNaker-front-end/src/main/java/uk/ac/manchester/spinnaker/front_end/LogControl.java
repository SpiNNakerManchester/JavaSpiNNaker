/*
 * Copyright (c) 2018 The University of Manchester
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package uk.ac.manchester.spinnaker.front_end;

import static java.lang.System.getProperty;
import static org.apache.logging.log4j.Level.DEBUG;
import static org.apache.logging.log4j.Level.ERROR;
import static org.apache.logging.log4j.Level.INFO;
import static org.apache.logging.log4j.core.Filter.Result.ACCEPT;
import static org.apache.logging.log4j.core.Filter.Result.DENY;
import static org.apache.logging.log4j.core.appender.ConsoleAppender.Target.SYSTEM_ERR;
import static org.apache.logging.log4j.core.config.Configurator.reconfigure;
import static org.apache.logging.log4j.core.config.builder.api.ConfigurationBuilderFactory.newConfigurationBuilder;

import java.io.File;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.appender.ConsoleAppender;
import org.apache.logging.log4j.core.appender.FileAppender;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.builder.api.ConfigurationBuilder;
import org.apache.logging.log4j.core.config.builder.api.FilterComponentBuilder;
import org.apache.logging.log4j.core.config.builder.api.LayoutComponentBuilder;
import org.apache.logging.log4j.core.config.builder.api.LoggerComponentBuilder;
import org.apache.logging.log4j.core.config.builder.api.RootLoggerComponentBuilder;

/**
 * Utilities for working with the log. <em>This should be the only place in our
 * Java code that directly talks about log4j.</em>
 */
public final class LogControl {

    private final ConfigurationBuilder<? extends Configuration> builder;

    private LogControl() {
        builder = newConfigurationBuilder();
    }

    private FilterComponentBuilder filter(String level) {
        return builder.newFilter("ThresholdFilter", ACCEPT, DENY)
                .addAttribute(Attrs.LEVEL, level);
    }

    private LayoutComponentBuilder layout(String pattern) {
        return builder.newLayout("PatternLayout").addAttribute(Attrs.PATTERN,
                pattern);
    }

    private static Level debugIfDefined(String propertyName) {
        return getProperty(propertyName) == null ? INFO : DEBUG;
    }

    private RootLoggerComponentBuilder rootLog(String level) {
        return builder.newRootLogger(level)
                .add(builder.newAppenderRef(Loggers.MAIN))
                .add(builder.newAppenderRef(Loggers.CON));
    }

    private LoggerComponentBuilder parallelLog(String name) {
        return builder.newLogger(name, DEBUG)
                .add(builder.newAppenderRef(Loggers.PARALLEL))
                .add(builder.newAppenderRef(Loggers.CON))
                .addAttribute(Attrs.ADDITIVITY, false);
    }

    private LoggerComponentBuilder basicLog(String name, String prop) {
        return builder.newLogger(name, debugIfDefined(prop));
    }

    private Configuration configuration(File logfile, String level) {
        builder.setStatusLevel(ERROR).add(rootLog(level))
                .add(parallelLog(Classes.DATA_GATHERER))
                .add(parallelLog(Classes.RR_DATA_GATHERER))
                .add(parallelLog(Classes.FAST_EXEC))
                .add(parallelLog(Classes.BASE_EXEC))
                .add(basicLog(Classes.UDP_CONN, Props.UDP_LOGGING))
                .add(builder
                        .newAppender(Loggers.CON, ConsoleAppender.PLUGIN_NAME)
                        .addAttribute(Attrs.TARGET, SYSTEM_ERR)
                        .add(filter(level)).add(layout(Patterns.CON)))
                .add(builder.newAppender(Loggers.MAIN, FileAppender.PLUGIN_NAME)
                        .addAttribute(Attrs.FILE, logfile.getAbsolutePath())
                        .add(filter(level)).add(layout(Patterns.MAIN)))
                .add(builder
                        .newAppender(Loggers.PARALLEL, FileAppender.PLUGIN_NAME)
                        .addAttribute(Attrs.FILE, logfile.getAbsolutePath())
                        .add(filter(level)).add(layout(Patterns.PARALLEL)));
        return builder.build();
    }

    /**
     * Initialise the logging subsystem to log to the correct file.
     * <p>
     * Note that this reads system properties, and probably should only be
     * called once.
     *
     * @param logfile
     *            The path where the log should write.
     */
    public static void setLogfile(File logfile) {
        var level = getProperty(Props.LOGGING_LEVEL_NAME, "info");
        var lc = new LogControl();
        reconfigure(lc.configuration(logfile, level));
    }

    /** The names of appenders. */
    private final class Loggers {

        private Loggers() {
        }

        /** Main log appender. */
        static final String MAIN = "tofile";

        /** Console log appender. */
        static final String CON = "con";

        /** Parallel (board-localised) operation log appender. */
        static final String PARALLEL = "parallog";
    }

    /** The names of relevant system properties. */
    private final class Props {

        private Props() {
        }

        /** Logging level property. */
        static final String LOGGING_LEVEL_NAME = "logging.level";

        /** UDP low-level logging level property. */
        static final String UDP_LOGGING = "logging.udp";
    }

    /** The names of actual loggers (class names). */
    private final class Classes {

        private Classes() {
        }

        /** Base for logging domains (package name). */
        static final String BASE = "uk.ac.manchester.spinnaker.";

        /** Gatherer logging domain. */
        static final String DATA_GATHERER =
                BASE + "front_end.download.DataGatherer";

        /** Gatherer logging domain. */
        static final String RR_DATA_GATHERER =
                BASE + "front_end.download.RecordingRegionDataGatherer";

        /** Executor logging domain. */
        static final String FAST_EXEC =
                BASE + "front_end.dse.FastExecuteDataSpecification";

        /** Executor logging domain. */
        static final String BASE_EXEC =
                BASE + "front_end.dse.HostExecuteDataSpecification";

        /** Low-level logging domain. */
        static final String UDP_CONN = BASE + "connections.UDPConnection";

    }

    /** The names of various attributes of logger components. */
    private final class Attrs {

        private Attrs() {
        }

        /** Control attribute. */
        static final String ADDITIVITY = "additivity";

        /** Control attribute. */
        static final String LEVEL = "level";

        /** Control attribute. */
        static final String FILE = "fileName";

        /** Control attribute. */
        static final String PATTERN = "pattern";

        /** Control attribute. */
        static final String TARGET = "target";
    }

    /** The patterns used by loggers. */
    private final class  Patterns {

        private Patterns() {
        }

        /** Console log message pattern. */
        static final String CON = "%p: %m%n";

        /** Main log message pattern. */
        static final String MAIN = "%d{HH:mm:ss.SSS} %-5p %c{1}:%L - %m%n";

        /** Parallel (board-localised) log message pattern. */
        static final String PARALLEL =
                "%d{HH:mm:ss.SSS} %-5p %c{1}:%L %X{boardRoot} %m%n";
    }
}
