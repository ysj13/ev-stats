package com.evstats.evapi;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * 한국환경공단 전기차 충전소 API 설정 (application.yml의 ev-api.*).
 * <p>
 * serviceKey는 공공데이터포털의 "인코딩" 키다.
 * URI를 만들 때 다시 인코딩하면 안 된다 (% → %25 이중 인코딩).
 */
@Validated
@ConfigurationProperties("ev-api")
public record EvApiProperties(
        @NotBlank String baseUrl,
        @NotBlank String serviceKey,
        @NotNull Duration connectTimeout,
        @NotNull Duration readTimeout
) {

    /** record 기본 toString()은 모든 필드를 출력하므로 serviceKey를 가린다. */
    @Override
    public String toString() {
        return "EvApiProperties[baseUrl=" + baseUrl
                + ", serviceKey=***"
                + ", connectTimeout=" + connectTimeout
                + ", readTimeout=" + readTimeout + "]";
    }
}
