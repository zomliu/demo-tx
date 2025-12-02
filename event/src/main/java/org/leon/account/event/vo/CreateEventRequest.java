package org.leon.account.event.vo;

import lombok.Getter;
import lombok.Setter;
import org.leon.account.event.model.Event;
import org.leon.account.event.model.EventOption;

import java.util.List;

@Getter
@Setter
public class CreateEventRequest {

    private Event event;
    private List<EventOption> options;

    public boolean validate() {
        return event != null && options != null && !options.isEmpty();
    }
}
