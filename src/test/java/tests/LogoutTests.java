package tests;

import models.login.LoginBodyModel;
import models.logout.BlankRefreshTokenLogoutResponseModel;
import models.logout.InvalidRefreshTokenResponseModel;
import models.logout.LogoutBodyModel;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class LogoutTests extends TestBase {

    @Test
    public void successfulLogoutTest() {
        LoginBodyModel loginData = new LoginBodyModel(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);

        String refreshToken = step("Авторизация и получение refresh-токена", () ->
                apiClient.auth.loginAndGetRefreshToken(loginData)
        );

        step("Отправка запроса logout с refresh-токеном и проверка ответа (200)", () -> {
            LogoutBodyModel logoutData = new LogoutBodyModel(refreshToken);
            apiClient.auth.logout(logoutData);
        });
    }

    @Test
    public void invalidRefreshTokenLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel(TestData.INVALID_REFRESH_TOKEN);

        InvalidRefreshTokenResponseModel logoutResponse = step(
                "Отправка запроса logout с невалидным refresh-токеном и проверка ответа (401)", () ->
                        apiClient.auth.logoutInvalidRefreshToken(logoutData)
        );

        step("Проверка текста ошибки", () ->
                assertThat(logoutResponse.detail()).isEqualTo(TestData.INVALID_TOKEN_ERROR)
        );
    }

    @Test
    public void emptyRefreshTokenLogoutTest() {
        LogoutBodyModel logoutData = new LogoutBodyModel(TestData.EMPTY_VALUE);

        BlankRefreshTokenLogoutResponseModel logoutResponse = step(
                "Отправка запроса logout с пустым refresh-токеном и проверка ответа (400)", () ->
                        apiClient.auth.logoutBlankRefreshToken(logoutData)
        );

        step("Проверка текста ошибки", () ->
                assertThat(logoutResponse.refresh().get(0)).isEqualTo(TestData.BLANK_FIELD_ERROR)
        );
    }
}
