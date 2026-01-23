package com.ziminpro.twitter.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.ziminpro.twitter.dao.SubscriptionRepository;
import com.ziminpro.twitter.dtos.Constants;
import com.ziminpro.twitter.dtos.HttpResponseExtractor;
import com.ziminpro.twitter.dtos.Roles;
import com.ziminpro.twitter.dtos.Subscription;
import com.ziminpro.twitter.dtos.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

@Service
public class SubscriptionsService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UMSConnector umsConnector;

    @Value("${ums.paths.user}")
    private String uriUser;

    Map<String, Object> response = new HashMap<>();

    public Mono<ResponseEntity<Map<String, Object>>> getSubscriptionsForSubscriberById(
            UUID subscriberId,
            String jwtToken) {
        return umsConnector.retrieveUmsData(uriUser + "/" + subscriberId.toString(), jwtToken).flatMap(res -> {
            Subscription subscriptions = new Subscription();
            User user = HttpResponseExtractor.extractDataFromHttpClientResponse(res, User.class);

            if (user.hasRole(Roles.SUBSCRIBER)) {
                subscriptions = subscriptionRepository.getSubscription(user.getId());
            }
            if (subscriptions.getSubscriber() == null) {
                response.put(Constants.CODE, "404");
                response.put(Constants.MESSAGE,
                        "Subscriptions for user with ID " + user.getId().toString() + " is not found");
                response.put(Constants.DATA, subscriptions);
            } else {
                response.put(Constants.CODE, "201");
                response.put(Constants.MESSAGE, "Subscriptions have been retrieved");
                response.put(Constants.DATA, subscriptions);
            }
            return Mono.just(ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, Constants.APPLICATION_JSON)
                    .header(Constants.ACCEPT, Constants.APPLICATION_JSON).body(response));
        });
    }

    public Mono<ResponseEntity<Map<String, Object>>> createSubscription(
            List<UUID> producers,
            String jwtToken) {
        return umsConnector.retrieveUmsData(uriUser + "/me", jwtToken).flatMap(res -> {
            boolean subscriptionId = false;
            User user = HttpResponseExtractor.extractDataFromHttpClientResponse(res, User.class);

            if (user.hasRole(Roles.SUBSCRIBER)) {
                Subscription subscription = new Subscription();
                subscription.setSubscriber(user.getId());
                subscription.setProducers(producers);
                subscriptionId = subscriptionRepository.createSubscription(subscription);
            }
            if (!subscriptionId) {
                response.put(Constants.CODE, "500");
                response.put(Constants.MESSAGE, "Subscriptions has not been created");
                response.put(Constants.DATA, false);
            } else {
                response.put(Constants.CODE, "200");
                response.put(Constants.MESSAGE, "Subscription has been created");
                response.put(Constants.DATA, true);
            }
            return Mono.just(ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, Constants.APPLICATION_JSON)
                    .header(Constants.ACCEPT, Constants.APPLICATION_JSON).body(response));
        });
    }

    public Mono<ResponseEntity<Map<String, Object>>> updateSubscriptionForSubscriberById(
            List<UUID> producers,
            String jwtToken) {
        return umsConnector.retrieveUmsData(uriUser + "/me", jwtToken).flatMap(res -> {
            boolean subscriptionId = false;
            User user = HttpResponseExtractor.extractDataFromHttpClientResponse(res, User.class);

            if (user.hasRole(Roles.SUBSCRIBER)) {
                Subscription subscription = new Subscription();
                subscription.setSubscriber(user.getId());
                subscription.setProducers(producers);
                subscriptionId = subscriptionRepository.updateSubscription(subscription);
            }
            if (!subscriptionId) {
                response.put(Constants.CODE, "500");
                response.put(Constants.MESSAGE, "Subscription has not been updated");
                response.put(Constants.DATA, false);
            } else {
                response.put(Constants.CODE, "201");
                response.put(Constants.MESSAGE, "Subscription has been updated");
                response.put(Constants.DATA, true);
            }
            return Mono.just(ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, Constants.APPLICATION_JSON)
                    .header(Constants.ACCEPT, Constants.APPLICATION_JSON).body(response));
        });
    }

    public Mono<ResponseEntity<Map<String, Object>>> deleteSubscriptionForSubscriberById(
            String jwtToken) {
        return umsConnector.retrieveUmsData(uriUser + "/me", jwtToken).flatMap(res -> {
            boolean subscriptionId = false;
            User user = HttpResponseExtractor.extractDataFromHttpClientResponse(res, User.class);

            if (user.hasRole(Roles.SUBSCRIBER)) {
                subscriptionId = subscriptionRepository.deleteSubscription(user.getId());
            }
            if (!subscriptionId) {
                response.put(Constants.CODE, "500");
                response.put(Constants.MESSAGE, "Subscription has not been deleted");
                response.put(Constants.DATA, false);
            } else {
                response.put(Constants.CODE, "201");
                response.put(Constants.MESSAGE, "Subscription has been deleted");
                response.put(Constants.DATA, true);
            }
            return Mono.just(ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, Constants.APPLICATION_JSON)
                    .header(Constants.ACCEPT, Constants.APPLICATION_JSON).body(response));
        });
    }
}
