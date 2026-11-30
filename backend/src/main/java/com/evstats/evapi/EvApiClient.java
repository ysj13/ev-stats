package com.evstats.evapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 한국환경공단 충전소 API를 호출한다.
 * <p>
 * 호출 1번 = 페이지 1개. 페이지 반복·재시도·저장은 호출하는 쪽(수집기)이 맡는다.
 * 요청 URI에는 serviceKey가 들어 있으므로 로그에 URI를 남기지 않는다.
 */
@Component
public class EvApiClient {

    private static final Logger log = LoggerFactory.getLogger(EvApiClient.class);

    /** 활용가이드에 명시된 페이지당 최대 건수. 호출 수를 줄이려고 항상 최대값으로 요청한다. */
    static final int NUM_OF_ROWS = 9999;
    private static final String DATA_TYPE = "JSON";
    private static final String STATUS_PATH = "/getChargerStatus";

    private final RestClient restClient;
    private final EvApiProperties properties;

    public EvApiClient(RestClient restClient, EvApiProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    /**
     * 최근 {@code periodMinutes}분 동안 갱신된 충전기 상태를 한 페이지 조회한다.
     *
     * @param zcode         지역 코드 (예: 서울 {@code "11"})
     * @param periodMinutes 조회 기간(분), 1~10
     * @param pageNo        페이지 번호, 1부터 시작
     * @return 응답 본문 (JSON 문자열). 오류 응답도 그대로 반환될 수 있다.
     */
    public String fetchStatus(String zcode, int periodMinutes, int pageNo) {
        if (periodMinutes < 1 || periodMinutes > 10) {
            throw new IllegalArgumentException("periodMinutes는 1~10이어야 한다: " + periodMinutes);
        }
        if (pageNo < 1) {
            throw new IllegalArgumentException("pageNo는 1 이상이어야 한다: " + pageNo);
        }

        long start = System.nanoTime();

        String body = restClient.get()
                .uri(b -> b.path(STATUS_PATH)
                        .queryParam("serviceKey", properties.serviceKey())
                        .queryParam("pageNo", pageNo)
                        .queryParam("numOfRows", NUM_OF_ROWS)
                        .queryParam("period", periodMinutes)
                        .queryParam("zcode", zcode)
                        .queryParam("dataType", DATA_TYPE)
                        .build())
                .retrieve()
                .body(String.class);

        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        log.info("ev-api {} zcode={} period={} pageNo={} elapsedMs={} length={}",
                STATUS_PATH, zcode, periodMinutes, pageNo, elapsedMs,
                body == null ? 0 : body.length());

        return body;
    }
}