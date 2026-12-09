package uk.ac.manchester.spinnaker.nmpi.rest;

import uk.ac.manchester.spinnaker.nmpi.model.QueueEmpty;
import uk.ac.manchester.spinnaker.nmpi.model.QueueJobCompat;
import uk.ac.manchester.spinnaker.nmpi.model.QueueNextResponse;
import uk.ac.manchester.spinnaker.nmpi.rest.utils.PropertyBasedDeserialiser;

/**
 * How to understand messages coming from the queue.
 */
@SuppressWarnings("serial")
class NMPIQueueResponseDeserialiserCompat
        extends PropertyBasedDeserialiser<QueueNextResponse> {
    /**
     * Make a deserialiser.
     */
    NMPIQueueResponseDeserialiserCompat() {
        super(QueueNextResponse.class);
        register("id", QueueJobCompat.class);
        register("warning", QueueEmpty.class);
    }
}
