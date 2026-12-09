/*
 * Copyright (c) 2026 The University of Manchester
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

/**
 * The descriptions of various parameters to commands, many of which are shared.
 */
public final class ParamDescriptions {

    private ParamDescriptions() {
    }

    /** Description of {@code gatherFile} parameter. */
    public static final String GATHER =
            "The name of the gatherer description JSON file.";

    /** Description of {@code machineFile} parameter. */
    public static final String MACHINE =
            "The name of the machine description JSON file.";

    /** Description of {@code iobufMapFile} parameter. */
    public static final String MAP =
            "The name of the IOBUF map description file.";

    /** Description of {@code placementFile} parameter. */
    public static final String PLACEMENT =
            "The name of the placement description JSON file.";

    /** Description of {@code reportFolder} parameter. */
    public static final String REPORT =
            "The name of the run's reporting folder. "
            + "If not provided, no report will be written.";

    /** Description of {@code dbFile} parameter. */
    public static final String DBFILE = "The path of the buffer database.";

    /** Description of {@code dsFile} parameter. */
    public static final String DSFILE = "The path of the dataspec database.";

    /** Description of {@code logfile} parameter. */
    public static final String LOGFILE = "The name of the logfile path.";

    /** Description of {@code iobufDir} parameter. */
    public static final String IOBUFDIR = "The name of the iobuf folder.";
}
