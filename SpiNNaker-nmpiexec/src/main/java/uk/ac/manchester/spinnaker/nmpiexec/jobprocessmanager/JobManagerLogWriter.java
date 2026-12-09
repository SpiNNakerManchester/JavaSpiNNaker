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

import uk.ac.manchester.spinnaker.nmpiexec.jobprocess.LogWriter;

/**
 * How to write to the log.
 */
abstract class JobManagerLogWriter implements LogWriter {
    /** The cached message. */
    private final StringBuilder cached = new StringBuilder();

    /**
     * Does the log have anything in it.
     *
     * @return Whether the log cache is non-empty.
     */
    protected synchronized boolean isPopulated() {
        return cached.length() > 0;
    }

    /**
     * Adds a message to the cache.
     *
     * @param message
     *            The message to add
     */
    protected synchronized void appendCache(final String message) {
        cached.append(message);
    }

    /**
     * Get the current contents of the log cache.
     *
     * @return Copy of the log contents.
     */
    public synchronized String getLog() {
        return cached.toString();
    }

    /**
     * Get the current log contents and reset the internal buffer.
     *
     * @return The contents of the log prior to this call.
     */
    public final synchronized String takeCache() {
        try {
            return cached.toString();
        } finally {
            cached.setLength(0);
        }
    }

    /**
     * Get the number of characters in the current log.
     *
     * @return The number of characters in the log.
     */
    public final int cacheSize() {
        return cached.length();
    }

    /**
     * Stop any background activity associated with the log.
     */
    void stop() {
    }
}
