package org.arlanto.client;

import org.arlanto.model.GdeltRequest;
import org.arlanto.model.GdeltResponse;


public interface GdeltClient {
    GdeltResponse fetchEvents(GdeltRequest request);

}
