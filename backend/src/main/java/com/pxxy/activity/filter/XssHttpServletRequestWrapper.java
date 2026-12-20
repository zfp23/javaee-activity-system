package com.pxxy.activity.filter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.web.util.HtmlUtils;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * XSS 防护请求包装器
 * <p>
 * 对请求中的 query/form 参数统一进行 HTML 转义，防止脚本注入内容进入业务逻辑。
 *
 * @author pxxy
 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        return escape(super.getParameter(name));
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) {
            return null;
        }
        String[] escaped = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            escaped[i] = escape(values[i]);
        }
        return escaped;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> source = super.getParameterMap();
        Map<String, String[]> result = new LinkedHashMap<>();
        for (Map.Entry<String, String[]> entry : source.entrySet()) {
            String[] values = entry.getValue();
            String[] escaped = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                escaped[i] = escape(values[i]);
            }
            result.put(entry.getKey(), escaped);
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * 自定义 HTML 转义方法：使用 HtmlUtils.htmlEscape 对特殊字符进行转义
     */
    private String escape(String value) {
        return value == null ? null : HtmlUtils.htmlEscape(value);
    }
}
