package com.fatec.controller.dto.response;

import java.util.List;

public record AuthClaimsResponse(
        String id,
        String username,
        List<String> roles
) {
}
