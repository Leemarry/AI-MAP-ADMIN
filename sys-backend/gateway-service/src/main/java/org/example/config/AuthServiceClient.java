package org.example.config;


import org.example.common.Result;
import org.example.vo.VerifyResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.time.Duration;

@Component
public class AuthServiceClient {

    private final WebClient webClient;

    public AuthServiceClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://auth-service").build();
    }

    // ✅ 返回正确类型：Mono<Result<VerifyResponse>>
    public Mono<Result<VerifyResponse>> verify(String authHeader) {
        return webClient.post()
                .uri("/sso/auth/verify")
                .header("Authorization", authHeader)
                .retrieve()
                // 🔥 这里修复：指定泛型类型，不再裸写 Result
                .bodyToMono(new ParameterizedTypeReference<Result<VerifyResponse>>() {})
                .timeout(Duration.ofSeconds(3))
                .onErrorResume(this::fallback);
    }

    // ✅ 降级也返回正确类型
    private Mono<Result<VerifyResponse>> fallback(Throwable throwable) {
        Result<VerifyResponse> res = Result.error("认证服务降级：" + throwable.getMessage());
        return Mono.just(res);
    }
}