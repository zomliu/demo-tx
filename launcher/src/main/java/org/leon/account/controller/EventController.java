package org.leon.account.controller;

import lombok.extern.slf4j.Slf4j;
import org.leon.account.event.service.EventService;
import org.leon.account.event.vo.MakeChoiceResponse;
import org.leon.account.event.vo.CreateEventRequest;
import org.leon.account.event.vo.VoteRequest;
import org.leon.account.transaction.vo.ResponseVo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/event")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping("/create")
    public ResponseEntity<ResponseVo> createEvent(@RequestBody CreateEventRequest createEventRequest) {
        if (createEventRequest == null || !createEventRequest.validate()) {
            log.info("invalid request params");
            return ResponseEntity.badRequest().build();
        }
        eventService.saveEvent(createEventRequest);
        return ResponseEntity.ok(new ResponseVo(0, "success", null));
    }

    @GetMapping("/{eventId}/stat")
    public ResponseEntity<ResponseVo> stat(@PathVariable String eventId) {
        Map<String, String> retMap = eventService.statChoice(Long.valueOf(eventId));
        return ResponseEntity.ok(new ResponseVo(0, "success", retMap));
    }

    @PostMapping("/vote")
    public ResponseEntity<ResponseVo> vote(@RequestBody VoteRequest voteRequest) {
        MakeChoiceResponse resp = eventService.makeChoice(voteRequest.getEventId(), voteRequest.getOptionId(), voteRequest.getUserId());
        return ResponseEntity.ok(new ResponseVo(0, "success", resp));
    }
}
