package com.jinwoo.mcp.departure.client;

import com.jinwoo.mcp.departure.exception.InvalidInputException;

/**
 * 실시간 도착 API의 updnLine 값과 비교할 방향을 정한다. 방향 필터는 항상 적용한다.
 *
 * 2호선 실시간 데이터의 방향은 내선/외선이고, 나머지 호선은 상행/하행이다.
 * 이전에는 방향을 생략했거나, 호선과 맞지 않거나, 알 수 없는 값이면 필터를 조용히 꺼서
 * 반대 방향 열차까지 섞어 출발 시점을 판단했다. 이제는 모두 입력 오류로 알리고, 서로 변환하지 않는다
 * (2호선의 상행이 내선인지 외선인지는 역마다 다르다). Python 재구현(KakaoMCP-py)과 같은 규칙이다.
 */
public final class DirectionResolver {

    private DirectionResolver() {
    }

    public static String resolve(String direction, String line) {
        boolean line2 = isLine2(line);
        String allowedA = line2 ? "내선" : "상행";
        String allowedB = line2 ? "외선" : "하행";
        String wrongA = line2 ? "상행" : "내선";
        String wrongB = line2 ? "하행" : "외선";
        String hint = line2
                ? "2호선은 방향을 내선 또는 외선으로 입력해 주세요."
                : lineName(line) + "은 방향을 상행 또는 하행으로 입력해 주세요.";

        if (direction == null || direction.isBlank()) {
            throw new InvalidInputException("방향(direction)이 필요합니다. " + hint);
        }
        String d = canonical(direction);
        if (d.equals(allowedA) || d.equals(allowedB)) {
            return d;
        }
        if (d.equals(wrongA) || d.equals(wrongB)) {
            throw new InvalidInputException(hint);
        }
        throw new InvalidInputException("알 수 없는 방향입니다: " + direction.trim() + ". " + hint);
    }

    static boolean isLine2(String line) {
        if (line == null) {
            return false;
        }
        String s = line.trim();
        return s.equals("2") || s.equals("2호선");
    }

    private static String canonical(String direction) {
        String d = direction.trim();
        if (d.equalsIgnoreCase("up")) {
            return "상행";
        }
        if (d.equalsIgnoreCase("down")) {
            return "하행";
        }
        return d;
    }

    private static String lineName(String line) {
        String name = line == null ? "" : line.trim();
        return name.chars().allMatch(Character::isDigit) && !name.isEmpty() ? name + "호선" : name;
    }
}
