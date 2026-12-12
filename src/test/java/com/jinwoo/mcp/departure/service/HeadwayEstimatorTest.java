package com.jinwoo.mcp.departure.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HeadwayEstimatorTest {

    @Test
    void extrapolatesWithAverageGap() {
        HeadwayEstimator.Estimate est = HeadwayEstimator.nextCatchable(List.of(5, 8), 9);
        assertThat(est.arrivalMinutes()).isEqualTo(11);
        assertThat(est.headwayMinutes()).isEqualTo(3);

        // 서울역 1호선 상행(2·6분 뒤), 이동 10분 + 여유 1분 → 배차 4분: 10 → 14
        assertThat(HeadwayEstimator.nextCatchable(List.of(2, 6), 11).arrivalMinutes()).isEqualTo(14);
    }

    @Test
    void returnsNull_whenNotEnoughOrIrregularData() {
        assertThat(HeadwayEstimator.nextCatchable(List.of(5), 9)).isNull();          // 1대뿐
        assertThat(HeadwayEstimator.nextCatchable(List.of(3, 4), 9)).isNull();       // 간격 1분
        assertThat(HeadwayEstimator.nextCatchable(List.of(2, 30), 31)).isNull();     // 간격 28분
        assertThat(HeadwayEstimator.nextCatchable(List.of(2, 6), 40)).isNull();      // 너무 먼 추정
    }
}
