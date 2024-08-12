package com.marksandspencer.dataextract.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;



@Component
public class LoggerInterceptor implements HandlerInterceptor {

    private static Logger LOGGER = LoggerFactory.getLogger(LoggerInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        final String applicationName = request.getHeader("Application-Name");
        if (StringUtils.isBlank(applicationName)) {
            LOGGER.info("Application-Name header is missing in request headers {} for the URI {}",
                    request.getHeaderNames(), request.getRequestURI());
            //TODO: to be enabled once application name request header is made mandatory. Details ref. MFS-1717.
            //throw new RequestHeaderMissingException("Application Name is missing in Request Header")
        } else {
            LOGGER.info("Application-Name is {} from request header for the URI {}",
                    applicationName, request.getRequestURI());
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
       // Empty Body
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // Empty Body
    }
}
