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
package uk.ac.manchester.spinnaker.transceiver;

import uk.ac.manchester.spinnaker.machine.MemoryLocation;
import uk.ac.manchester.spinnaker.machine.board.BMPBoard;
import uk.ac.manchester.spinnaker.messages.Constants;
import uk.ac.manchester.spinnaker.messages.bmp.WriteSerialFlash;
import uk.ac.manchester.spinnaker.utils.UsedInJavadocOnly;

import java.nio.ByteBuffer;
import java.util.Iterator;

import static java.lang.Math.min;
import static uk.ac.manchester.spinnaker.messages.Constants.UDP_MESSAGE_MAX_SIZE;

/**
 * Helper for writing a stream of chunks. Allows us to construct the chunks one
 * at a time on demand. The complexity is because chunk construction is
 * permitted to fail!
 * <p>
 * This can only produce an iterator <em>once</em>.
 */
abstract class BMPWriteSFIterable implements Iterable<WriteSerialFlash> {
    private final BMPBoard board;

    private int sizeRemaining;

    private MemoryLocation address;

    private ByteBuffer sendBuffer;

    /**
     * Constructs an iterator for writing a stream of chunks.
     *
     * @param board
     *            Where the write messages are going.
     * @param address
     *            Where the writes start at.
     * @param size
     *            What size of memory will be written.
     */
    BMPWriteSFIterable(BMPBoard board, MemoryLocation address, int size) {
        this.board = board;
        this.address = address;
        this.sizeRemaining = size;
    }

    /**
     * Get the next chunk.
     *
     * @param plannedSize
     *            What size the chunk should be. Up to
     *            {@link Constants#UDP_MESSAGE_MAX_SIZE}.
     * @return The chunk, or {@code null} if no chunk available.
     */
    @UsedInJavadocOnly(Constants.class)
    abstract ByteBuffer prepareSendBuffer(int plannedSize);

    @Override
    public Iterator<WriteSerialFlash> iterator() {
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                if (sizeRemaining < 1) {
                    return false;
                }
                sendBuffer = prepareSendBuffer(
                        min(sizeRemaining, UDP_MESSAGE_MAX_SIZE));
                return sendBuffer != null;
            }

            @Override
            public WriteSerialFlash next() {
                int chunkSize = sendBuffer.remaining();
                try {
                    return new WriteSerialFlash(board, address, sendBuffer);
                } finally {
                    address = address.add(chunkSize);
                    sizeRemaining -= chunkSize;
                }
            }
        };
    }
}
