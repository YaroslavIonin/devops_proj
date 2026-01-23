package com.ziminpro.twitter.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.ziminpro.twitter.dtos.Constants;
import com.ziminpro.twitter.dtos.Subscription;
import com.ziminpro.twitter.services.SubscriptionsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Mono;

@RestController
public class SubscriptionController {

    @Autowired
    private SubscriptionsService subscriptionsService;

    Map<String, Object> response = new HashMap<>();

    @RequestMapping(method = RequestMethod.GET, path = Constants.URI_SUBSCRIPTION + "/{subscriber-id}")
    public Mono<ResponseEntity<Map<String, Object>>> getSubscriptionBySubscriberId(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable(value = "subscriber-id", required = true) UUID subscriberId) {
        String jwtToken = authHeader.replace("Bearer ", "");
        return subscriptionsService.getSubscriptionsForSubscriberById(subscriberId, jwtToken);
    }

    @RequestMapping(method = RequestMethod.PUT, path = Constants.URI_SUBSCRIPTIONS, consumes = Constants.APPLICATION_JSON)
    public Mono<ResponseEntity<Map<String, Object>>> updateSubscription(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody List<UUID> producers) {
        String jwtToken = authHeader.replace("Bearer ", "");
        return subscriptionsService.updateSubscriptionForSubscriberById(producers, jwtToken);
    }

    @RequestMapping(method = RequestMethod.POST, path = Constants.URI_SUBSCRIPTIONS, consumes = Constants.APPLICATION_JSON)
    public Mono<ResponseEntity<Map<String, Object>>> createSubscription(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody List<UUID> producers) {
        String jwtToken = authHeader.replace("Bearer ", "");
        return subscriptionsService.createSubscription(producers, jwtToken);
    }

    @RequestMapping(method = RequestMethod.DELETE, path = Constants.URI_SUBSCRIPTION)
    public Mono<ResponseEntity<Map<String, Object>>> deleteSubscription(
            @RequestHeader("Authorization") String authHeader) {
        String jwtToken = authHeader.replace("Bearer ", "");
        return subscriptionsService.deleteSubscriptionForSubscriberById(jwtToken);
    }
}
