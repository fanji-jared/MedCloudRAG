package com.qiwenshare.file.config.security.filter;

import com.qiwenshare.common.exception.NotLoginException;
import com.qiwenshare.common.exception.QiwenException;
import com.qiwenshare.file.service.SysParamService;
import com.qiwenshare.file.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.annotation.Resource;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Jwt过滤器（第一个过滤器）：获取用户token，查询用户信息拼装到security中，以便后续filter使用
 */
@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {
    private static final List<String> ignoreUriList = Arrays.asList(
            "/api/user/register",
            "/api/user/login",
            "/api/user/checkuserlogininfo",
            "/api/filetransfer/downloadfile",
            "/api/filetransfer/preview",
            "/api/share/sharefileList",
            "/api/share/sharetype",
            "/api/share/checkextractioncode",
            "/api/share/checkendtime",
            "/api/admin/watermark/config/public",
            "/api/admin/system-config/public",
            "/api/param/clientip",
            "/error"
    );
    private String[] antWhiteUri = {"/*.html",
            "/**/*.html",
            "/**/*.css",
            "/**/*.js",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**",
            "/swagger-resources/**",
            "/webjars/**",
            "/doc.html",
            "/webSocket/**",
            "/error/**",};
    @Autowired
    private UserService userService;
    @Resource
    SysParamService sysParamService;

    @Value("${qiwen.file.version}")
    String qiwenVersion;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String version = sysParamService.getValue("version");
        if (!qiwenVersion.equals(version)) {
            throw new QiwenException(999999, "脚本未初始化，请在数据库执行数据初始化脚本，存放路径： '/resources/import.sql'！");
        }
        List<String> antWhiteUriList = Arrays.asList(antWhiteUri);
        for (String antWhiteUri : antWhiteUriList) {
            AntPathRequestMatcher regexRequestMatcher = new AntPathRequestMatcher(antWhiteUri, "GET", true);
            if (regexRequestMatcher.matches(request)) {
                chain.doFilter(request, response);
                return;
            }
        }

        if (ignoreUriList.contains(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }
        String token = request.getHeader("token");
        if (StringUtils.isEmpty(token)) {
            throw new NotLoginException("用户未登录");
        } else {
            String userId = userService.getUserIdByToken(token);
            if (userId == null) {
                throw new NotLoginException("用户未登录");
            }
            // 验证
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userService.loadUserByUsername(String.valueOf(userId));
                if (userDetails.isEnabled()) {
                    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    usernamePasswordAuthenticationToken
                            .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                }
            }
        }
        chain.doFilter(request, response);
    }

}