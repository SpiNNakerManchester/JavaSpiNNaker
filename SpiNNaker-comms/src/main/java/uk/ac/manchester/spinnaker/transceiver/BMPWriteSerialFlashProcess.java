/*
 * Copyright (c) 2018 The University of Manchester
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

import static java.lang.Math.min;
import static java.nio.ByteBuffer.allocate;
import static uk.ac.manchester.spinnaker.messages.Constants.UDP_MESSAGE_MAX_SIZE;
import static uk.ac.manchester.spinnaker.utils.ByteBufferUtils.read;
import static uk.ac.manchester.spinnaker.utils.ByteBufferUtils.slice;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Iterator;

import uk.ac.manchester.spinnaker.connections.BMPConnection;
import uk.ac.manchester.spinnaker.connections.ConnectionSelector;
import uk.ac.manchester.spinnaker.machine.MemoryLocation;
import uk.ac.manchester.spinnaker.machine.board.BMPBoard;
import uk.ac.manchester.spinnaker.messages.Constants;
import uk.ac.manchester.spinnaker.messages.bmp.WriteSerialFlash;
import uk.ac.manchester.spinnaker.utils.UsedInJavadocOnly;
import uk.ac.manchester.spinnaker.utils.ValueHolder;

/**
 * Write to memory on a BMP.
 */
class BMPWriteSerialFlashProcess extends BMPCommandProcess {

    /**
     * Construct a process to write to memory on a BMP.
     *
     * @param connectionSelector
     *            How to select how to communicate.
     * @param retryTracker
     *            Object used to track how many retries were used in an
     *            operation. May be {@code null} if no suck tracking is
     *            required.
     */
    BMPWriteSerialFlashProcess(
            ConnectionSelector<BMPConnection> connectionSelector,
            RetryTracker retryTracker) {
        super(connectionSelector, retryTracker);
    }

    /**
     * Writes memory onto a BMP from a buffer.
     *
     * @param board
     *            Which board's BMP to write to.
     * @param baseAddress
     *            Where to start copying to.
     * @param data
     *            The buffer of data to be copied. The copied region extends
     *            from the <i>position</i> (inclusive) to the <i>limit</i>
     *            (exclusive). This method is not obligated to preserve either
     *            the position or the limit, though the current implementation
     *            does so. The contents of the buffer will not be modified.
     * @throws IOException
     *             If anything goes wrong with networking.
     * @throws InterruptedException
     *             If the communications were interrupted.
     * @throws ProcessException
     *             If SpiNNaker rejects a message.
     */
    void write(BMPBoard board, MemoryLocation baseAddress, ByteBuffer data)
            throws IOException, ProcessException, InterruptedException {
        execute(new BMPWriteSFIterable(board, baseAddress, data.remaining()) {
            private int offset = data.position();

            @Override
            ByteBuffer prepareSendBuffer(int chunkSize) {
                var buffer = slice(data, offset, chunkSize);
                offset += chunkSize;
                return buffer;
            }
        });
    }

    /**
     * Writes memory onto a BMP from an input stream.
     *
     * @param board
     *            Which board's BMP to write to.
     * @param baseAddress
     *            Where to start copying to.
     * @param data
     *            Where to get data from
     * @param bytesToWrite
     *            How many bytes should be copied from the stream?
     * @throws IOException
     *             If anything goes wrong with networking or the input stream.
     * @throws InterruptedException
     *             If the communications were interrupted.
     * @throws ProcessException
     *             If SpiNNaker rejects a message.
     */
    void write(BMPBoard board, MemoryLocation baseAddress, InputStream data,
            int bytesToWrite)
            throws IOException, ProcessException, InterruptedException {
        var exn = new ValueHolder<IOException>();
        var workingBuffer = allocate(UDP_MESSAGE_MAX_SIZE);
        execute(new BMPWriteSFIterable(board, baseAddress, bytesToWrite) {
            @Override
            ByteBuffer prepareSendBuffer(int chunkSize) {
                try {
                    return read(data, workingBuffer, chunkSize);
                } catch (IOException e) {
                    exn.setValue(e); // Smuggle the exception out!
                    return null;
                }
            }
        });
        if (exn.getValue() != null) {
            throw exn.getValue();
        }
    }
}

