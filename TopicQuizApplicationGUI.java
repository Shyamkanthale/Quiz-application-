import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Topic Quiz Application GUI
 * Demonstrates Java Swing, AWT, event handling, and layout managers.
 *
 * Screens (switched with CardLayout):
 *   1. Start  - enter player name and choose a topic
 *   2. Quiz   - answer multiple-choice questions with a per-question timer
 *   3. Result - final score, grade and a full answer review
 */
public class TopicQuizApplicationGUI extends JFrame {

    // ---------- Constants ----------
    private static final String START_CARD = "START";
    private static final String QUIZ_CARD = "QUIZ";
    private static final String RESULT_CARD = "RESULT";
    private static final int SECONDS_PER_QUESTION = 20;

    private static final Color BACKGROUND = new Color(242, 246, 250);
    private static final Color NAVY = new Color(22, 54, 92);
    private static final Color BLUE = new Color(31, 111, 178);
    private static final Color GREEN = new Color(20, 130, 85);
    private static final Color RED = new Color(192, 57, 43);

    // ---------- Quiz data ----------
    /** One multiple-choice question. */
    private static class Question {
        final String text;
        final String[] options;
        final int correctIndex;

        Question(String text, int correctIndex, String... options) {
            this.text = text;
            this.correctIndex = correctIndex;
            this.options = options;
        }

        /** Returns a copy of this question with the options in random order. */
        Question shuffled() {
            List<String> list = new ArrayList<>(List.of(options));
            String correct = options[correctIndex];
            Collections.shuffle(list);
            return new Question(text, list.indexOf(correct), list.toArray(new String[0]));
        }

        String correctAnswer() {
            return options[correctIndex];
        }
    }

    private final Map<String, List<Question>> topics = new LinkedHashMap<>();

    // ---------- Quiz state ----------
    private String playerName;
    private String topicName;
    private List<Question> questions = new ArrayList<>();
    private int currentIndex;
    private int score;
    private int secondsLeft;
    private boolean answered;
    private int lockedSelection = -1;
    private final List<Object[]> reviewRows = new ArrayList<>();
    private Timer countdownTimer;

    // ---------- Components ----------
    private CardLayout cardLayout;
    private JPanel cards;

    // Start screen
    private JTextField nameField;
    private JComboBox<String> topicBox;
    private JLabel topicInfoLabel;

    // Quiz screen
    private JLabel playerLabel;
    private JLabel topicLabel;
    private JLabel scoreLabel;
    private JLabel timerLabel;
    private JLabel questionNumberLabel;
    private JProgressBar progressBar;
    private JTextArea questionArea;
    private JRadioButton[] optionButtons;
    private ButtonGroup optionGroup;
    private JLabel feedbackLabel;
    private JButton submitButton;
    private DefaultTableModel historyModel;

    // Result screen
    private JLabel resultScoreLabel;
    private JLabel resultPercentLabel;
    private JLabel resultRemarkLabel;
    private JLabel resultSummaryLabel;
    private DefaultTableModel reviewModel;

