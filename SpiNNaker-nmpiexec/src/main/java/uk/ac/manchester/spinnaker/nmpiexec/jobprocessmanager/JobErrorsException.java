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

import uk.ac.manchester.spinnaker.nmpiexec.job_parameters.JobParametersFactoryException;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Map;

/**
 * Exception indicating errors with the job factory.
 */
@SuppressWarnings("serial")
class JobErrorsException extends IOException {
    /** The error message of the exception. */
    private static final String MAIN_MSG = "The job type was recognised"
            + " by at least one factory, but could not be decoded.  The"
            + " errors are as follows:";

    /**
     * Builds an error message from a map of errors.
     *
     * @param errors
     *            The errors to use.
     * @return An exception containing the errors.
     */
    private static String buildMessage(
            final Map<String, ? extends Exception> errors) {
        var buffer = new StringWriter();
        var bufferWriter = new PrintWriter(buffer);
        bufferWriter.println(MAIN_MSG);
        for (final var key : errors.keySet()) {
            bufferWriter.print(key);
            bufferWriter.println(":");
            errors.get(key).printStackTrace(bufferWriter);
            bufferWriter.println();
        }
        return buffer.toString();
    }

    /**
     * Creates an exception from a set of errors.
     *
     * @param errors
     *            The errors to build the exception from
     */
    JobErrorsException(
            final Map<String, JobParametersFactoryException> errors) {
        super(buildMessage(errors));
    }
}
