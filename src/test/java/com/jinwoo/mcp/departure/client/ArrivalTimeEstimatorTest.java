package com.jinwoo.mcp.departure.client;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ArrivalTimeEstimatorTest {

    @Test
    void usesBarvlDtWhenPositive() {
        assertThat(ArrivalTimeEstimator.estimateMinutes("150", "[3]번째 전역 (남영)", "99")).isEqualTo(3);
        assertThat(ArrivalTimeEstimator.estimateMinutes("60", null, null)).isEqualTo(1);
    }

    @Test
    void fallsBackToMessage_whenBarvlDtIsZero() {
        // 1호선 서울역처럼 barvlDt가 0으로 오던 경우: 이전에는 모두 걸러져 판단 불가가 됐다.
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "3분 20초 후 (남영)", "99")).isEqualTo(4);
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "5분 후 (용산)", "99")).isEqualTo(5);
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "[3]번째 전역 (청량리)", "99")).isEqualTo(6);
    }

    @Test
    void usesArrivalCode_forPreviousStation() {
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "전역 출발", "3")).isEqualTo(1);
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "전역 도착", "5")).isEqualTo(2);
    }

    @Test
    void trainAtOrLeavingStation_isNotCatchable() {
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "서울역 도착", "1")).isEqualTo(0);
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "서울역 출발", "2")).isNull();
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "알 수 없는 문구", "99")).isNull();
    }

    @Test
    void farTrain_isExcluded_becauseTrainsInBetweenMayNotBeListedYet() {
        // 실제 로그(서울역 1호선 상행): [30]번째 전역 열차를 60분으로 잡아 "49분 대기"를 안내했다.
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "[30]번째 전역 (서정리)", "99")).isNull();
        assertThat(ArrivalTimeEstimator.estimateMinutes("0", "[10]번째 전역 (금정)", "99")).isEqualTo(20);
    }
}
