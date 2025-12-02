package org.leon.account.event.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VoteRequest {
    private Long eventId;
    private Long optionId;
    private Long userId;
}
