/*
 * Author: Nick Lohmann
 * Date: 12/2/26
 * Memory Game Project
 */

public class DecrementScoreCommand implements Command {
	private Game game;

	public DecrementScoreCommand(Game game) {
		this.game = game;
	}

	@Override
	public void execute() {
		game.decrementScore();
	}
}
