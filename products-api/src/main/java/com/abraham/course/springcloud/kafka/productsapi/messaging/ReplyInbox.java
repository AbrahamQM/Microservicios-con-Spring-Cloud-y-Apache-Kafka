package com.abraham.course.springcloud.kafka.productsapi.messaging;

import com.abraham.course.springcloud.kafka.productsapi.models.Reply;
import io.micrometer.common.util.StringUtils;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ReplyInbox {
    //task store map for pending replies,
    //where the key is the correlationId and the value is a CompletableFuture that will be completed when the reply is received
    private final ConcurrentHashMap<String, CompletableFuture<Reply<?>>> pendingReplies = new ConcurrentHashMap<>();

    public CompletableFuture<Reply<?>> registerPendingReply(String correlationId) {
        CompletableFuture<Reply<?>> future = new CompletableFuture<>();
        pendingReplies.put(correlationId, future);
        return future;
    }

    public void completePendingReply(String correlationId, Reply<?> reply) {
        if(StringUtils.isEmpty(correlationId )){
            throw new NullPointerException("CorrelationId is null or empty");
        }

        CompletableFuture<Reply<?>> future = pendingReplies.remove(correlationId);
        if (future != null) {
            future.complete(reply);
        }
    }
}
