package com.contractguard.common.response;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(boolean success, String message, String errorCode, List<String> details, Instant timestamp) { }
