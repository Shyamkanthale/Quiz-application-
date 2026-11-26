# Topic Quiz Application GUI (Java Swing)

## Project Overview
This is a desktop Topic Quiz Application developed using Java Swing. The player enters a name, chooses a topic, answers timed multiple-choice questions, and receives a final score with a full answer review. It demonstrates GUI programming concepts including AWT, Swing components, event handling, and layout managers.

## Features
- Four quiz topics with 8 questions each: **Java Basics**, **OOP Concepts**, **Swing & GUI**, **Data Structures**.
- Start screen with player-name validation and topic selection.
- Question order **and** answer options are shuffled on every attempt.
- 20-second countdown timer per question (turns red in the last 5 seconds); an unanswered question is recorded as "Timed out".
- Instant feedback after each answer: the correct option is highlighted green and a wrong choice red.
- Live score, progress bar and colour-coded **Answer History** table.
- Result screen with final score, percentage, performance remark and a full **Answer Review** table (your answer vs. correct answer).
- **Retry This Topic** and **Choose Another Topic** buttons.
- Success, error and confirmation messages using `JOptionPane`.

## Concepts Used
- **AWT:** `Color`, `Font`, `Dimension`, `Insets`, `CardLayout`, `BorderLayout`, `GridLayout`, `GridBagLayout`.
- **Swing:** `JFrame`, `JPanel`, `JLabel`, `JTextField`, `JComboBox`, `JButton`, `JRadioButton`, `ButtonGroup`, `JTextArea`, `JProgressBar`, `JTable`, `JScrollPane`, `JOptionPane`.
- **Event Handling:** `ActionListener` (buttons, combo box, Enter key in the name field, radio buttons) and `javax.swing.Timer` for the countdown.
- **Layout Managers:** `CardLayout` (switching between Start / Quiz / Result screens), `BorderLayout`, `GridLayout`, `GridBagLayout`, `BoxLayout`.
- **Table Model:** `DefaultTableModel` with a custom `DefaultTableCellRenderer` for the colour-coded result column.
- **OOP:** nested `Question` class (encapsulation) with a `shuffled()` method, collections (`List`, `LinkedHashMap`) for the question bank.

## Requirements
- JDK 8 or later (JDK 9+ recommended, because the question bank uses `List.of`)
- Any Java IDE (IntelliJ IDEA, Eclipse, NetBeans, or VS Code with Java extensions) or terminal

## Project Structure
```text
TopicQuizApplicationGUI/
├── TopicQuizApplicationGUI.java
├── Java_Quiz_Output.pdf
└── README.md
```

## How to Run

### Using Terminal / Command Prompt
1. Extract the ZIP file.
2. Open a terminal in the extracted `TopicQuizApplicationGUI` folder.
3. Compile the source file:
   ```bash
   javac TopicQuizApplicationGUI.java
   ```
4. Run the application:
   ```bash
   java TopicQuizApplicationGUI
   ```

### Using an IDE
1. Create or open a Java project.
2. Add `TopicQuizApplicationGUI.java` to the source folder.
3. Run the `main()` method.

## How to Use
1. Launch the application.
2. Enter your name and select a topic, then click **Start Quiz**.
3. Choose one option and click **Submit Answer** within 20 seconds.
4. Read the feedback and click **Next Question** (or **Finish Quiz** on the last one).
5. View your score and review all answers on the result screen.
6. Click **Retry This Topic** or **Choose Another Topic** to play again.

## Adding Your Own Questions
Open `loadQuestions()` in the source file and add a line such as:
```java
new Question("Your question text?", 2, "Option A", "Option B", "Correct option", "Option D")
```
The number after the question text is the **index (starting from 0)** of the correct option. Keep exactly four options per question. To add a new topic, add another `topics.put("Topic Name", List.of(...))` entry.

## Important Note
This is an educational demonstration only. It does not use a database, authenticate users, or persist scores after the application closes.
