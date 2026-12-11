public class IncrementScoreCommand implements Command {
	private Game game;

	public IncrementScoreCommand(Game game) {
		this.game = game;
	}

	@Override
	public void execute() {
		game.incrementScore();
	}
}
