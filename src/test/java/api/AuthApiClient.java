package api;

import io.qameta.allure.Step;
import models.login.BlankCredentialsLoginResponseModel;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.login.WrongCredentialsLoginResponseModel;
import models.logout.BlankRefreshTokenLogoutResponseModel;
import models.logout.InvalidRefreshTokenResponseModel;
import models.logout.LogoutBodyModel;

import static io.restassured.RestAssured.given;
import static specs.login.LoginSpec.blankCredentialsLoginResponseSpec;
import static specs.login.LoginSpec.loginRequestSpec;
import static specs.login.LoginSpec.successfulLoginResponseSpec;
import static specs.login.LoginSpec.wrongCredentialsLoginResponseSpec;
import static specs.logout.LogoutSpec.blankRefreshTokenLogoutResponseSpec;
import static specs.logout.LogoutSpec.invalidRefreshTokenLogoutResponseSpec;
import static specs.logout.LogoutSpec.logoutRequestSpec;
import static specs.logout.LogoutSpec.successfulLogoutResponseSpec;

public class AuthApiClient {

    @Step("[API] Авторизация POST /auth/token/")
    public SuccessfulLoginResponseModel login(LoginBodyModel loginBody) {
        return given(loginRequestSpec)
                .body(loginBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract()
                .as(SuccessfulLoginResponseModel.class);
    }

    @Step("[API] Авторизация и получение refresh-токена")
    public String loginAndGetRefreshToken(LoginBodyModel loginBody) {
        return given(loginRequestSpec)
                .body(loginBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(successfulLoginResponseSpec)
                .extract()
                .path("refresh");
    }

    @Step("[API] Попытка авторизации с неверными учётными данными POST /auth/token/")
    public WrongCredentialsLoginResponseModel loginWrongCredentials(LoginBodyModel loginBody) {
        return given(loginRequestSpec)
                .body(loginBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(wrongCredentialsLoginResponseSpec)
                .extract()
                .as(WrongCredentialsLoginResponseModel.class);
    }

    @Step("[API] Авторизация с пустыми полями POST /auth/token/")
    public BlankCredentialsLoginResponseModel loginBlankCredentials(LoginBodyModel loginBody) {
        return given(loginRequestSpec)
                .body(loginBody)
                .when()
                .post("/auth/token/")
                .then()
                .spec(blankCredentialsLoginResponseSpec)
                .extract()
                .as(BlankCredentialsLoginResponseModel.class);
    }

    @Step("[API] Отправка запроса logout POST /auth/logout/")
    public void logout(LogoutBodyModel logoutBody) {
        given(logoutRequestSpec)
                .body(logoutBody)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(successfulLogoutResponseSpec);
    }

    @Step("[API] Logout с невалидным refresh-токеном POST /auth/logout/")
    public InvalidRefreshTokenResponseModel logoutInvalidRefreshToken(LogoutBodyModel logoutBody) {
        return given(logoutRequestSpec)
                .body(logoutBody)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(invalidRefreshTokenLogoutResponseSpec)
                .extract()
                .as(InvalidRefreshTokenResponseModel.class);
    }

    @Step("[API] Logout с пустым refresh-токеном POST /auth/logout/")
    public BlankRefreshTokenLogoutResponseModel logoutBlankRefreshToken(LogoutBodyModel logoutBody) {
        return given(logoutRequestSpec)
                .body(logoutBody)
                .when()
                .post("/auth/logout/")
                .then()
                .spec(blankRefreshTokenLogoutResponseSpec)
                .extract()
                .as(BlankRefreshTokenLogoutResponseModel.class);
    }
}
