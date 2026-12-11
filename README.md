# Mini Project (Optional): Memory Game (Command Design Pattern)

- `src/`: all source code (default package, no `module-info.java`), including the JUnit 4 tests (`GameTest`, `CommandTest`)
- `lib/`: JUnit 4.13.2 + Hamcrest 1.3 jars (needed to compile the tests)
- `MemoryGame_UML.drawio`: UML diagram (open at app.diagrams.net); `MemoryGame_UML.png` is a preview
- `Report.md`: answers to the thread questions and the reflection questions
- `screenshots/`: the game running (start, numbers shown/hidden, wrong format, win, time up)
- `MemoryGame_SourceCode.zip`: the compressed source folder for Blackboard

Run in Eclipse: import the folder as a Java project, add JUnit 4 to the build path, run `PlayGame`.
Run tests: right click the test classes > Run As > JUnit Test.
Run in VS Code: open this folder; `.vscode/settings.json` already points at `lib/`, so the tests compile. Use the Testing panel to run them.

Command line:
```
javac -d bin -cp lib/junit-4.13.2.jar src/*.java
java -cp bin PlayGame
java -cp bin:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar org.junit.runner.JUnitCore GameTest CommandTest
```

How to play: click Start Game, remember the 4 numbers (shown for 5 seconds, a new set every 10 seconds), type them in the box separated by commas (for example `12,5,77,30`) and click Check Answer. Get a score of 5 within 60 seconds to win.
