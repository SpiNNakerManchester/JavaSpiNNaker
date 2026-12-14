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
 * The descriptions of various commands.
 */
final class CommandDescriptions {

    private CommandDescriptions() {
    }

    /** Description of {@code download} command. */
    static final String DOWNLOAD_DESC = "Retrieve recording regions using "
            + "classic SpiNNaker control protocol transfers.";

    /** Description of {@code gather} command. */
    static final String GATHER_DESC = "Retrieve recording regions using the "
            + "fast data streaming protocol. "
            + "Requires system cores to be fully configured.";

    /** Description of {@code dse} command. */
    static final String DSE_DESC =
            "Evaluate data specifications for all cores and upload "
            + "the results to SpiNNaker using the classic protocol.";

    /** Description of {@code dse_app} command. */
    static final String DSE_APP_DESC =
            "Evaluate data specifications for application cores "
            + "and upload the results to SpiNNaker using the classic protocol.";

    /** Description of {@code dse_app_mon} command. */
    static final String DSE_MON_DESC =
            "Evaluate data specifications for application cores "
            + "and upload the results to SpiNNaker using the fast data "
            + "streaming protocol. "
            + "Requires system cores to be fully configured, so "
            + "can't be used to set up system cores.";

    /** Description of {@code dse_sys} command. */
    static final String DSE_SYS_DESC =
            "Evaluate data specifications for system cores and "
            + "upload the results to SpiNNaker (always uses the classic "
            + "protocol).";

    /** Description of {@code iobuf} command. */
    static final String IOBUF_DESC = "Download the contents "
            + "of the IOBUF buffers and process them.";

    /** Description of {@code listen_for_unbooted} command. */
    static final String LISTEN_DESC =
            "Listen for unbooted SpiNNaker boards on the local "
            + "network. Depends on receiving broadcast UDP messages.";
}
