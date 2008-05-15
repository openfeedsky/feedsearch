package com.feedsky.search.util;


import java.io.IOException;
import javax.servlet.*;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class EncodingFilter
    implements Filter {

  protected String encoding;
  protected FilterConfig filterConfig;
  private static  Log logger = LogFactory.getLog(EncodingFilter.class);

  public EncodingFilter() {
    encoding = null;
    filterConfig = null;
  }

  public void destroy() {
    encoding = null;
    filterConfig = null;
  }

  public void doFilter(ServletRequest request, ServletResponse response,
                       FilterChain chain) throws IOException, ServletException {
    String encoding = selectEncoding(request);
    if (encoding != null) {
      request.setCharacterEncoding(encoding);
    }
    chain.doFilter(request, response);
  }

  public void init(FilterConfig filterConfig) throws ServletException {
    this.filterConfig = filterConfig;
    encoding = filterConfig.getInitParameter("encoding");
  }

  protected String selectEncoding(ServletRequest request) {
    return encoding;
  }
}
