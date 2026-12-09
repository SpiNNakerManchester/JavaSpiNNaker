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

import static java.lang.String.format;

/**
 * Exception that indicates a bad sequence number in a download.
 */
final class InsaneSequenceNumberException extends IllegalStateException {
    private static final long serialVersionUID = 2L;

    private static final String MID = "totally bad sequence";

    private static final String END = "non-empty terminal-only packet";

    InsaneSequenceNumberException(int maxNum, int seqNum) {
        super(format("got insane sequence number %d: expected maximum %d (%s)",
                seqNum, maxNum, (maxNum == seqNum ? END : MID)));
    }
}
