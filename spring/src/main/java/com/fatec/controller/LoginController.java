package com.fatec.controller;

import com.fatec.controller.adapter.LoginControllerAdapter;
import com.fatec.controller.dto.request.LoginRequest;
import com.fatec.controller.dto.response.AuthClaimsResponse;
import com.fatec.controller.dto.response.LoginResponse;
import com.fatec.entity.Login;
import com.fatec.entity.Token;
import com.fatec.security.TokenSecurity;
import com.fatec.security.dto.LoginUserDetails;
import com.fatec.service.LoginService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fatec/login")
@CrossOrigin(origins = "*")
public class LoginController {

    private static final String ACCESS_TOKEN_COOKIE = "access_token";
    private static final long ACCESS_TOKEN_MAX_AGE_SECONDS = 1200L;

    private final LoginService service;
    private final TokenSecurity tokenSecurity;

    public LoginController(LoginService service, TokenSecurity tokenSecurity) {
        this.service = service;
        this.tokenSecurity = tokenSecurity;
    }


    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/v1/save")
    public AuthClaimsResponse save(@RequestBody LoginRequest request, HttpServletResponse response) {
        Login save = service.salvar(LoginControllerAdapter.castRequest(request));

        // Autentica a pessoa recem-cadastrada e ja gera o token/cookie
        Login credentials = new Login(null, request.username(), request.password(), null);
        LoginUserDetails userDetails = tokenSecurity.autenticar(credentials);
        Token token = tokenSecurity.gerarToken(userDetails);

        ResponseCookie cookie = ResponseCookie.from(ACCESS_TOKEN_COOKIE, token.value())
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(ACCESS_TOKEN_MAX_AGE_SECONDS)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return new AuthClaimsResponse(
                save.id(),
                save.username(),
                save.roles().stream().map(Enum::name).toList()
        );
    }

    @GetMapping("/v1/validar-acesso")
    public String validar() {
        return "Acesso autorizado! O Token JWT funciona.";
    }

    @ResponseStatus(HttpStatus.OK)
    @PutMapping("/v1/update/{id}")
    public LoginResponse update(@PathVariable("id") String id, @RequestBody LoginRequest request) {
        Login updated = service.atualizar(id, LoginControllerAdapter.castRequest(request));
        return new LoginResponse(
                updated.id(),
                updated.username(),
                updated.roles()
        );
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/v1/delete/{id}")
    public void delete(@PathVariable("id") String id) {
        service.apagar(id);
    }
}