package td;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import td.game.StarRating;

class StarRatingTest {

    @Test
    void oneStarForOneToNineLives() {
        for (int lives = 1; lives <= 9; lives++) assertEquals(1, StarRating.starsFor(lives), "lives " + lives);
    }

    @Test
    void twoStarsForTenToFourteenLives() {
        for (int lives = 10; lives <= 14; lives++) assertEquals(2, StarRating.starsFor(lives), "lives " + lives);
    }

    @Test
    void threeStarsForFifteenToTwentyLives() {
        for (int lives = 15; lives <= 20; lives++) assertEquals(3, StarRating.starsFor(lives), "lives " + lives);
    }

    @Test
    void noLivesMeansNoStars() {
        assertEquals(0, StarRating.starsFor(0));
    }
}
