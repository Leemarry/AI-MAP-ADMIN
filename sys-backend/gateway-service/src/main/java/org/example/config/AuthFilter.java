package org.example.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.example.common.Result;
import org.example.utils.LogUtils;
import org.example.vo.VerifyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AuthFilter implements GlobalFilter, Ordered {
    private final AuthServiceClient authServiceClient;

    public AuthFilter(AuthServiceClient authServiceClient) {
        this.authServiceClient = authServiceClient;
    }


    // 正确请求头名称（修正拼写错误）
    private static final String HEADER_NAME = "Authorization";


    // 从配置文件注入白名单
    @Value("${config.whiteList:[/sso/auth/login,/sso/auth/verifyTicket,/sso/auth/getTicket,/sso/auth/register,/doc.html,/swagger-ui,/swagger-resources,/v3/api-docs,/webjars,/favicon.ico]}")
    private String whiteListStr;
    private List<String> whiteList;

    // 初始化白名单
    @PostConstruct
    public void initWhiteList() {
//        whiteList = Arrays.stream(whiteListStr.split(","))
//                .map(String::trim)
//                .collect(Collectors.toList()); // 替换 toList() → 兼容低版本JDK

        whiteList = Arrays.stream(whiteListStr.split(","))
                .map(String::trim)
                // 🔥 强制去掉方括号！
                .map(s -> s.replaceAll("[\\[\\]]", ""))
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList());


        LogUtils.info(AuthFilter.class, "=============白名单加载完成：" + whiteList + "=============");
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        LogUtils.info(AuthFilter.class, "============过滤器============");
        // 获取请求对象
        ServerHttpRequest request = exchange.getRequest();
        // 获取响应对象
        ServerHttpResponse response = exchange.getResponse();
        // 获取请求地址
        String path = request.getURI().getPath();
        // 获取token信息
        String token = request.getHeaders().getFirst(HEADER_NAME);

        LogUtils.info(AuthFilter.class, "请求路径: " + path);
        LogUtils.info(AuthFilter.class, "Token: " + token);

        // 判断是否为白名单请求，以及一些内置不需要验证的请求。(登录请求也包含其中)。
        // 如果当前请求中包含token令牌不为空的时候，也会继续验证Token的合法性，这样就能保证
        // Token中的用户信息被业务接口正常访问到了。而如果当token为空的时候，白名单的接口可以
        // 被网关直接转发，无需登录验证。当然被转发的接口，也无法获取到用户的token身份数据了。

        if (isWhiteList(path)) {
            return chain.filter(exchange);
        }


        // Token 为空或格式错误
        if (token == null) {
            return unauthorized(exchange, "未登录或Token无效");
        }

        // ========================
        // 🔥 响应式调用（无阻塞、无报错）
        // ========================
        return authServiceClient.verify(token)
                .flatMap(result -> {
                    // 调用失败 / 校验失败
                    if (result == null || !result.isSuccess() || result.getData() == null || !result.getData().getValid()) {
                        LogUtils.warn(AuthFilter.class, "认证服务异常：" + result.getMessage());
                        return unauthorized(exchange, "Token已过期或无效");
                    }

                    // 校验通过 → 把用户信息放入请求头
                    VerifyResponse verifyResponse = result.getData();
                    LogUtils.info(AuthFilter.class, "用户信息：" + verifyResponse);
                    ServerHttpRequest modifiedRequest = request.mutate()
                            .header("X-User-Id", String.valueOf(verifyResponse.getUserId()))
                            .header("X-Username", verifyResponse.getUsername())
//                            .header("X-Roles", verifyResponse.getRoles())
//                            // 网关标识
//                            .header("X-Internal-Request", "gateway")
                            .build();

                    return chain.filter(exchange.mutate().request(modifiedRequest).build());
                })
                // 🔥 服务异常/超时 → 自动降级
                .onErrorResume(e -> {
                    LogUtils.error(AuthFilter.class, "认证服务异常", e);
                    return unauthorized(exchange, "认证服务异常，请稍后重试");
                });

//        try {
//           // 远程调用认证服务校验 Token
//            Result<VerifyResponse> result = authFeignClient.verify(token);
//
//            // 校验失败
//            if (result == null || !result.isSuccess() || result.getData() == null || !result.getData().getValid()) {
//                return unauthorized(exchange, "Token已过期或无效");
//            }
//
//            // 校验通过，把用户信息放入请求头传给下游服务
//            VerifyResponse verifyResponse = result.getData();
//            ServerHttpRequest modifiedRequest = request.mutate()
//                    .header("user-id", String.valueOf(verifyResponse.getUserId()))
//                    .header("username", verifyResponse.getUsername())
//                    .build();
//
//            return chain.filter(exchange.mutate().request(modifiedRequest).build());
//
//        } catch (Exception e) {
//            LogUtils.error(AuthFilter.class, "认证服务异常", e);
//            return unauthorized(exchange, "认证服务异常");
//        }
    }


    /**
     * 正确的白名单匹配（精确匹配 + 前缀匹配）
     */
    private boolean isWhiteList(String path) {
        // 精确匹配 /sso/auth/login 等完整路径
        boolean exactMatch = whiteList.contains(path);
        if (exactMatch) {
            return true;
        }
        // 前缀匹配（适配swagger、doc.html这类带参数的路径）
        return whiteList.stream()
                .anyMatch(whitePath -> path.startsWith(whitePath));
    }
    /**
     * 统一返回 401 未授权 JSON 响应
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");

        Result<Void> result = Result.error(message);
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(result);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            String errorJson = "{\"success\":false,\"message\":\"" + message + "\"}";
            byte[] bytes = errorJson.getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        }
    }

    /**
     * 过滤器优先级（数值越小越先执行）
     */
    @Override
    public int getOrder() {
        return -100;
    }
}
