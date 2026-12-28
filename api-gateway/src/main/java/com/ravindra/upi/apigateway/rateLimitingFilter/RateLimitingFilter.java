package com.ravindra.upi.apigateway.rateLimitingFilter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import org.springframework.core.io.buffer.DataBuffer;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class RateLimitingFilter implements GlobalFilter {
    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

             String clientIp =  exchange.getRequest()
                      .getRemoteAddress()
                      .getAddress()
                      .getHostAddress();
          Bucket clientBucket =    bucket.computeIfAbsent(
                      clientIp,
                     key-> createNewBucket()
             );
             if(clientBucket.tryConsume(1))
             {
                 return chain.filter(exchange);
             }else {
                 exchange.getResponse()
                         .setStatusCode(HttpStatus.TOO_MANY_REQUESTS);

                  exchange.getResponse()
                          .getHeaders()
                          .setContentType(MediaType.APPLICATION_JSON);

                    String errorResponse = """
                             {
                             "status": 429,
                               "error": "To many request",
                               "message": "api rate limit excceded please try again"
                               }
                            
                            """;
                byte [] bytes =     errorResponse.getBytes(StandardCharsets.UTF_8);

                DataBuffer  buffer =  exchange.getResponse()
                           .bufferFactory()
                           .wrap(bytes);

                   return  exchange.getResponse().writeWith(Mono.just(buffer));
             }
    }

    private final ConcurrentMap<String, Bucket> bucket = new ConcurrentHashMap<>();

    private Bucket createNewBucket()
    {
       Bandwidth limit =  Bandwidth.builder()
               .capacity(10)
               .refillGreedy(10, Duration.ofMinutes(1))
               .build();


          return Bucket.builder()
                  .addLimit(limit)
                  .build();
    }




}
