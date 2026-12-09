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

import static uk.ac.manchester.spinnaker.nmpiexec.utils.Log.log;

/**
 * A simple log implementation.
 */
class SimpleJobManagerLogWriter extends JobManagerLogWriter {
    @Override
    public void append(final String logMsg) {
        log("Process Output: " + logMsg);
        synchronized (this) {
            appendCache(logMsg);
        }
    }
}
