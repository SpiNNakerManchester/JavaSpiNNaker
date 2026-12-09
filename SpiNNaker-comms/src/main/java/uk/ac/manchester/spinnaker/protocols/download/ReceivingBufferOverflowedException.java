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
package uk.ac.manchester.spinnaker.protocols.download;

import java.nio.BufferOverflowException;

import static java.lang.String.format;

/**
 * Exception that indicates a download tried to write off the end of the
 * receiving buffer or otherwise misbehave. Don't use the standard exceptions
 * for this; they don't have any useful info at all.
 *
 * @see BufferOverflowException
 */
final class ReceivingBufferOverflowedException extends RuntimeException {
    private static final long serialVersionUID = 3L;

    ReceivingBufferOverflowedException(int len, int start, int limit) {
        super(format(
                "failed to store %d bytes at position %d of %d "
                        + "(overflow = %d bytes)",
                len, start, limit, start + len - limit));
    }
}

