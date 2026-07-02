package tests;

import models.clubs.ClubModel;
import models.clubs.ClubReviewModel;
import models.clubs.ClubsListResponseModel;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class ClubsTests extends TestBase {

    @Test
    public void getClubsListTest() {
        ClubsListResponseModel clubsResponse = step(
                "Получение списка клубов и проверка ответа (200)", () ->
                        apiClient.clubs.getClubs()
        );

        step("Проверка структуры пагинированного ответа", () -> {
            assertThat(clubsResponse.count()).isGreaterThan(0);
            assertThat(clubsResponse.results()).isNotEmpty();
            assertThat(clubsResponse.next()).contains("/api/v1/clubs/?page=2");
            assertThat(clubsResponse.previous()).isNull();
        });

        ClubModel firstClub = clubsResponse.results().get(0);

        step("Проверка данных первого клуба в списке", () -> {
            assertThat(firstClub.id()).isEqualTo(TestData.KNOWN_CLUB_ID);
            assertThat(firstClub.bookTitle()).isEqualTo(TestData.KNOWN_CLUB_BOOK_TITLE);
            assertThat(firstClub.bookAuthors()).isEqualTo(TestData.KNOWN_CLUB_BOOK_AUTHORS);
            assertThat(firstClub.publicationYear()).isEqualTo(TestData.KNOWN_CLUB_PUBLICATION_YEAR);
            assertThat(firstClub.owner()).isPositive();
            assertThat(firstClub.members()).isNotEmpty();
            assertThat(firstClub.telegramChatLink()).startsWith("https://t.me/");
            assertThat(firstClub.created()).isNotBlank();
        });
    }

    @Test
    public void getClubsPaginationTest() {
        ClubsListResponseModel firstPageResponse = step(
                "Получение первой страницы списка клубов", () ->
                        apiClient.clubs.getClubs()
        );

        ClubsListResponseModel secondPageResponse = step(
                "Получение второй страницы списка клубов и проверка ответа (200)", () ->
                        apiClient.clubs.getClubsByPage(2)
        );

        step("Проверка пагинации", () -> {
            assertThat(secondPageResponse.previous()).contains("/api/v1/clubs/");
            assertThat(secondPageResponse.results()).isNotEmpty();
            assertThat(secondPageResponse.count()).isEqualTo(firstPageResponse.count());
            assertThat(secondPageResponse.results().get(0).id())
                    .isNotEqualTo(firstPageResponse.results().get(0).id());
        });
    }

    @Test
    public void getClubWithReviewsTest() {
        ClubsListResponseModel clubsResponse = step(
                "Получение списка клубов", () ->
                        apiClient.clubs.getClubs()
        );

        ClubModel clubWithReviews = clubsResponse.results().stream()
                .filter(club -> !club.reviews().isEmpty())
                .findFirst()
                .orElseThrow(() -> new AssertionError("В списке нет клуба с отзывами"));

        step("Проверка структуры отзыва в клубе", () -> {
            ClubReviewModel review = clubWithReviews.reviews().get(0);

            assertThat(review.id()).isPositive();
            assertThat(review.club()).isEqualTo(clubWithReviews.id());
            assertThat(review.user().id()).isPositive();
            assertThat(review.user().username()).isNotBlank();
            assertThat(review.review()).isNotBlank();
            assertThat(review.assessment()).isBetween(1, 5);
            assertThat(review.readPages()).isGreaterThanOrEqualTo(0);
            assertThat(review.created()).isNotBlank();
        });
    }
}
