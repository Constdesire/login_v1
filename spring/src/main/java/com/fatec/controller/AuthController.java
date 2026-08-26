package com.fatec.controller;

import com.fatec.controller.adapter.AuthControllerAdapter;
import com.fatec.controller.dto.request.AuthRequest;
import com.fatec.controller.dto.response.AuthClaimsResponse;
import com.fatec.entity.Login;
import com.fatec.entity.Token;
import com.fatec.repository.LoginRepository;
import com.fatec.security.TokenSecurity;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fatec/login")
public class AuthController {

    private static final String ACCESS_TOKEN_COOKIE = "access_token";
    private static final long ACCESS_TOKEN_MAX_AGE_SECONDS = 1200L;

    private final TokenSecurity tokenSecurity;
    private final LoginRepository loginRepository;

    public AuthController(TokenSecurity tokenSecurity, LoginRepository loginRepository) {
        this.tokenSecurity = tokenSecurity;
        this.loginRepository = loginRepository;
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/v1/auth")
    public AuthClaimsResponse user(@RequestBody AuthRequest request, HttpServletResponse response) {
        Token token = tokenSecurity.gerarToken(AuthControllerAdapter.cast(request));

        ResponseCookie cookie = ResponseCookie.from(ACCESS_TOKEN_COOKIE, token.value())
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(ACCESS_TOKEN_MAX_AGE_SECONDS)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        Login user = loginRepository.findByUsername(request.username());

        return new AuthClaimsResponse(
                user.id(),
                user.username(),
                user.roles().stream().map(Enum::name).toList()
        );
    }

    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/v1/logout")
    public void logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(ACCESS_TOKEN_COOKIE, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(0)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/v1/auth/forget/{username}")
    public String forgetPassword(@PathVariable("username") String username) {
        return "Olá " + username + " enviamos sua senha para o seu email";
    }
}