package api;

import io.qameta.allure.Step;
import models.registration.BlankPasswordRegistrationResponseModel;
import models.registration.ExistingUserResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import models.updateuser.PatchUpdateUserFirstNameBodyModel;
import models.updateuser.PutUpdateUserMissingFieldsResponseModel;
import models.updateuser.PutUpdateUserMissingUsernameResponseModel;
import models.updateuser.PutUpdateUserPartialBodyModel;
import models.updateuser.PutUpdateUserWithoutUsernameBodyModel;
import models.updateuser.SuccessfulUpdateUserResponseModel;
import models.updateuser.UnauthorizedUpdateUserResponseModel;
import models.updateuser.UpdateUserBodyModel;

import static io.restassured.RestAssured.given;
import static specs.registration.RegistrationSpec.blankPasswordRegistrationResponseSpec;
import static specs.registration.RegistrationSpec.blankUsernameRegistrationResponseSpec;
import static specs.registration.RegistrationSpec.existingUserRegistrationResponseSpec;
import static specs.registration.RegistrationSpec.registrationRequestSpec;
import static specs.registration.RegistrationSpec.successfulRegistrationResponseSpec;
import static specs.updateuser.UpdateUserSpec.authenticatedUpdateUserRequestSpec;
import static specs.updateuser.UpdateUserSpec.putUpdateUserMissingFieldsResponseSpec;
import static specs.updateuser.UpdateUserSpec.putUpdateUserMissingUsernameResponseSpec;
import static specs.updateuser.UpdateUserSpec.successfulUpdateUserResponseSpec;
import static specs.updateuser.UpdateUserSpec.unauthorizedUpdateUserResponseSpec;
import static specs.updateuser.UpdateUserSpec.updateUserRequestSpec;

public class UsersApiClient {

    @Step("[API] Регистрация пользователя POST /users/register/")
    public SuccessfulRegistrationResponseModel register(RegistrationBodyModel body) {
        return given(registrationRequestSpec)
                .body(body)
                .when()
                .post("/users/register/")
                .then()
                .spec(successfulRegistrationResponseSpec)
                .extract()
                .as(SuccessfulRegistrationResponseModel.class);
    }

    @Step("[API] Попытка повторной регистрации существующего пользователя POST /users/register/")
    public ExistingUserResponseModel registerExistingUser(RegistrationBodyModel body) {
        return given(registrationRequestSpec)
                .body(body)
                .when()
                .post("/users/register/")
                .then()
                .spec(existingUserRegistrationResponseSpec)
                .extract()
                .as(ExistingUserResponseModel.class);
    }

    @Step("[API] Регистрация с пустым username POST /users/register/")
    public ExistingUserResponseModel registerBlankUsername(RegistrationBodyModel body) {
        return given(registrationRequestSpec)
                .body(body)
                .when()
                .post("/users/register/")
                .then()
                .spec(blankUsernameRegistrationResponseSpec)
                .extract()
                .as(ExistingUserResponseModel.class);
    }

    @Step("[API] Регистрация с пустым password POST /users/register/")
    public BlankPasswordRegistrationResponseModel registerBlankPassword(RegistrationBodyModel body) {
        return given(registrationRequestSpec)
                .body(body)
                .when()
                .post("/users/register/")
                .then()
                .spec(blankPasswordRegistrationResponseSpec)
                .extract()
                .as(BlankPasswordRegistrationResponseModel.class);
    }

    @Step("[API] PUT-обновление профиля пользователя PUT /users/me/")
    public SuccessfulUpdateUserResponseModel updateUser(String accessToken, UpdateUserBodyModel body) {
        return given(authenticatedUpdateUserRequestSpec(accessToken))
                .body(body)
                .when()
                .put("/users/me/")
                .then()
                .spec(successfulUpdateUserResponseSpec)
                .extract()
                .as(SuccessfulUpdateUserResponseModel.class);
    }

    @Step("[API] PATCH-обновление профиля пользователя PATCH /users/me/")
    public SuccessfulUpdateUserResponseModel patchUser(String accessToken, PatchUpdateUserFirstNameBodyModel body) {
        return given(authenticatedUpdateUserRequestSpec(accessToken))
                .body(body)
                .when()
                .patch("/users/me/")
                .then()
                .spec(successfulUpdateUserResponseSpec)
                .extract()
                .as(SuccessfulUpdateUserResponseModel.class);
    }

    @Step("[API] PUT-обновление без обязательных полей PUT /users/me/")
    public PutUpdateUserMissingFieldsResponseModel updateUserMissingRequiredFields(
            String accessToken,
            PutUpdateUserPartialBodyModel body
    ) {
        return given(authenticatedUpdateUserRequestSpec(accessToken))
                .body(body)
                .when()
                .put("/users/me/")
                .then()
                .spec(putUpdateUserMissingFieldsResponseSpec)
                .extract()
                .as(PutUpdateUserMissingFieldsResponseModel.class);
    }

    @Step("[API] PUT-обновление без username PUT /users/me/")
    public PutUpdateUserMissingUsernameResponseModel updateUserMissingUsername(
            String accessToken,
            PutUpdateUserWithoutUsernameBodyModel body
    ) {
        return given(authenticatedUpdateUserRequestSpec(accessToken))
                .body(body)
                .when()
                .put("/users/me/")
                .then()
                .spec(putUpdateUserMissingUsernameResponseSpec)
                .extract()
                .as(PutUpdateUserMissingUsernameResponseModel.class);
    }

    @Step("[API] PUT-обновление без авторизации PUT /users/me/")
    public UnauthorizedUpdateUserResponseModel updateUserWithoutAuth(UpdateUserBodyModel body) {
        return given(updateUserRequestSpec)
                .body(body)
                .when()
                .put("/users/me/")
                .then()
                .spec(unauthorizedUpdateUserResponseSpec)
                .extract()
                .as(UnauthorizedUpdateUserResponseModel.class);
    }

    @Step("[API] PATCH-обновление без авторизации PATCH /users/me/")
    public UnauthorizedUpdateUserResponseModel patchUserWithoutAuth(PatchUpdateUserFirstNameBodyModel body) {
        return given(updateUserRequestSpec)
                .body(body)
                .when()
                .patch("/users/me/")
                .then()
                .spec(unauthorizedUpdateUserResponseSpec)
                .extract()
                .as(UnauthorizedUpdateUserResponseModel.class);
    }
}
