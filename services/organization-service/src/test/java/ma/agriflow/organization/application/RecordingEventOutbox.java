package ma.agriflow.organization.application;

import java.util.ArrayList;
import java.util.List;
import ma.agriflow.organization.application.event.EventOutbox;
import ma.agriflow.organization.application.event.OutboxMessage;

/** Outbox en memoire, reservee aux tests : enregistre les evenements ajoutes. */
class RecordingEventOutbox implements EventOutbox {

    private final List<OutboxMessage> messages = new ArrayList<>();

    @Override
    public void append(OutboxMessage message) {
        messages.add(message);
    }

    List<OutboxMessage> messages() {
        return List.copyOf(messages);
    }
}
