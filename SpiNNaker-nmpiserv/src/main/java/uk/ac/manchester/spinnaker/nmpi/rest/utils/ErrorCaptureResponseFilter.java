/*
 * Copyright (c) 2014 The University of Manchester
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
package uk.ac.manchester.spinnaker.nmpi.rest.utils;

import static jakarta.ws.rs.core.Response.Status.Family.CLIENT_ERROR;
import static jakarta.ws.rs.core.Response.Status.Family.SERVER_ERROR;
import static org.slf4j.LoggerFactory.getLogger;

import java.io.IOException;

import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientResponseContext;
import jakarta.ws.rs.client.ClientResponseFilter;
import jakarta.ws.rs.ext.Provider;

import org.slf4j.Logger;

/**
 * Better logging of errors.
 */
// Only public because of the annotation
@Provider
public class ErrorCaptureResponseFilter implements ClientResponseFilter {

	/** Logging. */
	private static final Logger logger =
			getLogger(ErrorCaptureResponseFilter.class);

	/** True if the log should be written. */
	private volatile boolean writeToLog = true;

	/** Level 1 indent. */
	private static final String INDENT = "    "; // 4 spaces

	/** Level 2 intent. */
	private static final String IND2 = INDENT + INDENT;

	@Override
	public void filter(final ClientRequestContext requestContext,
			final ClientResponseContext responseContext) throws IOException {
		if (!writeToLog) {
			return;
		}
		final var family = responseContext.getStatusInfo().getFamily();
		if ((family == CLIENT_ERROR) || (family == SERVER_ERROR)) {
			logger.trace("Error when sending request:");
			logger.trace(INDENT + "Headers:");
			final var headers = requestContext.getStringHeaders();
			for (final var headerName : headers.keySet()) {
				for (final var headerValue : headers.get(headerName)) {
					logger.trace(IND2 + "{}: {}", headerName, headerValue);
				}
			}

			logger.trace(INDENT + "Entity:");
			logger.trace(IND2 + "{}", requestContext.getEntity());
		}
	}
}
