# QuizMaster Offline

An offline quiz creation and management application built with Java Swing (OOP coursework project).

## Features
- Add / delete / search questions (multiple-choice and true/false)
- Generate random quizzes by topic and question count
- Take quizzes, auto-grade scores, and review incorrect answers
- Save quiz history and track average scores
- Store data in files inside the data/ directory
- No internet connection required

## OOP Principles
| Principle | Implementation in Code |
|---|---|
| Abstraction | `Question` (abstract), `Storage` (interface) |
| Inheritance | `MultipleChoiceQuestion`, `TrueFalseQuestion` extend `Question` |
| Polymorphism | `getChoices()`, `getCorrectIndex()`; `FileStorage` implements `Storage` |
| Encapsulation | `private`, fields accessed via getters |
| Exception Handling | `InvalidQuestionException` |

## Structure
```
src/com/quizmaster/
├── model/      Question, MultipleChoiceQuestion, TrueFalseQuestion, Quiz, Result
├── service/    QuestionBank, QuizService
├── storage/    Storage, FileStorage
├── exception/  InvalidQuestionException
└── ui/         Main, MainFrame, QuizFrame, QuestionManagerFrame, HistoryFrame
```



## Demo Screenshots

├── exception/  InvalidQuestionException
└── ui/         Main, MainFrame, QuizFrame, QuestionManagerFrame, HistoryFrame
How to RunEclipse: File → Import → Existing Projects into Workspace → select this folder → run Main.java.Command line (JDK 11+):javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin com.quizmaster.ui.Main
Run from the project root directory so the data/ folder is created in the right place.Demo Screenshots(Add screenshots to docs/ and embed them here)
