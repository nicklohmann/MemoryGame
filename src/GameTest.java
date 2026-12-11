import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

public class GameTest {

	private Game game;

	@Before
	public void setUp() {
		game = new Game();
	}

	@Test
	public void testNewGameIsNotStarted() {
		assertFalse(game.isStarted());
		assertEquals(0, game.getScore());
		assertEquals(0, game.getElapsedSeconds());
	}

	@Test
	public void testStartGame() {
		game.startGame();
		assertTrue("game should be started", game.isStarted());
		assertEquals(0, game.getScore());
		assertNotNull(game.getStartTime());
	}

	@Test
	public void testStartGameResetsScore() {
		game.startGame();
		game.incrementScore();
		game.incrementScore();
		game.stopGame();
		game.startGame();
		assertEquals("score should go back to 0 on a new game", 0, game.getScore());
	}

	@Test
	public void testStopGame() {
		game.startGame();
		game.stopGame();
		assertFalse(game.isStarted());
	}

	@Test
	public void testIncrementScore() {
		game.incrementScore();
		assertEquals(1, game.getScore());
	}

	@Test
	public void testDecrementScore() {
		game.decrementScore();
		assertEquals(-1, game.getScore());
	}

	@Test
	public void testGenerateNumbersInRange() {
		for (int k = 0; k < 50; k++) {
			game.generateNumbers();
			int[] numbers = game.getNumbers();
			assertEquals(4, numbers.length);
			for (int i = 0; i < numbers.length; i++) {
				assertTrue(numbers[i] >= 0 && numbers[i] < 100);
			}
		}
	}

	@Test
	public void testSetAndGetNumbers() {
		game.setNumbers(1, 22, 33, 99);
		assertArrayEquals(new int[] { 1, 22, 33, 99 }, game.getNumbers());
	}

	@Test
	public void testValidFormat() {
		assertTrue(game.isValidFormat("1,2,3,4"));
		assertTrue("spaces should be allowed", game.isValidFormat("10, 20, 30, 40"));
	}

	@Test
	public void testInvalidFormat() {
		assertFalse(game.isValidFormat(""));
		assertFalse(game.isValidFormat(null));
		assertFalse("not comma separated", game.isValidFormat("1 2 3 4"));
		assertFalse("only 3 numbers", game.isValidFormat("1,2,3"));
		assertFalse("5 numbers", game.isValidFormat("1,2,3,4,5"));
		assertFalse("letters", game.isValidFormat("a,b,c,d"));
	}

	@Test
	public void testCorrectAnswer() {
		game.setNumbers(5, 17, 42, 8);
		assertTrue(game.isCorrect("5,17,42,8"));
		assertTrue(game.isCorrect(" 5 , 17 , 42 , 8 "));
	}

	@Test
	public void testWrongAnswer() {
		game.setNumbers(5, 17, 42, 8);
		assertFalse(game.isCorrect("5,17,42,9"));
		assertFalse("wrong order", game.isCorrect("17,5,42,8"));
	}

	@Test
	public void testAnsweredFlag() {
		game.setNumbers(1, 2, 3, 4);
		assertFalse(game.isAnswered());
		game.setAnswered(true);
		assertTrue(game.isAnswered());
		game.generateNumbers();
		assertFalse("new numbers can be answered again", game.isAnswered());
	}

	@Test
	public void testElapsedSeconds() {
		game.startGame();
		game.setStartTime(LocalTime.now().minusSeconds(20));
		long seconds = game.getElapsedSeconds();
		assertTrue(seconds >= 20 && seconds <= 21);
	}

	@Test
	public void testWinWithFiveCorrectInTime() {
		game.startGame();
		for (int i = 0; i < 5; i++) {
			game.incrementScore();
		}
		assertTrue(game.hasWon());
		assertFalse(game.isTimeUp());
	}

	@Test
	public void testNotWonWithFourCorrect() {
		game.startGame();
		for (int i = 0; i < 4; i++) {
			game.incrementScore();
		}
		assertFalse(game.hasWon());
	}

	@Test
	public void testNotWonAfterSixtySeconds() {
		game.startGame();
		game.setStartTime(LocalTime.now().minusSeconds(61));
		for (int i = 0; i < 5; i++) {
			game.incrementScore();
		}
		assertFalse(game.hasWon());
		assertTrue(game.isTimeUp());
	}

	@Test
	public void testResultText() {
		game.startGame();
		game.incrementScore();
		assertEquals("Score: 1   Time: 0 s", game.getResultText());
	}
}
