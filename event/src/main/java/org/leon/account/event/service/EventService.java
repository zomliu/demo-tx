package org.leon.account.event.service;

import org.leon.account.event.model.EventVoteRecord;
import org.leon.account.event.vo.MakeChoiceResponse;
import org.leon.account.event.vo.CreateEventRequest;

import java.util.List;
import java.util.Map;

public interface EventService {

    String EVENT_CHOICE_QUEUE_KEY = "event:choice:queue";

    void saveEvent(CreateEventRequest event);

    MakeChoiceResponse makeChoice(Long eventId, Long optionId, Long userId);

    Map<String, String> statChoice(Long eventId);

    void saveChoicesInBatch(List<EventVoteRecord> list);
}
