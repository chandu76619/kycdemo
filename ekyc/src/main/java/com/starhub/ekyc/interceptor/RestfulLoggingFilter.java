package com.starhub.ekyc.interceptor;

import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.utils.HeaderMapRequestWrapper;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Enumeration;

/**
 * Attempt 3 - Logging Filter. Best one by far, but without some hacking, APICode will no longer be available
 */

@Component
@WebFilter(filterName = "RestfulLoggingFilter", urlPatterns = "/*")
public class RestfulLoggingFilter extends OncePerRequestFilter {
	
	private static final Logger logger = LoggerFactory.getLogger(RestfulLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // first contact with request

        // if it's an asynchronous request, ignore it.
        if (!isAsyncDispatch(request)) {
            doFilterWrapped(request, response, filterChain);
        }
    }

    /**
     * Perform operations on request/response here
     *
     * @param request
     * @param response
     * @param filterChain
     * @throws ServletException
     * @throws IOException
     */
    protected void doFilterWrapped(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        long startTime = System.currentTimeMillis();
        HeaderMapRequestWrapper requestWrapper = new HeaderMapRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper((HttpServletResponse) response);

        try {
            // set the start time as header.
            HttpSession session = request.getSession();
         //   session.setAttribute(ApplicationConstants.CAMEL_HEADER_API_ISCRON, "false");
            session.setAttribute(ApplicationConstants.CAMEL_HEADER_STARTTIME, startTime);

            // any preprocessing here? none as of now
            MDC.put("ACTION", ApplicationConstants.LOG_ACTION_COMMON_API_REQUEST);

            // null removal
            String uri = StringUtils.isEmpty(request.getRequestURI()) ? "" : request.getRequestURI();

            // if ABSOLUTELY required, we can add the URI at the very beginning of the request
            if (uri.contains("swagger") || uri.contains("api-doc")) {
            } else {
//            log.info("Logging for API URI: [{}]", requestWrapper.getRequestURI());
            }

            filterChain.doFilter(requestWrapper, responseWrapper);

        } finally {
            byte[] responseArray = responseWrapper.getContentAsByteArray();
            String responseStr = new String(responseArray, responseWrapper.getCharacterEncoding());

            // do out logging here

            HttpSession session = request.getSession();
          //  Object isCronAtt = session.getAttribute(ApplicationConstants.CAMEL_HEADER_API_ISCRON);
         //   Boolean isCron = Boolean.valueOf(null != isCronAtt ? isCronAtt.toString() : "false");
           // session.removeAttribute(ApplicationConstants.CAMEL_HEADER_API_ISCRON);

           // Object isResponseLoggedAtt = session.getAttribute(ApplicationConstants.SESSION_DISABLE_RESPONSE_LOGGING);
           // Boolean isResponseNotLogged = Boolean.valueOf(null != isResponseLoggedAtt ? isResponseLoggedAtt.toString() : "false");
          //  session.removeAttribute(ApplicationConstants.SESSION_DISABLE_RESPONSE_LOGGING);

            // calculate responseTime
            Long totalTime = System.currentTimeMillis() - startTime;
            MDC.put("ACTION", ApplicationConstants.LOG_ACTION_COMMON_API_RESPONSE);
            MDC.put("RESPONSE_TIME", totalTime + "");

            String uri = StringUtils.isEmpty(request.getRequestURI()) ? "" : request.getRequestURI();

            // if the URI contains swagger
            if (uri.contains("swagger") || uri.contains("api-doc")) {
            } else {
            	logger.info("Response Body: [{}]", responseStr);
                }

            }
            MDC.clear();

            responseWrapper.copyBodyToResponse();
        
    }

    private void infoMethod(HttpServletRequest request) {

        Enumeration<String> names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            System.out.println("" + names.nextElement());
        }

        System.out.println("#################");
        Cookie[] cookies = request.getCookies();
        for (Cookie c :
                cookies) {
            System.out.println(c.getName() + ": " + c.getValue());
        }
    }
}