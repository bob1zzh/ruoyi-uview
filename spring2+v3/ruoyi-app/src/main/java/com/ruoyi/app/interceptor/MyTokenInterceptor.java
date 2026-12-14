package com.ruoyi.app.interceptor;

import com.ruoyi.app.annotation.MyToken;
import com.ruoyi.app.domain.AppUser;
import com.ruoyi.app.security.AppTokenService;
import com.ruoyi.app.service.IAppUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

@Component
public class MyTokenInterceptor implements HandlerInterceptor {

    @Autowired
    private AppTokenService appTokenService;

    @Autowired
    private IAppUserService appUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        
        MyToken myToken = method.getAnnotation(MyToken.class);
        if (myToken == null) {
            myToken = handlerMethod.getBeanType().getAnnotation(MyToken.class);
        }

        if (myToken != null && !myToken.required()) {
            return true;
        }

        String token = request.getHeader("Authorization");
        
        if (token == null || token.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        try {
            Long userId = appTokenService.getUserIdFromToken(token);
            AppUser user = appUserService.selectAppUserById(userId);
            
            if (user == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }

            request.setAttribute("currentUser", user);
            return true;
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
    }
}
