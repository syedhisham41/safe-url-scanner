package com.syedhisham41.safe_url_scanner.Config;

import org.slf4j.MDC;
import org.springframework.context.annotation.Configuration;

import io.micrometer.context.ContextRegistry;
import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Hooks;
import reactor.core.publisher.Mono;

@Configuration
public class LogConfig {

    public static final String JOB_ID = "jobId";
    public static final String REQUEST_ID = "requestId";
    public static final String FLOW_TYPE = "flowType"; // HTTP / MQ
    public static final String STAGE = "stage"; // service/controller,etc

    @PostConstruct
    public void reactiveLogSetup() {
        Hooks.enableAutomaticContextPropagation();

        registerMdc(JOB_ID);
        registerMdc(REQUEST_ID);
        registerMdc(FLOW_TYPE);
        registerMdc(STAGE);
        // registerMdc("TraceId");
        // registerMdc("SpanId");

    }

    private void registerMdc(String key) {
        ContextRegistry.getInstance().registerThreadLocalAccessor(
                key,
                () -> MDC.get(key),
                value -> MDC.put(key, value),
                () -> MDC.remove(key));
    }

    public static <T> Mono<T> withMdc(Mono<T> mono) {
        return mono
                .doOnEach(signal -> {

                    if (signal == null || signal.getContextView() == null) {
                        return;
                    }

                    if (signal.hasValue() || signal.isOnError()) {
                        signal.getContextView().forEach((k, v) -> MDC.put(String.valueOf(k), String.valueOf(v)));
                    }
                })
                .doFinally(sig -> MDC.clear());
    }

}
