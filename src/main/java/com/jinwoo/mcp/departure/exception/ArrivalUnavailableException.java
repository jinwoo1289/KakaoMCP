package com.jinwoo.mcp.departure.exception;

/**
 * 실시간 도착 정보를 얻지 못해 출발 시점을 판단할 수 없을 때 던진다.
 * (API 호출 실패, 빈 응답, 해당 호선·방향 열차 없음)
 * 판단 결과(WAIT 등)로 위장하지 않고, 도구 실행 오류로 알리기 위한 예외.
 */
public class ArrivalUnavailableException extends RuntimeException {
    public ArrivalUnavailableException(String message) {
        super(message);
    }

    public ArrivalUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
