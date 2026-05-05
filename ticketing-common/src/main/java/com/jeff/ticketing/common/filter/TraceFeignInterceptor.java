package com.jeff.ticketing.common.filter;

import feign.RequestInterceptor;
import feign.RequestTemplate;

public class TraceFeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        String traceId = TraceContext.getTraceId();
        if (traceId != null) {
            template.header(TraceContext.TRACE_ID_HEADER, traceId);
        }
    }
}
