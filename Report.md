# Mini Project (Optional) Report: Memory Game with the Command Design Pattern

## How my program is organized

- `Command` is the command interface with one method, `execute()`.
- `StartGameCommand` / `StopGameCommand` (command 1: start and stop the game) and `IncrementScoreCommand` / `DecrementScoreCommand` (command 2: increment and decrement the score) are the concrete commands.
- `Game` is the receiver. It knows how to actually start/stop the game, change the score, make the random numbers, check the answer and work out the time.
- `GameInvoker` is the invoker (like the Switch / RemoteControl in the lecture). It has `setCommand()` and `pressButton()`.
- `DesignWindow` is the GUI from the starter code and is the client. The button listeners only pick a command and call `invoker.pressButton()`.
- `PlayGame` has the main method from the starter code.

Screenshots of the game running are in the `screenshots` folder.

## Thread questions

**a. How many threads does this code have? Name the threads. Which thread starts execution first?**

The code uses 3 threads:

1. **main** thread: runs `PlayGame.main()` and creates the `DesignWindow`.
2. **AWT-EventQueue-0** (the Event Dispatch Thread): Swing makes this thread. It runs all the `actionPerformed()` methods when the Start, Stop and Check Answer buttons are clicked.
3. **"Memory Game"** thread: the thread we create with `t = new Thread(this, "Memory Game")`. It runs `run()`, which shows the 4 random numbers for 5 seconds, hides them for 5 seconds, and repeats every 10 seconds.

The **main** thread starts first, because the JVM always starts by calling `main()`. The main thread then creates the window (and Swing starts the Event Dispatch Thread). The "Memory Game" thread only starts when the player clicks Start Game (`t.start()`). The main thread actually finishes right after the window is made, but the program keeps running because the Event Dispatch Thread is still alive.

(The JVM also has some background threads like the garbage collector, Finalizer, Reference Handler and AWT-Shutdown, but we did not write any code for them.)

**b. Which interface does this code use to create the thread? Does it mandate any method to be implemented, if yes, name the method?**

It uses the **`Runnable`** interface (`public class DesignWindow implements Runnable`). Yes, `Runnable` makes us implement one method: **`public void run()`**. The code that the thread runs goes inside `run()`. We pass `this` (the `DesignWindow` object) to `new Thread(this, "Memory Game")` and calling `t.start()` makes the new thread call `run()`.

**c. In reference to the thread state diagram, explain how the threads in this code are executing in an interleaved fashion.**

States: Created → Ready → Running → Finished, and Running → Waiting/Paused → back to Ready.

- **Created:** when Start Game is clicked, `new Thread(this, "Memory Game")` creates the thread object. It is not running yet.
- **Ready:** `t.start()` puts it in the Ready state. It is waiting for the scheduler to give it the CPU.
- **Running:** the scheduler picks it and it runs `run()`: it makes 4 random numbers and puts them in the labels.
- **Waiting/Paused:** it calls `Thread.sleep(1000)`, so it goes to Waiting for 1 second. When the sleep is over it goes back to **Ready** and then **Running** again. This happens 10 times per set of numbers (5 seconds shown, 5 seconds blank).
- **Finished:** when the player clicks Stop Game (`t.interrupt()` wakes it up with an `InterruptedException`), when the player wins, or when the 60 seconds are up, `run()` returns and the thread is Finished. A finished thread cannot be started again, so Start Game makes a new thread every time.

Interleaving: while the "Memory Game" thread is in Waiting (sleeping), the **Event Dispatch Thread** gets to run. When the player types numbers and clicks Check Answer, the Event Dispatch Thread goes from Waiting (waiting for an event) to Ready to Running, checks the answer, updates the score with the increment/decrement command, and goes back to waiting for the next click. So the two threads take turns on the CPU: the number thread runs for a very short time every second, and the button thread runs whenever the user clicks. That is why the numbers keep changing on the screen while the player can still type and click buttons at the same time. The **main** thread goes Created → Ready → Running → Finished right at the beginning.

**d. Can we determine the order of thread execution? Why or why not?**

No. The order is decided by the **thread scheduler** (of the JVM and the operating system), not by our code. We only know that a thread can run after `start()` is called; we do not know exactly when it gets the CPU or for how long. `Thread.sleep(1000)` means "at least 1 second", not exactly 1 second. Also the Event Dispatch Thread runs whenever the user clicks, and we cannot know when the user will click. Running the program two times can give a different order. The only thing we know for sure is that `main` starts first.

## Answer the following

a. **Did you enjoy the assignment?** Yes. It was fun to make an actual game with a window instead of only printing to the console.

b. **Difficulty level (1-5):** 4. The Command pattern part was OK after the smart home and music player examples, but the threads were harder, especially stopping the thread and starting a new game again.

c. **Are you able to understand how threads and command design pattern work?** Yes for the command design pattern, somewhat for threads.

d. **Specific challenges:**
- At first I got an `IllegalThreadStateException` when I clicked Start Game a second time, because a thread can only be started once. I fixed it by making a new `Thread` each time the game starts.
- Clicking Stop Game did not stop the numbers right away because the thread was sleeping. Using `t.interrupt()` and catching `InterruptedException` fixed that.
- With the starter code a player could click Check Answer 5 times on the same numbers and win, so I added a check so the same numbers can only be scored once.
- Testing: the GUI is hard to test, so I moved all the logic (score, checking the answer, time) into the `Game` class so I could test it with JUnit.
- The FlowLayout put things on different rows depending on the window size, so I used a 5-row GridLayout with a panel for each row to make it look like the picture.

e. **Were the class resources sufficient?** Yes. The Lecture 18 Command pattern slides (Smart Home and Music Player examples), the starter code comments, the Unit Testing study guide and the Exceptions notes were enough.

**External references:** Lecture 18 Command Design Pattern slides; Java documentation for `java.time.Duration` and `java.lang.Thread` (docs.oracle.com).
