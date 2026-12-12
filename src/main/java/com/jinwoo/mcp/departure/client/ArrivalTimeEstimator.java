package com.jinwoo.mcp.departure.client;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 서울시 실시간 도착 정보 한 행에서 "몇 분 뒤 도착하는지"를 구한다.
 *
 * <p>barvlDt(도착까지 남은 초)는 노선·구간에 따라 0으로 오는 경우가 많다(예: 서울역 1호선).
 * 0을 그대로 쓰면 열차가 모두 걸러져 판단 불가가 되므로, 아래 순서로 추정한다.
 * <ol>
 *   <li>barvlDt &gt; 0 → 초를 분으로 올림</li>
 *   <li>arvlMsg2가 "N분 M초 후" → 그 시간</li>
 *   <li>arvlCd 3/4/5(전역 출발·진입·도착) → 1~2분</li>
 *   <li>arvlMsg2가 "[N]번째 전역" → N × 역간 평균 2분 (추정, N이 10 초과면 제외)</li>
 *   <li>arvlCd 0/1(당역 진입·도착) → 0분 (이미 와 있어 탈 수 없는 열차로 본다)</li>
 *   <li>그 밖(당역 출발 등) → null (제외)</li>
 * </ol>
 */
public final class ArrivalTimeEstimator {

    static final int MINUTES_PER_STATION = 2;

    /**
     * 실시간 API는 방향마다 가까운 열차 몇 대만 보여 준다. 그래서 "[30]번째 전역"처럼 먼 열차가 보여도
     * 그 사이에 아직 목록에 안 뜬 열차가 있을 수 있다. 먼 열차를 기준으로 "49분 기다리세요"라고 하면
     * 틀린 안내가 되므로, 이 역 수보다 멀면 추정하지 않고 제외한다.
     */
    static final int MAX_STATIONS_AWAY = 10;

    private static final Pattern MIN_SEC = Pattern.compile("(\\d+)\\s*분(?:\\s*(\\d+)\\s*초)?\\s*후");
    private static final Pattern SEC_ONLY = Pattern.compile("^\\s*(\\d+)\\s*초\\s*후");
    private static final Pattern NTH_PREV = Pattern.compile("\\[(\\d+)]\\s*번째\\s*전역");

    private ArrivalTimeEstimator() {}

    public static Integer estimateMinutes(String barvlDt, String arvlMsg2, String arvlCd) {
        Integer sec = parseInt(barvlDt);
        if (sec != null && sec > 0) {
            return (int) Math.ceil(sec / 60.0);
        }

        String msg = arvlMsg2 == null ? "" : arvlMsg2.trim();
        Matcher m = MIN_SEC.matcher(msg);
        if (m.find()) {
            int total = Integer.parseInt(m.group(1)) * 60 + (m.group(2) == null ? 0 : Integer.parseInt(m.group(2)));
            return (int) Math.ceil(total / 60.0);
        }
        m = SEC_ONLY.matcher(msg);
        if (m.find()) {
            int s = Integer.parseInt(m.group(1));
            return s == 0 ? 0 : (int) Math.ceil(s / 60.0);
        }

        String cd = arvlCd == null ? "" : arvlCd.trim();
        switch (cd) {
            case "3": return 1;                         // 전역 출발
            case "4", "5": return MINUTES_PER_STATION;  // 전역 진입·도착
            case "0", "1": return 0;                    // 당역 진입·도착
            case "2": return null;                      // 당역 출발 (이미 떠남)
            default: break;
        }

        m = NTH_PREV.matcher(msg);
        if (m.find()) {
            int stations = Integer.parseInt(m.group(1));
            return stations > MAX_STATIONS_AWAY ? null : stations * MINUTES_PER_STATION;
        }
        if (msg.startsWith("전역")) {
            return MINUTES_PER_STATION;
        }
        return null;
    }

    private static Integer parseInt(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.matches("\\d+") ? Integer.valueOf(t) : null;
    }
}
