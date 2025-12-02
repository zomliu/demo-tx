package org.leon.account.event.vo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class EventChoice {
    private Long eventId;
    private Long optionId;
    private Long userId;

    public EventChoice(Long eventId, Long optionId, Long userId) {
        this.eventId = eventId;
        this.optionId = optionId;
        this.userId = userId;
    }
}
