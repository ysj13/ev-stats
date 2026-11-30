package com.evstats.evapi;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;

/**
 * 충전소 API 호출용 {@link RestClient}를 조립한다.
 * <p>
 * serviceKey가 이미 인코딩된 값이므로 URI 인코딩을 끈다({@code EncodingMode.NONE}).
 * 타임아웃은 {@link EvApiProperties}의 값을 사용한다.
 */
@Configuration
public class EvApiClientConfig {

    @Bean
    RestClient evApiRestClient(RestClient.Builder builder, EvApiProperties properties) {
        // 1) base URL + 인코딩 비활성화
        //    serviceKey는 이미 인코딩된 키라서 다시 인코딩하면 % → %25가 된다.
        //    baseUrl은 여기에만 넣는다. builder.baseUrl()과 같이 쓰면 그쪽은 무시된다.
        DefaultUriBuilderFactory uriBuilderFactory = new DefaultUriBuilderFactory(properties.baseUrl());
        uriBuilderFactory.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.NONE);

        // 2) 타임아웃 적용 (JDK HttpClient 사용, 추가 의존성 없음)
        ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(properties.connectTimeout())
                .withReadTimeout(properties.readTimeout());
        ClientHttpRequestFactory requestFactory = ClientHttpRequestFactoryBuilder.jdk().build(settings);

        // 3) 조립
        //    주입받은 Builder는 prototype 빈이라 여기서 바꿔도 다른 RestClient에 영향이 없다.
        return builder.uriBuilderFactory(uriBuilderFactory)
                .requestFactory(requestFactory)
                .build();
    }
}
