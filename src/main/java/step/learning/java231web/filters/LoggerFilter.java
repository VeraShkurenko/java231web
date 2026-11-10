package step.learning.java231web.filters;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggerFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("LOGGER FILTER INITIALIZED");
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        String dateTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern(
                        "dd.MM.yyyy HH:mm:ss"
                ));

        System.out.println(
                "LOGGER: "
                + dateTime
                + " "
                + httpRequest.getMethod()
                + " "
                + httpRequest.getRequestURI()
        );

        chain.doFilter(request, response);
    }
}