package com.jinwoo.mcp.departure.client;

import com.jinwoo.mcp.departure.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DirectionResolverTest {

    @Test
    void line2AcceptsInnerAndOuter() {
        assertThat(DirectionResolver.resolve("내선", "2호선")).isEqualTo("내선");
        assertThat(DirectionResolver.resolve(" 외선 ", "2")).isEqualTo("외선");
    }

    @Test
    void line2RejectsUpDown_insteadOfMixingBothDirections() {
        // 이전에는 필터를 꺼서 내선·외선 열차가 섞였다. 이제는 입력 오류로 알린다.
        assertThatThrownBy(() -> DirectionResolver.resolve("상행", "2호선"))
                .isInstanceOf(InvalidInputException.class)
                .hasMessageContaining("내선 또는 외선");
        assertThatThrownBy(() -> DirectionResolver.resolve("down", "2호선"))
                .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void otherLinesAcceptUpDown() {
        assertThat(DirectionResolver.resolve("상행", "1호선")).isEqualTo("상행");
        assertThat(DirectionResolver.resolve("down", "4")).isEqualTo("하행");
    }

    @Test
    void otherLinesRejectInnerOuter() {
        assertThatThrownBy(() -> DirectionResolver.resolve("내선", "1호선"))
                .isInstanceOf(InvalidInputException.class)
                .hasMessageContaining("1호선은 방향을 상행 또는 하행으로");
    }

    @Test
    void missingOrUnknownDirectionIsInputError() {
        assertThatThrownBy(() -> DirectionResolver.resolve(null, "1호선"))
                .isInstanceOf(InvalidInputException.class)
                .hasMessageContaining("방향(direction)이 필요합니다");
        assertThatThrownBy(() -> DirectionResolver.resolve(" ", "2호선"))
                .isInstanceOf(InvalidInputException.class);
        assertThatThrownBy(() -> DirectionResolver.resolve("왼쪽", "1호선"))
                .isInstanceOf(InvalidInputException.class)
                .hasMessageContaining("알 수 없는 방향");
    }
}
