public class GameInvoker {
	private Command command;

	public void setCommand(Command command) {
		this.command = command;
	}

	public Command getCommand() {
		return command;
	}

	public void pressButton() {
		if (command == null) {
			throw new IllegalStateException("No command has been set");
		}
		command.execute();
	}
}
