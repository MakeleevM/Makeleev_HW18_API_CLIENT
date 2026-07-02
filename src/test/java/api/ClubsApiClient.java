package api;

import io.qameta.allure.Step;
import models.clubs.ClubModel;
import models.clubs.ClubsListResponseModel;
import models.clubs.CreateClubBodyModel;
import models.clubs.NotFoundClubResponseModel;
import models.clubs.PatchClubBookTitleBodyModel;
import models.clubs.UnauthorizedClubResponseModel;
import models.clubs.UpdateClubBodyModel;

import static io.restassured.RestAssured.given;
import static specs.clubs.ClubsSpec.authenticatedClubsRequestSpec;
import static specs.clubs.ClubsSpec.clubsRequestSpec;
import static specs.clubs.ClubsSpec.createClubResponseSpec;
import static specs.clubs.ClubsSpec.deleteClubResponseSpec;
import static specs.clubs.ClubsSpec.getClubByIdResponseSpec;
import static specs.clubs.ClubsSpec.getClubsListResponseSpec;
import static specs.clubs.ClubsSpec.notFoundClubResponseSpec;
import static specs.clubs.ClubsSpec.unauthorizedClubResponseSpec;
import static specs.clubs.ClubsSpec.updateClubResponseSpec;

public class ClubsApiClient {

    @Step("[API] Получение списка клубов GET /clubs/")
    public ClubsListResponseModel getClubs() {
        return given(clubsRequestSpec)
                .when()
                .get("/clubs/")
                .then()
                .spec(getClubsListResponseSpec)
                .extract()
                .as(ClubsListResponseModel.class);
    }

    @Step("[API] Получение списка клубов GET /clubs/?page={page}")
    public ClubsListResponseModel getClubsByPage(int page) {
        return given(clubsRequestSpec)
                .queryParam("page", page)
                .when()
                .get("/clubs/")
                .then()
                .spec(getClubsListResponseSpec)
                .extract()
                .as(ClubsListResponseModel.class);
    }

    @Step("[API] Создание клуба POST /clubs/")
    public ClubModel createClub(String accessToken, CreateClubBodyModel body) {
        return given(authenticatedClubsRequestSpec(accessToken))
                .body(body)
                .when()
                .post("/clubs/")
                .then()
                .spec(createClubResponseSpec)
                .extract()
                .as(ClubModel.class);
    }

    @Step("[API] Получение клуба по id GET /clubs/{id}/")
    public ClubModel getClubById(int clubId) {
        return given(clubsRequestSpec)
                .pathParam("id", clubId)
                .when()
                .get("/clubs/{id}/")
                .then()
                .spec(getClubByIdResponseSpec)
                .extract()
                .as(ClubModel.class);
    }

    @Step("[API] PUT-обновление клуба PUT /clubs/{id}/")
    public ClubModel updateClub(String accessToken, int clubId, UpdateClubBodyModel body) {
        return given(authenticatedClubsRequestSpec(accessToken))
                .pathParam("id", clubId)
                .body(body)
                .when()
                .put("/clubs/{id}/")
                .then()
                .spec(updateClubResponseSpec)
                .extract()
                .as(ClubModel.class);
    }

    @Step("[API] PATCH-обновление клуба PATCH /clubs/{id}/")
    public ClubModel patchClub(String accessToken, int clubId, PatchClubBookTitleBodyModel body) {
        return given(authenticatedClubsRequestSpec(accessToken))
                .pathParam("id", clubId)
                .body(body)
                .when()
                .patch("/clubs/{id}/")
                .then()
                .spec(updateClubResponseSpec)
                .extract()
                .as(ClubModel.class);
    }

    @Step("[API] Удаление клуба DELETE /clubs/{id}/")
    public void deleteClub(String accessToken, int clubId) {
        given(authenticatedClubsRequestSpec(accessToken))
                .pathParam("id", clubId)
                .when()
                .delete("/clubs/{id}/")
                .then()
                .spec(deleteClubResponseSpec);
    }

    @Step("[API] Создание клуба без авторизации POST /clubs/")
    public UnauthorizedClubResponseModel createClubWithoutAuth(CreateClubBodyModel body) {
        return given(clubsRequestSpec)
                .body(body)
                .when()
                .post("/clubs/")
                .then()
                .spec(unauthorizedClubResponseSpec)
                .extract()
                .as(UnauthorizedClubResponseModel.class);
    }

    @Step("[API] PUT-обновление клуба без авторизации PUT /clubs/{id}/")
    public UnauthorizedClubResponseModel updateClubWithoutAuth(int clubId, UpdateClubBodyModel body) {
        return given(clubsRequestSpec)
                .pathParam("id", clubId)
                .body(body)
                .when()
                .put("/clubs/{id}/")
                .then()
                .spec(unauthorizedClubResponseSpec)
                .extract()
                .as(UnauthorizedClubResponseModel.class);
    }

    @Step("[API] Удаление клуба без авторизации DELETE /clubs/{id}/")
    public UnauthorizedClubResponseModel deleteClubWithoutAuth(int clubId) {
        return given(clubsRequestSpec)
                .pathParam("id", clubId)
                .when()
                .delete("/clubs/{id}/")
                .then()
                .spec(unauthorizedClubResponseSpec)
                .extract()
                .as(UnauthorizedClubResponseModel.class);
    }

    @Step("[API] Получение несуществующего клуба GET /clubs/{id}/")
    public NotFoundClubResponseModel getClubByIdNotFound(int clubId) {
        return given(clubsRequestSpec)
                .pathParam("id", clubId)
                .when()
                .get("/clubs/{id}/")
                .then()
                .spec(notFoundClubResponseSpec)
                .extract()
                .as(NotFoundClubResponseModel.class);
    }
}
