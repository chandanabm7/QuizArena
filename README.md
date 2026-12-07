# 🎯 QuizArena

A Java Swing-based Quiz Application featuring four question types, a countdown timer, and a 50:50 lifeline.

## 👥 Team 2

## 📌 Features

- **Four Question Types**
  - Single-answer (radio buttons)
  - Multi-answer (checkboxes)
  - True/False (radio buttons)
  - Fill-in-the-blank (text field)
- ⏱️ Countdown timer per question
- 🃏 50:50 lifeline
- 📊 Score, accuracy, and full answer review at the end
- 💾 Saves results to file

## 🧠 OOP Concepts Used

- Abstract class `Question` + 4 concrete subclasses (inheritance & polymorphism)
- Event handling: `ActionListener`, `ItemListener`, `WindowAdapter`, `javax.swing.Timer`
- Layouts: `BorderLayout`, `GridLayout`, `FlowLayout`, `CardLayout`
- Input validation and `IOException` handling

## 🚀 How to Run

### Prerequisites
- Java JDK 8 or above

### Compile & Run

```bash
javac QuizArena.java
java QuizArena
```

## 📂 Project Structure

```
QuizArena/
├── QuizArena.java                    # Main source file
├── README.md                         # This file
├── VIVA_NOTES.md                     # Viva preparation notes
├── QuizArena_Project_Report.pdf      # Project report (PDF)
├── QuizArena_Project_Report.docx     # Project report (Word)
├── QuizArena_Viva_Questions.pdf      # Viva questions
├── QuizArena_Presentation.pptx       # Presentation slides
└── screenshots/
    ├── quiz_1_setup.png
    ├── quiz_q_McqQuestion.png
    ├── quiz_q_MultiQuestion.png
    ├── quiz_q_TrueFalseQuestion.png
    ├── quiz_q_FillBlankQuestion.png
    └── quiz_9_result.png
```

## 📸 Screenshots

### Quiz Setup
![Setup](screenshots/quiz_1_setup.png)

### MCQ Question
![MCQ](screenshots/quiz_q_McqQuestion.png)

### Multi-Answer Question
![Multi](screenshots/quiz_q_MultiQuestion.png)

### True/False Question
![TrueFalse](screenshots/quiz_q_TrueFalseQuestion.png)

### Fill in the Blank
![FillBlank](screenshots/quiz_q_FillBlankQuestion.png)

### Results Screen
![Results](screenshots/quiz_9_result.png)

## 📄 License

This project was developed as part of a Java programming course assignment.
