package com.jinwoo.mcp.departure.mcp;

import com.jinwoo.mcp.departure.client.ArrivalClient;
import com.jinwoo.mcp.departure.exception.ArrivalUnavailableException;
import com.jinwoo.mcp.departure.exception.InvalidInputException;
import com.jinwoo.mcp.departure.service.DepartureTimingService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class McpRequestDispatcherTest {

    @Test
    void returnsToolError_whenArrivalsUnavailable() {
        McpRequestDispatcher dispatcher = dispatcherWith((s, l, d) -> {
            throw new ArrivalUnavailableException("api down");
        });

        Map<String, Object> res = dispatcher.dispatch(assessCall("서울역", "1호선", 4));

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) res.get("result");
        assertThat(res).doesNotContainKey("error");
        assertThat(result.get("isError")).isEqualTo(true);
        assertThat(contentText(result)).startsWith("[판단 불가]");
    }

    @Test
    void returnsInputErrorAsToolResult_soTheAgentCanReadTheHint() {
        McpRequestDispatcher dispatcher = dispatcherWith((s, l, d) -> {
            throw new InvalidInputException("2호선은 방향을 내선 또는 외선으로 입력해 주세요.");
        });

        Map<String, Object> res = dispatcher.dispatch(assessCall("신대방역", "2호선", 10));

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) res.get("result");
        assertThat(res).doesNotContainKey("error");
        assertThat(result.get("isError")).isEqualTo(true);
        assertThat(contentText(result)).startsWith("[입력 오류]").contains("내선 또는 외선");
    }

    @Test
    void returnsInvalidParams_onlyForUnknownTool() {
        McpRequestDispatcher dispatcher = dispatcherWith((s, l, d) -> List.of(5));

        Map<String, Object> res = dispatcher.dispatch(Map.<String, Object>of(
                "jsonrpc", "2.0", "id", 1, "method", "tools/call",
                "params", Map.<String, Object>of("name", "no_such_tool", "arguments", Map.of())));

        @SuppressWarnings("unchecked")
        Map<String, Object> error = (Map<String, Object>) res.get("error");
        assertThat(error.get("code")).isEqualTo(-32602);
    }

    @Test
    void roundsUpFractionalTravelTime() {
        // 열차 5분 뒤, buffer 1분: 4.2분을 4분으로 자르면 GO_NOW, 5분으로 올리면 탑승 불가(TOO_LATE)
        McpRequestDispatcher dispatcher = dispatcherWith((s, l, d) -> List.of(5));

        Map<String, Object> res = dispatcher.dispatch(assessCall("서울역", "1호선", 4.2));

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) res.get("result");
        assertThat(contentText(result)).contains("TOO_LATE");
    }

    private McpRequestDispatcher dispatcherWith(ArrivalClient client) {
        return new McpRequestDispatcher(new DepartureTimingService(client));
    }

    private Map<String, Object> assessCall(String station, String line, Number estimated) {
        return Map.<String, Object>of(
                "jsonrpc", "2.0",
                "id", 1,
                "method", "tools/call",
                "params", Map.<String, Object>of(
                        "name", "assess_departure_timing",
                        "arguments", Map.<String, Object>of("station", station, "line", line, "estimatedTimeToStation", estimated)
                )
        );
    }

    @SuppressWarnings("unchecked")
    private String contentText(Map<String, Object> result) {
        Object[] content = (Object[]) result.get("content");
        return (String) ((Map<String, Object>) content[0]).get("text");
    }
}
