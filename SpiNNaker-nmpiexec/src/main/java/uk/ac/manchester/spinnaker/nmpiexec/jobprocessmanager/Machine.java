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
package uk.ac.manchester.spinnaker.nmpiexec.jobprocessmanager;

import uk.ac.manchester.spinnaker.nmpi.model.machine.SpinnakerMachine;

import static java.lang.String.format;
import static java.util.Objects.nonNull;

/**
 * A description of a machine.
 */
class Machine {
    /** The machine. Knows its service URL. */
    private SpinnakerMachine machine;

    /** The service URL. */
    private String url;

    /**
     * Create a machine known by object.
     *
     * @param machine
     *            The machine object.
     */
    Machine(final SpinnakerMachine machine) {
        this.machine = machine;
    }

    /**
     * Create a machine known by service job name.
     *
     * @param baseUrl
     *            The base URL for the machine.
     * @param id
     *            The ID for the job.
     */
    Machine(final String baseUrl, final int id) {
        this.url = format("%sjob/%d/machine", baseUrl, id);
    }

    /**
     * Get the machine.
     *
     * @return the machine
     */
    SpinnakerMachine getMachine() {
        return machine;
    }

    /**
     * Get the URL.
     *
     * @return the URL
     */
    String getURL() {
        return url;
    }

    @Override
    public String toString() {
        if (nonNull(machine)) {
            return machine.toString();
        }
        return url;
    }
}

