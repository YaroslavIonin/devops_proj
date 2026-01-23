package com.ziminpro.twitter.controllers;

import java.util.Map;
import java.util.UUID;

import com.ziminpro.twitter.dtos.Constants;
import com.ziminpro.twitter.dtos.MessageRequestBody;
import com.ziminpro.twitter.services.MessagesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Mono;

@RestController
public class MessageController {

    @Autowired
    private MessagesService messages;

    @RequestMapping(method = RequestMethod.GET, path = Constants.URI_MESSAGE + "/{message-id}")
    public Mono<ResponseEntity<Map<String, Object>>> getMessagebyId(
            @PathVariable(value = "message-id", required = true) String messageId) {
        return messages.getMessagebyId(UUID.fromString(messageId));
    }

    @RequestMapping(method = RequestMethod.GET, path = Constants.URI_PRODUCER + "/{producer-id}")
    public Mono<ResponseEntity<Map<String, Object>>> getMessagesForProducerById(
            @PathVariable(value = "producer-id", required = true) String producerId) {
        return messages.getMessagesForProducerById(UUID.fromString(producerId));
    }

    @RequestMapping(method = RequestMethod.GET, path = Constants.URI_SUBSCRIBER)
    public Mono<ResponseEntity<Map<String, Object>>> getMessagesForSubscriberById(
            @RequestHeader("Authorization") String authHeader) {
        String jwtToken = authHeader.replace("Bearer ", "");
        return messages.getMessagesForSubscriberById(jwtToken);
    }

    @RequestMapping(method = RequestMethod.POST, path = Constants.URI_MESSAGE, consumes = Constants.APPLICATION_JSON)
    public Mono<ResponseEntity<Map<String, Object>>> createMessage(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody MessageRequestBody messageContent) {
        String jwtToken = authHeader.replace("Bearer ", "");
        return messages.createMessage(messageContent, jwtToken);
    }

    @RequestMapping(method = RequestMethod.DELETE, path = Constants.URI_MESSAGE + "/{message-id}")
    public Mono<ResponseEntity<Map<String, Object>>> deleteMessageById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable(value = "message-id", required = true) String messageId) {
        String jwtToken = authHeader.replace("Bearer ", "");
        return messages.deleteMessageById(UUID.fromString(messageId), jwtToken);
    }
}