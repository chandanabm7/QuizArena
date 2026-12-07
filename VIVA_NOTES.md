# QuizArena - Viva Notes (Team 2)

**One-line pitch:** A timed quiz on semester subjects (Java, Python, Electronics, Chemistry). It has four question types, a countdown timer per question and a one-time 50:50 lifeline. It ends with a score and a full answer review.

## How to run (IntelliJ)
New Project -> `src` -> New Java Class `QuizArena` -> paste code -> click the green Run arrow.
(If "Save my result" is ticked, a `quiz_results.txt` file is created in the project folder.)

## Assignment checklist -> where it is in the code
| Requirement | Where |
|---|---|
| Labels, text fields, buttons | `nameField`, `headerLabel`, `startBtn`, `nextBtn`, `skipBtn` |
| Combo box | `subjectBox` |
| Radio buttons | Difficulty (`rbEasy/rbMedium/rbHard`) and the answer options of single-answer and True/False questions |
| Checkboxes | `negCb`, `saveCb` and the options of multi-answer questions |
| Menus | `buildMenu()` -> Quiz, Help |
| Layout managers | `BorderLayout`, `GridLayout`, `FlowLayout`, `CardLayout` (switches setup / quiz / result screens) |
| Classes + encapsulation | `Question` has a `private` text field and getter |
| Inheritance | `McqQuestion`, `MultiQuestion`, `TrueFalseQuestion`, `FillBlankQuestion` **extend** `Question` |
| Polymorphism | `showQuestion()` calls `q.buildAnswerPanel()` and `finishQuestion()` calls `q.isCorrect()` on a `Question` reference. Each type does it its own way |
| Delegation event model | `ActionListener` (buttons, Timer), `ItemListener` (difficulty radios), `WindowAdapter` (exit confirm) |
| Input validation + exceptions | Name must match a pattern. `IOException` is handled when saving the result |
| Working build | Compiles and runs with no errors |

## How the program flows
1. **Setup screen:** the name is validated, then the questions are loaded and shuffled.
2. **Quiz screen:** `showQuestion()` asks the current question to draw its own answer panel. A `javax.swing.Timer` ticks every second to update the progress bar.
3. **Submit & Next** calls `finishQuestion()`. It marks the question as correct (+4), wrong (0 or -1) or skipped (0), writes a line in the review, and moves on. When time runs out, the current answer is submitted automatically.
4. **Result screen:** shows score, accuracy and the review. The result is optionally appended to `quiz_results.txt`.

## Marking
- Correct: **+4**
- Wrong: **0**, or **-1** if "Negative marking" is ticked
- Skipped or unanswered: **0**
- Multi-answer questions need **all** correct boxes ticked and no wrong ones.
- Example: 6 questions, 4 correct, 1 wrong with negative marking, 1 skipped = 16 - 1 = **15 / 24**.

## Likely viva questions
**Q. Why is `Question` an abstract class?**
There is no such thing as a "generic question". Every real question has a type. The abstract class lists what all questions must do (`buildAnswerPanel`, `isCorrect`, ...) and each subclass fills in the details.

**Q. Where exactly is polymorphism?**
The quiz screen holds `List<Question>`. When it calls `buildAnswerPanel()`, radio buttons appear for an MCQ, checkboxes for a multi-answer question, and a text box for a fill-in-the-blank. The screen never checks the type. This is runtime polymorphism.

**Q. How does 50:50 work?**
`Question` has `supportsFiftyFifty()` returning `false` and an empty `applyFiftyFifty()`. Only `McqQuestion` overrides them (method overriding). It disables two wrong radio buttons.

**Q. Why `javax.swing.Timer` and not `java.util.Timer`?**
The Swing Timer runs its action on the Event Dispatch Thread, so it is safe to update the progress bar and labels from it. `java.util.Timer` runs on another thread, which is not safe for Swing components.

**Q. What is `CardLayout`?**
It holds several panels in one place and shows only one at a time. We use it to switch between the setup, quiz and result screens with `cards.show(cardPanel, "quiz")`.

**Q. What is the delegation event model?**
Components do not handle their own events. They delegate them to listener objects registered with `addActionListener(...)`, and the listener's method runs when the event happens.

**Q. What is an adapter class?**
A class that gives empty bodies for all methods of a listener interface. `WindowAdapter` lets us override only `windowClosing`.

**Q. How is the input validated?**
The name must match `[A-Za-z][A-Za-z .]{1,29}`. Otherwise an error dialog appears and the quiz does not start.

**Q. How are exceptions handled?**
Saving the result uses try-with-resources around `FileWriter`. If it fails, `IOException` is caught and a warning dialog is shown instead of crashing.

**Q. Why create the questions again for every quiz?**
Each question object owns its radio buttons or text field. Creating fresh objects avoids leftover selections from a previous run (`buildBank()`).

**Q. How would you add a new question type?**
Create a new subclass of `Question` (for example a "match the following" type) and implement the abstract methods. The quiz screen needs no changes.
