package uk.ac.manchester.spinnaker.nmpi.rest;

import uk.ac.manchester.spinnaker.nmpi.model.QueueEmpty;
import uk.ac.manchester.spinnaker.nmpi.model.QueueJob;
import uk.ac.manchester.spinnaker.nmpi.model.QueueNextResponse;
import uk.ac.manchester.spinnaker.nmpi.rest.utils.PropertyBasedDeserialiser;

/**
 * How to understand messages coming from the queue.
 */
@SuppressWarnings("serial")
class NMPIQueueResponseDeserialiser
        extends PropertyBasedDeserialiser<QueueNextResponse> {
    /**
     * Make a deserialiser.
     */
    NMPIQueueResponseDeserialiser() {
        super(QueueNextResponse.class);
        register("id", QueueJob.class);
        register("warning", QueueEmpty.class);
    }
}
