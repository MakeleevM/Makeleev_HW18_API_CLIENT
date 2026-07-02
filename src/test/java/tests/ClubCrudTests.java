package tests;

import models.clubs.ClubModel;
import models.clubs.CreateClubBodyModel;
import models.clubs.NotFoundClubResponseModel;
import models.clubs.PatchClubBookTitleBodyModel;
import models.clubs.UnauthorizedClubResponseModel;
import models.clubs.UpdateClubBodyModel;
import models.login.LoginBodyModel;
import models.login.SuccessfulLoginResponseModel;
import models.registration.RegistrationBodyModel;
import models.registration.SuccessfulRegistrationResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class ClubCrudTests extends TestBase {

    String username;
    String password;
    String accessToken;
    int userId;

    @BeforeEach
    public void prepareAuthUser() {
        username = TestData.randomUsername();
        password = TestData.randomPassword();

        RegistrationBodyModel registrationData = new RegistrationBodyModel(username, password);

        SuccessfulRegistrationResponseModel registrationResponse = step(
                "Регистрация пользователя для теста", () ->
                        apiClient.users.register(registrationData)
        );

        userId = registrationResponse.id();

        LoginBodyModel loginData = new LoginBodyModel(username, password);

        SuccessfulLoginResponseModel loginResponse = step(
                "Авторизация и получение access-токена", () ->
                        apiClient.auth.login(loginData)
        );

        accessToken = loginResponse.access();
    }

    private CreateClubBodyModel randomClubData() {
        return new CreateClubBodyModel(
                TestData.randomBookTitle(),
                TestData.randomBookAuthors(),
                TestData.randomPublicationYear(),
                TestData.randomClubDescription(),
                TestData.CLUB_TELEGRAM_LINK
        );
    }

    @Test
    public void successfulCreateClubTest() {
        CreateClubBodyModel clubData = randomClubData();

        ClubModel createdClub = step(
                "Создание клуба и проверка ответа (201)", () ->
                        apiClient.clubs.createClub(accessToken, clubData)
        );

        step("Проверка данных созданного клуба", () -> {
            assertThat(createdClub.id()).isPositive();
            assertThat(createdClub.bookTitle()).isEqualTo(clubData.bookTitle());
            assertThat(createdClub.bookAuthors()).isEqualTo(clubData.bookAuthors());
            assertThat(createdClub.publicationYear()).isEqualTo(clubData.publicationYear());
            assertThat(createdClub.description()).isEqualTo(clubData.description());
            assertThat(createdClub.telegramChatLink()).isEqualTo(clubData.telegramChatLink());
            assertThat(createdClub.owner()).isEqualTo(userId);
            assertThat(createdClub.members()).contains(userId);
            assertThat(createdClub.reviews()).isEmpty();
            assertThat(createdClub.created()).isNotBlank();
        });
    }

    @Test
    public void successfulGetClubByIdTest() {
        ClubModel club = step(
                "Получение клуба по id и проверка ответа (200)", () ->
                        apiClient.clubs.getClubById(TestData.KNOWN_CLUB_ID)
        );

        step("Проверка данных клуба", () -> {
            assertThat(club.id()).isEqualTo(TestData.KNOWN_CLUB_ID);
            assertThat(club.bookTitle()).isEqualTo(TestData.KNOWN_CLUB_BOOK_TITLE);
            assertThat(club.bookAuthors()).isEqualTo(TestData.KNOWN_CLUB_BOOK_AUTHORS);
            assertThat(club.publicationYear()).isEqualTo(TestData.KNOWN_CLUB_PUBLICATION_YEAR);
            assertThat(club.owner()).isPositive();
            assertThat(club.members()).isNotEmpty();
        });
    }

    @Test
    public void successfulPutUpdateClubTest() {
        CreateClubBodyModel clubData = randomClubData();

        ClubModel createdClub = step("Создание клуба для обновления", () ->
                apiClient.clubs.createClub(accessToken, clubData)
        );

        UpdateClubBodyModel updateData = new UpdateClubBodyModel(
                "PUT " + TestData.randomBookTitle(),
                "PUT " + TestData.randomBookAuthors(),
                TestData.randomPublicationYear(),
                "PUT " + TestData.randomClubDescription(),
                TestData.CLUB_TELEGRAM_LINK
        );

        ClubModel updatedClub = step(
                "PUT-обновление клуба и проверка ответа (200)", () ->
                        apiClient.clubs.updateClub(accessToken, createdClub.id(), updateData)
        );

        step("Проверка обновлённых данных клуба", () -> {
            assertThat(updatedClub.id()).isEqualTo(createdClub.id());
            assertThat(updatedClub.bookTitle()).isEqualTo(updateData.bookTitle());
            assertThat(updatedClub.bookAuthors()).isEqualTo(updateData.bookAuthors());
            assertThat(updatedClub.publicationYear()).isEqualTo(updateData.publicationYear());
            assertThat(updatedClub.description()).isEqualTo(updateData.description());
            assertThat(updatedClub.telegramChatLink()).isEqualTo(updateData.telegramChatLink());
            assertThat(updatedClub.modified()).isNotBlank();
        });
    }

    @Test
    public void successfulPatchUpdateClubTest() {
        CreateClubBodyModel clubData = randomClubData();

        ClubModel createdClub = step("Создание клуба для частичного обновления", () ->
                apiClient.clubs.createClub(accessToken, clubData)
        );

        String patchedTitle = "PATCH " + TestData.randomBookTitle();
        PatchClubBookTitleBodyModel patchData = new PatchClubBookTitleBodyModel(patchedTitle);

        ClubModel patchedClub = step(
                "PATCH-обновление bookTitle и проверка ответа (200)", () ->
                        apiClient.clubs.patchClub(accessToken, createdClub.id(), patchData)
        );

        step("Проверка частично обновлённых данных", () -> {
            assertThat(patchedClub.id()).isEqualTo(createdClub.id());
            assertThat(patchedClub.bookTitle()).isEqualTo(patchedTitle);
            assertThat(patchedClub.bookAuthors()).isEqualTo(clubData.bookAuthors());
            assertThat(patchedClub.publicationYear()).isEqualTo(clubData.publicationYear());
            assertThat(patchedClub.description()).isEqualTo(clubData.description());
            assertThat(patchedClub.modified()).isNotBlank();
        });
    }

    @Test
    public void successfulDeleteClubTest() {
        CreateClubBodyModel clubData = randomClubData();

        ClubModel createdClub = step("Создание клуба для удаления", () ->
                apiClient.clubs.createClub(accessToken, clubData)
        );

        step("Удаление клуба и проверка ответа (204)", () ->
                apiClient.clubs.deleteClub(accessToken, createdClub.id())
        );

        NotFoundClubResponseModel notFoundResponse = step(
                "Проверка, что клуб удалён (404)", () ->
                        apiClient.clubs.getClubByIdNotFound(createdClub.id())
        );

        step("Проверка текста ошибки", () ->
                assertThat(notFoundResponse.detail()).isEqualTo(TestData.CLUB_NOT_FOUND_ERROR)
        );
    }

    @Test
    public void successfulClubCrudFlowTest() {
        CreateClubBodyModel clubData = randomClubData();

        ClubModel createdClub = step(
                "Create: создание клуба (201)", () ->
                        apiClient.clubs.createClub(accessToken, clubData)
        );

        ClubModel readClub = step(
                "Read: получение клуба по id (200)", () ->
                        apiClient.clubs.getClubById(createdClub.id())
        );

        step("Read: проверка данных клуба", () ->
                assertThat(readClub.bookTitle()).isEqualTo(clubData.bookTitle())
        );

        UpdateClubBodyModel updateData = new UpdateClubBodyModel(
                "CRUD PUT " + TestData.randomBookTitle(),
                TestData.randomBookAuthors(),
                TestData.randomPublicationYear(),
                TestData.randomClubDescription(),
                TestData.CLUB_TELEGRAM_LINK
        );

        ClubModel updatedClub = step(
                "Update: PUT-обновление клуба (200)", () ->
                        apiClient.clubs.updateClub(accessToken, createdClub.id(), updateData)
        );

        step("Update: проверка PUT-обновления", () ->
                assertThat(updatedClub.bookTitle()).isEqualTo(updateData.bookTitle())
        );

        String patchedTitle = "CRUD PATCH " + TestData.randomBookTitle();

        ClubModel patchedClub = step(
                "Update: PATCH-обновление клуба (200)", () ->
                        apiClient.clubs.patchClub(
                                accessToken,
                                createdClub.id(),
                                new PatchClubBookTitleBodyModel(patchedTitle)
                        )
        );

        step("Update: проверка PATCH-обновления", () ->
                assertThat(patchedClub.bookTitle()).isEqualTo(patchedTitle)
        );

        step("Delete: удаление клуба (204)", () ->
                apiClient.clubs.deleteClub(accessToken, createdClub.id())
        );

        NotFoundClubResponseModel notFoundResponse = step(
                "Delete: проверка удаления (404)", () ->
                        apiClient.clubs.getClubByIdNotFound(createdClub.id())
        );

        step("Delete: проверка текста ошибки", () ->
                assertThat(notFoundResponse.detail()).isEqualTo(TestData.CLUB_NOT_FOUND_ERROR)
        );
    }

    @Test
    public void unauthorizedCreateClubTest() {
        CreateClubBodyModel clubData = randomClubData();

        UnauthorizedClubResponseModel response = step(
                "Создание клуба без авторизации и проверка ответа (401)", () ->
                        apiClient.clubs.createClubWithoutAuth(clubData)
        );

        step("Проверка текста ошибки", () ->
                assertThat(response.detail()).isEqualTo(TestData.AUTH_CREDENTIALS_NOT_PROVIDED_ERROR)
        );
    }

    @Test
    public void unauthorizedUpdateClubTest() {
        CreateClubBodyModel clubData = randomClubData();

        ClubModel createdClub = step("Создание клуба авторизованным пользователем", () ->
                apiClient.clubs.createClub(accessToken, clubData)
        );

        UpdateClubBodyModel updateData = new UpdateClubBodyModel(
                TestData.randomBookTitle(),
                TestData.randomBookAuthors(),
                TestData.randomPublicationYear(),
                TestData.randomClubDescription(),
                TestData.CLUB_TELEGRAM_LINK
        );

        UnauthorizedClubResponseModel response = step(
                "PUT-обновление клуба без авторизации и проверка ответа (401)", () ->
                        apiClient.clubs.updateClubWithoutAuth(createdClub.id(), updateData)
        );

        step("Проверка текста ошибки", () ->
                assertThat(response.detail()).isEqualTo(TestData.AUTH_CREDENTIALS_NOT_PROVIDED_ERROR)
        );
    }

    @Test
    public void unauthorizedDeleteClubTest() {
        CreateClubBodyModel clubData = randomClubData();

        ClubModel createdClub = step("Создание клуба авторизованным пользователем", () ->
                apiClient.clubs.createClub(accessToken, clubData)
        );

        UnauthorizedClubResponseModel response = step(
                "Удаление клуба без авторизации и проверка ответа (401)", () ->
                        apiClient.clubs.deleteClubWithoutAuth(createdClub.id())
        );

        step("Проверка текста ошибки", () ->
                assertThat(response.detail()).isEqualTo(TestData.AUTH_CREDENTIALS_NOT_PROVIDED_ERROR)
        );
    }
}
