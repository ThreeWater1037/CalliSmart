package com.aminos.callismart.filter;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.aminos.callismart.pojo.Result;
import com.aminos.callismart.utils.JwtUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;


//登录检查过滤器
@Slf4j
@Component
public class LoginCheckFilter implements Filter {
    private final ObjectMapper objectMapper;

    public LoginCheckFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        //强转
        HttpServletRequest req=(HttpServletRequest) servletRequest;
        HttpServletResponse resp=(HttpServletResponse) servletResponse;
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }
        //获取请求路径
        String url = req.getRequestURL().toString();
        if(url.contains("login")||url.contains("reg")){
            filterChain.doFilter(servletRequest,servletResponse);
            return;
        }
        //获取请求头中的token
        String jwt = resolveToken(req);
        //判断是否有token
        if(!StringUtils.hasLength(jwt)){
            writeNotLogin(resp);
            return;
        }
        //解析token
        try {
            JwtUtils.parseJWT(jwt);
        } catch (Exception e) {
            e.printStackTrace();
            //解析失败
            log.info("令牌解析失败");
            writeNotLogin(resp);
            return;
        }
        //放行
        log.info("令牌合法，放行");
        filterChain.doFilter(servletRequest,servletResponse);

    }

    private String resolveToken(HttpServletRequest req) {
        String authorization = req.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasLength(authorization) && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return req.getHeader("token");
    }

    private void writeNotLogin(HttpServletResponse resp) throws IOException {
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(objectMapper.writeValueAsString(Result.error("NOT_LOGIN")));
    }
}
