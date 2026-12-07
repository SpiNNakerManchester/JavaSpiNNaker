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

import static uk.ac.manchester.spinnaker.messages.Constants.WORD_SIZE;

/**
 * Constants for BMP Transceivers.
 */
public final class BMPConstants {

    private BMPConstants() {
    }

    /** Location in serial flash of blacklist. */
    public static final MemoryLocation SF_BL_ADDR = new MemoryLocation(0x100);

    /** Size of blacklist, in bytes. */
    public static final int SF_BL_LEN = 256;

    /** Offset of blacklist in boot sector of flash. */
    public static final int BMP_BOOT_BLACKLIST_OFFSET = 0xe00;

    /** Location of boot sector of flash. */
    public static final MemoryLocation BMP_BOOT_SECTOR_ADDR =
            new MemoryLocation(0x1000);

    /** Size of boot sector of flash. */
    public static final int BMP_BOOT_SECTOR_SIZE = 0x1000;

    /** Offset of CRC in boot sector of flash. */
    public static final int BMP_BOOT_CRC_OFFSET =
            BMP_BOOT_SECTOR_SIZE - WORD_SIZE;

    /** Byte used to blank out the space used for blacklists. */
    public static final byte BLACKLIST_BLANK = (byte) 255;

}
