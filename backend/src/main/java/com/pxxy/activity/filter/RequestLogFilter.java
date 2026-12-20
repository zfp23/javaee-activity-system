package com.pxxy.activity.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * 请求日志与 XSS 过滤 Filter
 * <p>
 * 1. 对请求参数做 HTML 转义，防范 XSS 攻击（XssHttpServletRequestWrapper）；
 * 2. 记录每次请求的方法、路径、状态码与耗时，异常时记录 error 日志。
 *
 * @author pxxy
 */
@Slf4j
public class RequestLogFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();
        long start = System.currentTimeMillis();
        try {
            // 包装请求对象：对参数进行 HTML 转义后再交给后续拦截器与 Controller
            chain.doFilter(new XssHttpServletRequestWrapper(httpRequest), response);
        } catch (IOException | ServletException | RuntimeException e) {
            log.error("请求处理异常：{} {} - {}", method, uri, e.getMessage(), e);
            throw e;
        } finally {
            long cost = System.currentTimeMillis() - start;
            if (uri.startsWith("/upload/")) {
                // 静态资源访问量较大，使用 debug 级别
                log.debug("静态资源请求：{} {} -> {} ({} ms)", method, uri, httpResponse.getStatus(), cost);
            } else {
                log.info("请求日志：{} {} -> {} ({} ms)", method, uri, httpResponse.getStatus(), cost);
                log.debug("请求参数：{}", httpRequest.getQueryString());
            }
        }
    }
}