    public TopicQuizApplicationGUI() {
        loadQuestions();

        setTitle("Topic Quiz Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setMinimumSize(new Dimension(800, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(18, 18, 18, 18));
        root.setBackground(BACKGROUND);
        setContentPane(root);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setOpaque(false);
        cards.add(createStartPanel(), START_CARD);
        cards.add(createQuizPanel(), QUIZ_CARD);
        cards.add(createResultPanel(), RESULT_CARD);

        root.add(createHeader(), BorderLayout.NORTH);
        root.add(cards, BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);

        // Timer fires once per second on the Event Dispatch Thread.
        countdownTimer = new Timer(1000, e -> onTick());
        cardLayout.show(cards, START_CARD);
    }

    // =====================================================================
    //  Question bank
    // =====================================================================
    private void loadQuestions() {
        topics.put("Java Basics", List.of(
                new Question("Which keyword is used to create a new object in Java?", 1,
                        "create", "new", "object", "alloc"),
                new Question("What is the size of the int data type in Java?", 2,
                        "8 bits", "16 bits", "32 bits", "64 bits"),
                new Question("Which method is the entry point of a Java program?", 0,
                        "public static void main(String[] args)", "public void start()",
                        "static void run()", "public static int main()"),
                new Question("Which of the following is NOT a primitive data type?", 3,
                        "int", "boolean", "char", "String"),
                new Question("What is the default value of a boolean instance variable?", 1,
                        "true", "false", "null", "0"),
                new Question("Which collection does not allow duplicate elements?", 2,
                        "ArrayList", "LinkedList", "HashSet", "Vector"),
                new Question("Which keyword prevents a class from being inherited?", 0,
                        "final", "static", "abstract", "private"),
                new Question("Which package contains the Scanner class?", 3,
                        "java.io", "java.lang", "java.awt", "java.util")));

        topics.put("OOP Concepts", List.of(
                new Question("Wrapping data and methods together into a single unit is called:", 2,
                        "Inheritance", "Polymorphism", "Encapsulation", "Abstraction"),
                new Question("Defining several methods with the same name but different parameters is:", 1,
                        "Method overriding", "Method overloading", "Method hiding", "Method chaining"),
                new Question("Which keyword is used to inherit a class in Java?", 0,
                        "extends", "implements", "inherits", "super"),
                new Question("An abstract class cannot be:", 3,
                        "Extended", "Given constructors", "Given abstract methods", "Instantiated"),
                new Question("A subclass providing its own version of a superclass method is called:", 2,
                        "Overloading", "Encapsulation", "Overriding", "Shadowing"),
                new Question("Which keyword is used by a class to adopt an interface?", 1,
                        "extends", "implements", "interface", "uses"),
                new Question("Which access modifier allows access only within the same class?", 3,
                        "public", "protected", "default", "private"),
                new Question("A constructor in Java:", 0,
                        "Has the same name as the class and no return type",
                        "Must return an int", "Can only be static", "Cannot take parameters")));

        topics.put("Swing & GUI", List.of(
                new Question("Which class represents a top-level window in Swing?", 2,
                        "JPanel", "JLabel", "JFrame", "JButton"),
                new Question("What is the default layout manager of a JPanel?", 0,
                        "FlowLayout", "BorderLayout", "GridLayout", "CardLayout"),
                new Question("What is the default layout manager of a JFrame's content pane?", 1,
                        "FlowLayout", "BorderLayout", "GridBagLayout", "BoxLayout"),
                new Question("Which interface handles button click events?", 3,
                        "MouseListener", "KeyListener", "WindowListener", "ActionListener"),
                new Question("Which component allows multi-line text input?", 2,
                        "JTextField", "JLabel", "JTextArea", "JComboBox"),
                new Question("Which method makes a JFrame appear on screen?", 0,
                        "setVisible(true)", "show(false)", "display()", "open()"),
                new Question("Which class makes sure only one JRadioButton is selected at a time?", 1,
                        "RadioManager", "ButtonGroup", "JPanel", "ItemGroup"),
                new Question("Which class is used to show simple message dialogs?", 3,
                        "JDialogBox", "JMessage", "JWindow", "JOptionPane")));

        topics.put("Data Structures", List.of(
                new Question("Which data structure follows the LIFO principle?", 1,
                        "Queue", "Stack", "Array", "Graph"),
                new Question("Which data structure follows the FIFO principle?", 0,
                        "Queue", "Stack", "Tree", "Heap"),
                new Question("What is the time complexity of binary search?", 2,
                        "O(n)", "O(1)", "O(log n)", "O(n log n)"),
                new Question("Which structure stores each element with a pointer to the next one?", 3,
                        "Array", "Stack", "Hash table", "Linked list"),
                new Question("Which traversal of a binary search tree gives sorted order?", 1,
                        "Preorder", "Inorder", "Postorder", "Level order"),
                new Question("Which technique is commonly used to handle hash collisions?", 0,
                        "Chaining", "Recursion", "Sorting", "Rotation"),
                new Question("Which of the following is a non-linear data structure?", 2,
                        "Array", "Queue", "Tree", "Stack"),
                new Question("What is the worst-case time complexity of bubble sort?", 3,
                        "O(n)", "O(log n)", "O(n log n)", "O(n²)")));
    }

    // =====================================================================
    //  Shared pieces: header, footer, helpers
    // =====================================================================
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("TOPIC QUIZ");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitle = new JLabel("Learn • Practise • Improve");
        subtitle.setForeground(new Color(215, 228, 242));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(Box.createVerticalStrut(4));
        text.add(subtitle);

        header.add(text, BorderLayout.WEST);
        return header;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel note = new JLabel("Demo application — scores are kept only while the program is running.");
        note.setForeground(new Color(105, 116, 128));
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> confirmExit());
        footer.add(note, BorderLayout.CENTER);
        footer.add(exitButton, BorderLayout.EAST);
        return footer;
    }

    private JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 231, 238)),
                new EmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        label.setForeground(new Color(35, 52, 71));
        return label;
    }

    private JLabel infoLabel(String heading, String value) {
        return infoLabel(heading, value, "#243447");
    }

    private JLabel infoLabel(String heading, String value, String colour) {
        return new JLabel("<html><div style='font-size:10px;color:#5f6c7a;font-weight:bold;'>"
                + heading + "</div><div style='font-size:16px;color:" + colour + ";margin-top:8px;'>"
                + value + "</div></html>");
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        // BasicButtonUI makes the custom colours show up on every look and feel
        // (the Windows look and feel otherwise ignores the background colour).
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFocusPainted(false);
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBorder(new EmptyBorder(11, 12, 11, 12));
        button.setOpaque(true);
        button.setBorderPainted(false);
        return button;
    }

    private void addFormLabel(JPanel form, GridBagConstraints gbc, int row, String label) {
        gbc.gridx = 0;
        gbc.gridy = row * 2;
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        fieldLabel.setForeground(new Color(65, 78, 92));
        form.add(fieldLabel, gbc);
    }

    private void addFormComponent(JPanel form, GridBagConstraints gbc, int row, JComponent component) {
        gbc.gridx = 0;
        gbc.gridy = row * 2 + 1;
        component.setFont(new Font("SansSerif", Font.PLAIN, 14));
        component.setPreferredSize(new Dimension(180, 34));
        form.add(component, gbc);
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 11));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.setFillsViewportHeight(true);
        return table;
    }

    /** Colours the "Result" column green / red / grey. */
    private void colourResultColumn(JTable table, int column) {
        table.getColumnModel().getColumn(column).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
                String v = String.valueOf(value);
                if (!sel) {
                    c.setForeground("Correct".equals(v) ? GREEN : "Wrong".equals(v) ? RED : Color.GRAY);
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });
    }

    private void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // =====================================================================
    //  Screen 1: Start
    // =====================================================================
    private JPanel createStartPanel() {
        JPanel wrapper = new JPanel(new GridLayout(1, 2, 15, 0));
        wrapper.setOpaque(false);

        // ----- Left: player + topic form -----
        JPanel formCard = cardPanel();
        formCard.setLayout(new BorderLayout(10, 12));
        formCard.add(sectionTitle("Start a Quiz"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 2, 7, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        addFormLabel(form, gbc, 0, "Your Name");
        nameField = new JTextField();
        addFormComponent(form, gbc, 0, nameField);

        addFormLabel(form, gbc, 1, "Select Topic");
        topicBox = new JComboBox<>(topics.keySet().toArray(new String[0]));
        topicBox.addActionListener(e -> updateTopicInfo());
        addFormComponent(form, gbc, 1, topicBox);

        JButton startButton = primaryButton("Start Quiz");
        startButton.addActionListener(e -> startQuiz());
        nameField.addActionListener(e -> startQuiz()); // Enter key starts the quiz

        JPanel content = new JPanel(new BorderLayout(8, 12));
        content.setOpaque(false);
        content.add(form, BorderLayout.CENTER);
        content.add(startButton, BorderLayout.SOUTH);
        formCard.add(content, BorderLayout.CENTER);

        // ----- Right: rules -----
        JPanel rulesCard = cardPanel();
        rulesCard.setLayout(new BorderLayout(8, 12));
        rulesCard.add(sectionTitle("How the Quiz Works"), BorderLayout.NORTH);

        topicInfoLabel = new JLabel();
        topicInfoLabel.setVerticalAlignment(SwingConstants.TOP);
        rulesCard.add(topicInfoLabel, BorderLayout.CENTER);
        updateTopicInfo();

        wrapper.add(formCard);
        wrapper.add(rulesCard);
        return wrapper;
    }

    private void updateTopicInfo() {
        String topic = (String) topicBox.getSelectedItem();
        int count = topic == null ? 0 : topics.get(topic).size();
        topicInfoLabel.setText("<html><div style='font-size:12px;color:#243447;'>"
                + "<p><b>Topic:</b> " + topic + " (" + count + " questions)</p>"
                + "<ul style='margin-left:14px;'>"
                + "<li style='margin-top:8px;'>Each question has four options.</li>"
                + "<li style='margin-top:8px;'>You get <b>" + SECONDS_PER_QUESTION
                + " seconds</b> per question.</li>"
                + "<li style='margin-top:8px;'>Choose an option and press <b>Submit Answer</b>.</li>"
                + "<li style='margin-top:8px;'>1 mark for every correct answer, no negative marking.</li>"
                + "<li style='margin-top:8px;'>Questions and options are shuffled every attempt.</li>"
                + "<li style='margin-top:8px;'>A full review is shown at the end.</li>"
                + "</ul></div></html>");
    }

    // =====================================================================
    //  Screen 2: Quiz
    // =====================================================================
    private JPanel createQuizPanel() {
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);

        // ----- Info card -----
        JPanel info = cardPanel();
        info.setLayout(new GridLayout(1, 4, 10, 5));
        playerLabel = infoLabel("PLAYER", "-");
        topicLabel = infoLabel("TOPIC", "-");
        scoreLabel = infoLabel("SCORE", "0", "#148255");
        timerLabel = infoLabel("TIME LEFT", SECONDS_PER_QUESTION + "s");
        info.add(playerLabel);
        info.add(topicLabel);
        info.add(scoreLabel);
        info.add(timerLabel);
        center.add(info, BorderLayout.NORTH);

        // ----- Lower: question + history -----
        JPanel lower = new JPanel(new GridLayout(1, 2, 15, 0));
        lower.setOpaque(false);
        lower.add(createQuestionCard());
        lower.add(createHistoryCard());
        center.add(lower, BorderLayout.CENTER);
        return center;
    }

    private JPanel createQuestionCard() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(10, 12));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        questionNumberLabel = sectionTitle("Question 1");
        progressBar = new JProgressBar(0, 1);
        progressBar.setForeground(BLUE);
        progressBar.setPreferredSize(new Dimension(100, 8));
        top.add(questionNumberLabel, BorderLayout.NORTH);
        top.add(progressBar, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);

        // Question text + radio buttons
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        questionArea = new JTextArea(3, 20);
        questionArea.setEditable(false);
        questionArea.setFocusable(false);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setOpaque(false);
        questionArea.setFont(new Font("SansSerif", Font.BOLD, 15));
        questionArea.setForeground(new Color(35, 52, 71));
        questionArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(questionArea);
        body.add(Box.createVerticalStrut(10));

        optionGroup = new ButtonGroup();
        optionButtons = new JRadioButton[4];
        for (int i = 0; i < optionButtons.length; i++) {
            JRadioButton rb = new JRadioButton();
            rb.setOpaque(false);
            rb.setFocusPainted(false);
            rb.setFont(new Font("SansSerif", Font.PLAIN, 14));
            rb.setAlignmentX(Component.LEFT_ALIGNMENT);
            // Once a question is answered, clicking another option must not change the choice.
            rb.addActionListener(e -> {
                if (answered) {
                    if (lockedSelection >= 0) {
                        optionButtons[lockedSelection].setSelected(true);
                    } else {
                        optionGroup.clearSelection();
                    }
                }
            });
            optionGroup.add(rb);
            optionButtons[i] = rb;
            body.add(rb);
            body.add(Box.createVerticalStrut(8));
        }
        panel.add(body, BorderLayout.CENTER);

        // Feedback + button
        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        submitButton = primaryButton("Submit Answer");
        submitButton.addActionListener(e -> onSubmitOrNext());

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(feedbackLabel, BorderLayout.NORTH);
        bottom.add(submitButton, BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createHistoryCard() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(8, 12));
        panel.add(sectionTitle("Answer History"), BorderLayout.NORTH);

        historyModel = new DefaultTableModel(new String[]{"#", "Question", "Your Answer", "Result"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = createTable(historyModel);
        setColumnWidths(table, 28, 190, 110, 60);
        colourResultColumn(table, 3);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // =====================================================================
    //  Screen 3: Result
    // =====================================================================
    private JPanel createResultPanel() {
        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);

        // ----- Summary card -----
        JPanel summary = cardPanel();
        summary.setLayout(new GridLayout(1, 3, 10, 5));
        resultSummaryLabel = infoLabel("PLAYER / TOPIC", "-");

        resultScoreLabel = new JLabel();
        resultPercentLabel = new JLabel();
        resultRemarkLabel = new JLabel();

        JPanel scorePanel = new JPanel();
        scorePanel.setOpaque(false);
        scorePanel.setLayout(new BoxLayout(scorePanel, BoxLayout.Y_AXIS));
        JLabel caption = new JLabel("FINAL SCORE");
        caption.setForeground(new Color(95, 108, 122));
        caption.setFont(new Font("SansSerif", Font.BOLD, 11));
        resultScoreLabel.setForeground(GREEN);
        resultScoreLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        scorePanel.add(caption);
        scorePanel.add(Box.createVerticalStrut(8));
        scorePanel.add(resultScoreLabel);

        JPanel remarkPanel = new JPanel();
        remarkPanel.setOpaque(false);
        remarkPanel.setLayout(new BoxLayout(remarkPanel, BoxLayout.Y_AXIS));
        JLabel remarkCaption = new JLabel("PERFORMANCE");
        remarkCaption.setForeground(new Color(95, 108, 122));
        remarkCaption.setFont(new Font("SansSerif", Font.BOLD, 11));
        resultPercentLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        resultPercentLabel.setForeground(new Color(36, 52, 71));
        resultRemarkLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        resultRemarkLabel.setForeground(new Color(65, 78, 92));
        remarkPanel.add(remarkCaption);
        remarkPanel.add(Box.createVerticalStrut(8));
        remarkPanel.add(resultPercentLabel);
        remarkPanel.add(Box.createVerticalStrut(2));
        remarkPanel.add(resultRemarkLabel);

        summary.add(resultSummaryLabel);
        summary.add(scorePanel);
        summary.add(remarkPanel);
        center.add(summary, BorderLayout.NORTH);

        // ----- Review table -----
        JPanel review = cardPanel();
        review.setLayout(new BorderLayout(8, 12));
        review.add(sectionTitle("Answer Review"), BorderLayout.NORTH);

        reviewModel = new DefaultTableModel(
                new String[]{"#", "Question", "Your Answer", "Correct Answer", "Result"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = createTable(reviewModel);
        setColumnWidths(table, 28, 300, 150, 150, 60);
        colourResultColumn(table, 4);
        review.add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- Buttons -----
        JButton retryButton = primaryButton("Retry This Topic");
        retryButton.addActionListener(e -> startQuiz(playerName, topicName));
        JButton newTopicButton = primaryButton("Choose Another Topic");
        newTopicButton.addActionListener(e -> showStartScreen());
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(retryButton);
        buttons.add(newTopicButton);
        review.add(buttons, BorderLayout.SOUTH);

        center.add(review, BorderLayout.CENTER);
        return center;
    }

    // =====================================================================
    //  Quiz logic and event handling
    // =====================================================================
    /** Called by the Start button (and Enter key in the name field). */
    private void startQuiz() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Please enter your name.");
            nameField.requestFocus();
            return;
        }
        if (name.length() > 25) {
            showError("Name must be 25 characters or fewer.");
            nameField.requestFocus();
            return;
        }
        startQuiz(name, (String) topicBox.getSelectedItem());
    }

    private void startQuiz(String name, String topic) {
        playerName = name;
        topicName = topic;

        // Shuffle both the question order and each question's options.
        List<Question> shuffledQuestions = new ArrayList<>(topics.get(topic));
        Collections.shuffle(shuffledQuestions);
        questions = new ArrayList<>();
        for (Question q : shuffledQuestions) {
            questions.add(q.shuffled());
        }

        currentIndex = 0;
        score = 0;
        reviewRows.clear();
        historyModel.setRowCount(0);
        reviewModel.setRowCount(0);

        playerLabel.setText(infoLabel("PLAYER", escape(playerName)).getText());
        topicLabel.setText(infoLabel("TOPIC", topicName).getText());
        updateScore();
        progressBar.setMaximum(questions.size());

        cardLayout.show(cards, QUIZ_CARD);
        loadQuestion();
    }

    private void loadQuestion() {
        Question q = questions.get(currentIndex);
        questionNumberLabel.setText("Question " + (currentIndex + 1) + " of " + questions.size());
        progressBar.setValue(currentIndex);
        questionArea.setText(q.text);

        optionGroup.clearSelection();
        lockedSelection = -1;
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setText(q.options[i]);
            optionButtons[i].setEnabled(true);
            optionButtons[i].setForeground(Color.BLACK);
        }

        feedbackLabel.setText(" ");
        submitButton.setText("Submit Answer");
        answered = false;

        secondsLeft = SECONDS_PER_QUESTION;
        updateTimerLabel();
        countdownTimer.restart();
    }

    /** One button, two jobs: submit the answer first, then move to the next question. */
    private void onSubmitOrNext() {
        if (!answered) {
            int selected = getSelectedIndex();
            if (selected < 0) {
                showError("Please select an answer before submitting.");
                return;
            }
            evaluateAnswer(selected);
        } else {
            currentIndex++;
            if (currentIndex >= questions.size()) {
                showResult();
            } else {
                loadQuestion();
            }
        }
    }

    private int getSelectedIndex() {
        for (int i = 0; i < optionButtons.length; i++) {
            if (optionButtons[i].isSelected()) {
                return i;
            }
        }
        return -1;
    }

    /** Evaluates the chosen option. {@code selected == -1} means the time ran out. */
    private void evaluateAnswer(int selected) {
        countdownTimer.stop();
        answered = true;

        Question q = questions.get(currentIndex);
        boolean correct = selected == q.correctIndex;
        String yourAnswer = selected < 0 ? "(No answer)" : q.options[selected];
        String result = selected < 0 ? "Timed out" : correct ? "Correct" : "Wrong";

        if (correct) {
            score++;
            feedbackLabel.setText("✔ Correct!");
            feedbackLabel.setForeground(GREEN);
        } else {
            String prefix = selected < 0 ? "⏱ Time's up! " : "✖ Wrong. ";
            feedbackLabel.setText("<html>" + prefix + "Correct answer: " + escape(q.correctAnswer()) + "</html>");
            feedbackLabel.setForeground(RED);
        }

        // Options stay enabled (so the green/red colours remain visible) but are locked.
        lockedSelection = selected;
        optionButtons[q.correctIndex].setForeground(GREEN);
        if (selected >= 0 && !correct) {
            optionButtons[selected].setForeground(RED);
        }

        historyModel.insertRow(0, new Object[]{currentIndex + 1, q.text, yourAnswer, result});
        reviewRows.add(new Object[]{currentIndex + 1, q.text, yourAnswer, q.correctAnswer(), result});

        updateScore();
        progressBar.setValue(currentIndex + 1);
        boolean last = currentIndex == questions.size() - 1;
        submitButton.setText(last ? "Finish Quiz" : "Next Question");
    }

    /** Timer callback - runs every second. */
    private void onTick() {
        secondsLeft--;
        updateTimerLabel();
        if (secondsLeft <= 0) {
            evaluateAnswer(-1);
        }
    }

    private void updateTimerLabel() {
        String colour = secondsLeft <= 5 ? "#c0392b" : "#243447";
        timerLabel.setText(infoLabel("TIME LEFT", Math.max(secondsLeft, 0) + "s", colour).getText());
    }

    private void updateScore() {
        scoreLabel.setText(infoLabel("SCORE", score + " / " + questions.size(), "#148255").getText());
    }

    private void showResult() {
        countdownTimer.stop();
        int total = questions.size();
        int percent = Math.round(score * 100f / total);

        resultSummaryLabel.setText(infoLabel("PLAYER / TOPIC", escape(playerName) + " • " + topicName).getText());
        resultScoreLabel.setText(score + " / " + total);
        resultPercentLabel.setText(percent + "%");
        resultRemarkLabel.setText(remarkFor(percent));

        reviewModel.setRowCount(0);
        for (Object[] row : reviewRows) {
            reviewModel.addRow(row);
        }

        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        JOptionPane.showMessageDialog(this,
                "Quiz completed, " + playerName + "!\nTopic: " + topicName
                        + "\nScore: " + score + " / " + total + " (" + percent + "%)\nFinished at: " + time,
                "Quiz Finished", JOptionPane.INFORMATION_MESSAGE);
        cardLayout.show(cards, RESULT_CARD);
    }

    private String remarkFor(int percent) {
        if (percent == 100) return "Perfect score! Outstanding.";
        if (percent >= 75) return "Excellent work!";
        if (percent >= 50) return "Good effort - keep practising.";
        return "Needs improvement - try again.";
    }

    private void showStartScreen() {
        countdownTimer.stop();
        cardLayout.show(cards, START_CARD);
        nameField.requestFocus();
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit the quiz?",
                "Exit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Escapes text that is placed inside HTML labels. */
    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Use the default Swing look and feel if system look and feel is unavailable.
            }
            new TopicQuizApplicationGUI().setVisible(true);
        });
    }
}
