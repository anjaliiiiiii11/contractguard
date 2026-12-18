package com.contractguard.common.response;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    void successResponseIncludesDataAndUtcTimestamp() {
        ApiResponse<String> response = ApiResponse.success("Ready", "ok");

        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo("Ready");
        assertThat(response.data()).isEqualTo("ok");
        assertThat(response.timestamp()).isNotNull();
    }
}
