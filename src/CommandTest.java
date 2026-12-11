/*
 * Author: Nick Lohmann
 * Date: 12/2/26
 * Memory Game Project
 */

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

// Tests for the 4 concrete commands and the invoker
public class CommandTest {

	private Game game;
	private GameInvoker invoker;

	@Before
	public void setUp() {
		game = new Game();
		invoker = new GameInvoker();
	}

	@Test
	public void testStartGameCommand() {
		Command start = new StartGameCommand(game);
		start.execute();
		assertTrue(game.isStarted());
	}

	@Test
	public void testStopGameCommand() {
		game.startGame();
		Command stop = new StopGameCommand(game);
		stop.execute();
		assertFalse(game.isStarted());
	}

	@Test
	public void testIncrementScoreCommand() {
		Command increment = new IncrementScoreCommand(game);
		increment.execute();
		increment.execute();
		assertEquals(2, game.getScore());
	}

	@Test
	public void testDecrementScoreCommand() {
		Command decrement = new DecrementScoreCommand(game);
		decrement.execute();
		assertEquals(-1, game.getScore());
	}

	@Test
	public void testInvokerSetCommand() {
		Command start = new StartGameCommand(game);
		invoker.setCommand(start);
		assertSame(start, invoker.getCommand());
	}

	@Test
	public void testInvokerRunsCommands() {
		invoker.setCommand(new StartGameCommand(game));
		invoker.pressButton();
		assertTrue(game.isStarted());

		invoker.setCommand(new IncrementScoreCommand(game));
		invoker.pressButton();
		invoker.pressButton();
		invoker.setCommand(new DecrementScoreCommand(game));
		invoker.pressButton();
		assertEquals(1, game.getScore());

		invoker.setCommand(new StopGameCommand(game));
		invoker.pressButton();
		assertFalse(game.isStarted());
	}

	@Test(expected = IllegalStateException.class)
	public void testInvokerWithoutCommand() {
		invoker.pressButton();
	}
}
