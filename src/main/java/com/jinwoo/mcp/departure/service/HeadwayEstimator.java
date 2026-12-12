package com.jinwoo.mcp.departure.service;

import java.util.List;

/**
 * 실시간 목록에 보이는 열차를 모두 놓칠 때, 목록 밖 다음 열차의 도착 시각을 배차 간격으로 추정한다.
 *
 * <p>서울시 실시간 API는 방향마다 가까운 열차 2~4대만 보여 준다(2호선은 약 10분 안쪽).
 * 역까지 이동 시간이 그보다 길면 실제로 타게 될 열차는 아직 목록에 없다.
 * 보이는 열차들의 평균 간격을 배차 간격으로 보고 그 뒤 열차를 이어 붙여 추정한다.
 *
 * <p>추정하지 않는 경우(null): 보이는 열차가 2대 미만, 배차 간격이 2~15분 범위를 벗어남,
 * 마지막으로 보이는 열차보다 20분 넘게 뒤의 열차가 필요함.
 */
public final class HeadwayEstimator {

    static final int MIN_HEADWAY = 2;
    static final int MAX_HEADWAY = 15;
    static final int MAX_EXTRAPOLATION = 20;

    public record Estimate(int arrivalMinutes, int headwayMinutes) {}

    private HeadwayEstimator() {}

    /**
     * @param arrivals 보이는 열차의 남은 분 (오름차순)
     * @param needed   이동 시간 + 여유. 이 분 이후에 오는 열차만 탈 수 있다.
     */
    public static Estimate nextCatchable(List<Integer> arrivals, int needed) {
        if (arrivals == null || arrivals.size() < 2) return null;

        int first = arrivals.get(0);
        int last = arrivals.get(arrivals.size() - 1);
        // 내림: 간격을 짧게 잡아야 실제보다 늦게 출발하라고 안내해 열차를 놓치는 일이 줄어든다.
        int headway = (last - first) / (arrivals.size() - 1);
        if (headway < MIN_HEADWAY || headway > MAX_HEADWAY) return null;
        if (needed - last > MAX_EXTRAPOLATION) return null;

        int next = last + headway;
        while (next < needed) {
            next += headway;
        }
        return new Estimate(next, headway);
    }
}
