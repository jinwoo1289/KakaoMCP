package com.jinwoo.mcp.departure.exception;

/**
 * 사용자 입력 값 자체가 잘못된 경우(지원하지 않는 호선 등).
 * 디스패처에서 JSON-RPC -32602(Invalid params)로 변환한다.
 */
public class InvalidInputException extends RuntimeException {
    public InvalidInputException(String message) {
        super(message);
    }
}
