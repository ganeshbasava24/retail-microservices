package com.retail.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class LoggingFilter extends AbstractGatewayFilterFactory<LoggingFilter.Config> {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(LoggingFilter.class);

    public LoggingFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerWebExchange modifiedExchange = exchange.mutate()
                    .request(exchange.getRequest().mutate()
                            .header("X-Request-ID", System.currentTimeMillis() + "")
                            .build())
                    .build();

            logger.info("Request: {} {}", 
                    modifiedExchange.getRequest().getMethod(), 
                    modifiedExchange.getRequest().getURI());

            return chain.filter(modifiedExchange).then(Mono.fromRunnable(() -> {
                logger.info("Response Status: {}", modifiedExchange.getResponse().getStatusCode());
            }));
        };
    }

    public static class Config {
        private String message;

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}