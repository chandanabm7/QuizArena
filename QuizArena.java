import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * QuizArena - Quiz Application with four question types, a countdown timer and
 * a 50:50 lifeline. Java Swing mini application.
 *
 * WHAT IT DOES
 *   Enter your name, choose a subject and difficulty, then answer timed questions.
 *   Question types: single-answer (radio buttons), multi-answer (check boxes),
 *   True/False (radio buttons) and fill-in-the-blank (text field).
 *   At the end you get a score, accuracy and a full answer review.
 *
 * OOP  : abstract class Question + 4 subclasses. Each subclass builds its own
 *        answer panel and checks its own answer (inheritance + polymorphism).
 * EVENTS: ActionListener, ItemListener, WindowAdapter, javax.swing.Timer
 * LAYOUT: BorderLayout, GridLayout, FlowLayout, CardLayout
 * ERRORS: input validation for the name + IOException handling when saving results
 */
public class QuizArena extends JFrame {

    static final int MARKS = 4, NEGATIVE = 1;

    // =====================================================================
    // 1. QUESTION CLASSES  (inheritance + polymorphism)
    //    The quiz screen only ever talks to "Question". It never needs to
    //    know whether it is showing radio buttons, check boxes or a text box.
    // =====================================================================
    static abstract class Question {
        private final String text;                       // private = encapsulation
        Question(String text) { this.text = text; }
        String getText() { return text; }

        abstract String typeName();                      // e.g. "Single answer"
        abstract JPanel buildAnswerPanel();              // draws its own answer controls
        abstract boolean isAnswered();                   // did the user choose something?
        abstract boolean isCorrect();                    // checks its own answer
        abstract String correctAnswerText();
        abstract String givenAnswerText();

        boolean supportsFiftyFifty() { return false; }   // only single-answer questions override these
        void applyFiftyFifty() { }
    }

    /** One correct option out of four - radio buttons. */
    static class McqQuestion extends Question {
        private final String[] options;
        private final int correct;
        private JRadioButton[] radios;
        private ButtonGroup group;

        McqQuestion(String text, int correct, String... options) {
            super(text);
            this.correct = correct;
            this.options = options;
        }
        String typeName() { return "Single answer"; }
        JPanel buildAnswerPanel() {
            JPanel p = new JPanel(new GridLayout(0, 1, 6, 6));
            group = new ButtonGroup();
            radios = new JRadioButton[options.length];
            for (int i = 0; i < options.length; i++) {
                radios[i] = new JRadioButton(options[i]);
                radios[i].setFont(radios[i].getFont().deriveFont(Font.PLAIN, 15f));
                group.add(radios[i]);
                p.add(radios[i]);
            }
            return p;
        }
        private int selectedIndex() {
            for (int i = 0; i < radios.length; i++) if (radios[i].isSelected()) return i;
            return -1;
        }
        boolean isAnswered() { return selectedIndex() >= 0; }
        boolean isCorrect() { return selectedIndex() == correct; }
        String correctAnswerText() { return options[correct]; }
        String givenAnswerText() { int i = selectedIndex(); return i < 0 ? "(no answer)" : options[i]; }

        @Override boolean supportsFiftyFifty() { return true; }
        @Override void applyFiftyFifty() {               // disable two wrong options
            List<Integer> wrong = new ArrayList<Integer>();
            for (int i = 0; i < options.length; i++) if (i != correct) wrong.add(i);
            Collections.shuffle(wrong);
            for (int k = 0; k < 2; k++) {
                radios[wrong.get(k)].setEnabled(false);
                if (radios[wrong.get(k)].isSelected()) group.clearSelection();
            }
        }
    }

    /** Several correct options - check boxes. All correct ones (and only those) must be ticked. */
    static class MultiQuestion extends Question {
        private final String[] options;
        private final boolean[] isRight;
        private JCheckBox[] boxes;

        MultiQuestion(String text, int[] correct, String... options) {
            super(text);
            this.options = options;
            this.isRight = new boolean[options.length];
            for (int c : correct) isRight[c] = true;
        }
        String typeName() { return "Select ALL correct"; }
        JPanel buildAnswerPanel() {
            JPanel p = new JPanel(new GridLayout(0, 1, 6, 6));
            boxes = new JCheckBox[options.length];
            for (int i = 0; i < options.length; i++) {
                boxes[i] = new JCheckBox(options[i]);
                boxes[i].setFont(boxes[i].getFont().deriveFont(Font.PLAIN, 15f));
                p.add(boxes[i]);
            }
            return p;
        }
        boolean isAnswered() { for (JCheckBox b : boxes) if (b.isSelected()) return true; return false; }
        boolean isCorrect() {
            for (int i = 0; i < boxes.length; i++) if (boxes[i].isSelected() != isRight[i]) return false;
            return true;
        }
        String correctAnswerText() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < options.length; i++) if (isRight[i]) { if (sb.length() > 0) sb.append(", "); sb.append(options[i]); }
            return sb.toString();
        }
        String givenAnswerText() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < boxes.length; i++) if (boxes[i].isSelected()) { if (sb.length() > 0) sb.append(", "); sb.append(options[i]); }
            return sb.length() == 0 ? "(no answer)" : sb.toString();
        }
    }

    /** True / False - two radio buttons. */
    static class TrueFalseQuestion extends Question {
        private final boolean answer;
        private JRadioButton rbTrue, rbFalse;

        TrueFalseQuestion(String text, boolean answer) { super(text); this.answer = answer; }
        String typeName() { return "True / False"; }
        JPanel buildAnswerPanel() {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
            rbTrue = new JRadioButton("True");
            rbFalse = new JRadioButton("False");
            rbTrue.setFont(rbTrue.getFont().deriveFont(Font.PLAIN, 15f));
            rbFalse.setFont(rbFalse.getFont().deriveFont(Font.PLAIN, 15f));
            ButtonGroup g = new ButtonGroup();
            g.add(rbTrue); g.add(rbFalse);
            p.add(rbTrue); p.add(rbFalse);
            return p;
        }
        boolean isAnswered() { return rbTrue.isSelected() || rbFalse.isSelected(); }
        boolean isCorrect() { return rbTrue.isSelected() == answer && isAnswered(); }
        String correctAnswerText() { return answer ? "True" : "False"; }
        String givenAnswerText() { return !isAnswered() ? "(no answer)" : rbTrue.isSelected() ? "True" : "False"; }
    }

    /** Type the answer - text field, not case-sensitive. */
    static class FillBlankQuestion extends Question {
        private final String answer;
        private JTextField field;

        FillBlankQuestion(String text, String answer) { super(text); this.answer = answer; }
        String typeName() { return "Fill in the blank"; }
        JPanel buildAnswerPanel() {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            field = new JTextField(18);
            field.setFont(field.getFont().deriveFont(Font.PLAIN, 16f));
            p.add(new JLabel("Your answer:"));
            p.add(field);
            return p;
        }
        boolean isAnswered() { return !field.getText().trim().isEmpty(); }
        boolean isCorrect() { return field.getText().trim().equalsIgnoreCase(answer); }
        String correctAnswerText() { return answer; }
        String givenAnswerText() { return isAnswered() ? field.getText().trim() : "(no answer)"; }
    }

    // =====================================================================
    // 2. QUESTION BANK  (fresh question objects every time a quiz starts)
    // =====================================================================
    static Map<String, List<Question>> buildBank() {
        Map<String, List<Question>> m = new LinkedHashMap<String, List<Question>>();

        List<Question> java = new ArrayList<Question>();
        java.add(new McqQuestion("Which keyword is used to inherit a class in Java?", 1, "implements", "extends", "inherits", "super"));
        java.add(new McqQuestion("What is the size of an int in Java?", 2, "8 bits", "16 bits", "32 bits", "64 bits"));
        java.add(new McqQuestion("Which listener handles a JButton click?", 1, "ItemListener", "ActionListener", "KeyListener", "WindowListener"));
        java.add(new MultiQuestion("Select ALL valid Swing/AWT layout managers:", new int[]{0, 1, 3},
            "FlowLayout", "BorderLayout", "StackLayout", "GridLayout"));
        java.add(new TrueFalseQuestion("Java supports multiple inheritance of classes.", false));
        java.add(new FillBlankQuestion("The entry-point method of a Java program is called ____ (one word).", "main"));
        m.put("Java", java);

        List<Question> py = new ArrayList<Question>();
        py.add(new McqQuestion("Which of these is a mutable data type in Python?", 2, "tuple", "str", "list", "int"));
        py.add(new McqQuestion("What does type(3/2) give in Python 3?", 1, "<class 'int'>", "<class 'float'>", "<class 'double'>", "<class 'str'>"));
        py.add(new McqQuestion("Which keyword defines a function in Python?", 2, "func", "define", "def", "function"));
        py.add(new MultiQuestion("Select ALL loop statements that exist in Python:", new int[]{0, 1},
            "for", "while", "foreach", "do-while"));
        py.add(new TrueFalseQuestion("In Python, indentation is part of the syntax.", true));
        py.add(new FillBlankQuestion("The built-in function that returns the length of a list is ____ (one word).", "len"));
        m.put("Python", py);

        List<Question> ec = new ArrayList<Question>();
        ec.add(new McqQuestion("A diode allows current to flow mainly in:", 1, "both directions", "one direction", "no direction", "alternate directions"));
        ec.add(new McqQuestion("Ohm's law is:", 1, "V = I / R", "V = I x R", "I = V x R", "R = V x I"));
        ec.add(new McqQuestion("The unit of capacitance is:", 2, "Henry", "Ohm", "Farad", "Tesla"));
        ec.add(new MultiQuestion("Select ALL semiconductor devices:", new int[]{0, 1, 2},
            "Diode", "Transistor", "LED", "Resistor"));
        ec.add(new TrueFalseQuestion("An LED is a type of diode.", true));
        ec.add(new FillBlankQuestion("AM stands for Amplitude ____ (one word).", "modulation"));
        m.put("Electronics", ec);

        List<Question> ch = new ArrayList<Question>();
        ch.add(new McqQuestion("The pH of a neutral solution at 25 C is:", 1, "0", "7", "14", "1"));
        ch.add(new McqQuestion("Which gas is mainly responsible for the greenhouse effect?", 2, "O2", "N2", "CO2", "Ar"));
        ch.add(new McqQuestion("Hardness of water is mainly due to the salts of:", 1, "Na and K", "Ca and Mg", "Fe and Cu", "Zn and Al"));
        ch.add(new MultiQuestion("Select ALL noble gases:", new int[]{0, 1, 3},
            "Helium", "Neon", "Nitrogen", "Argon"));
        ch.add(new TrueFalseQuestion("Corrosion of iron is an electrochemical process.", true));
        ch.add(new FillBlankQuestion("The chemical formula of common salt is ____.", "NaCl"));
        m.put("Chemistry", ch);

        return m;
    }

    static final String MIXED = "Mixed (10 random)";

    // =====================================================================
    // 3. GUI COMPONENTS
    // =====================================================================
    // --- setup screen ---
    private final JTextField nameField = new JTextField(16);
    private final JComboBox<String> subjectBox = new JComboBox<String>(
        new String[]{"Java", "Python", "Electronics", "Chemistry", MIXED});
    private final JRadioButton rbEasy = new JRadioButton("Easy (30 s)");
    private final JRadioButton rbMedium = new JRadioButton("Medium (20 s)", true);
    private final JRadioButton rbHard = new JRadioButton("Hard (10 s)");
    private final JCheckBox negCb = new JCheckBox("Negative marking (-1 for a wrong answer)");
    private final JCheckBox saveCb = new JCheckBox("Save my result to quiz_results.txt", true);
    private final JButton startBtn = new JButton("Start Quiz");
    // --- quiz screen ---
    private final JLabel headerLabel = new JLabel(" ");
    private final JLabel scoreLabel = new JLabel("Score: 0");
    private final JLabel timeLabel = new JLabel("0 s");
    private final JProgressBar timerBar = new JProgressBar();
    private final JTextArea questionArea = new JTextArea(3, 40);
    private final JPanel answerHolder = new JPanel(new BorderLayout());
    private final JButton lifelineBtn = new JButton("50:50 lifeline");
    private final JButton skipBtn = new JButton("Skip");
    private final JButton nextBtn = new JButton("Submit & Next");
    // --- result screen ---
    private final JLabel resultTitle = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel resultSummary = new JLabel(" ", SwingConstants.CENTER);
    private final JTextArea reviewArea = new JTextArea();
    private final JButton againBtn = new JButton("Play again");
    private final JButton exitBtn = new JButton("Exit");

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);

    // =====================================================================
    // 4. QUIZ STATE
    // =====================================================================
    private List<Question> questions = new ArrayList<Question>();
    private int index, score, correct, wrong, skipped, remaining, perQuestion;
    private boolean negative, lifelineUsed, running;
    private String playerName = "", subject = "";
    private StringBuilder review = new StringBuilder();
    private final Timer timer;

    public QuizArena() {
        super("QuizArena");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel banner = new JLabel("  QuizArena  -  Test yourself on your semester subjects", SwingConstants.LEFT);
        banner.setOpaque(true);
        banner.setBackground(new Color(0x1A237E));
        banner.setForeground(Color.WHITE);
        banner.setFont(banner.getFont().deriveFont(Font.BOLD, 18f));
        banner.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(banner, BorderLayout.NORTH);

        cardPanel.add(buildSetupCard(), "setup");
        cardPanel.add(buildQuizCard(), "quiz");
        cardPanel.add(buildResultCard(), "result");
        add(cardPanel, BorderLayout.CENTER);
        setJMenuBar(buildMenu());

        timer = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                remaining--;
                updateTimerUi();
                if (remaining <= 0) finishQuestion(false);        // time over: submit whatever is selected
            }
        });

        wireEvents();
        pack();
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------------
    // building the three screens
    // ---------------------------------------------------------------------
    private JComponent buildSetupCard() {
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbEasy); bg.add(rbMedium); bg.add(rbHard);
        JPanel diff = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));            // FlowLayout
        diff.add(rbEasy); diff.add(rbMedium); diff.add(rbHard);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 14));                      // GridLayout
        form.setBorder(new TitledBorder("Start a new quiz"));
        form.add(new JLabel("Your name"));       form.add(nameField);
        form.add(new JLabel("Subject"));         form.add(subjectBox);
        form.add(new JLabel("Difficulty"));      form.add(diff);
        form.add(new JLabel("Options"));         form.add(negCb);
        form.add(new JLabel(""));                form.add(saveCb);

        startBtn.setFont(startBtn.getFont().deriveFont(Font.BOLD, 16f));
        JLabel rules = new JLabel("<html><small>+4 marks for a correct answer. One 50:50 lifeline per quiz "
            + "(single-answer questions only).<br>When the timer ends, your current answer is submitted automatically."
            + "</small></html>");
        rules.setBorder(new EmptyBorder(6, 4, 6, 4));

        JPanel box = new JPanel(new BorderLayout(0, 10));
        box.add(form, BorderLayout.NORTH);
        box.add(rules, BorderLayout.CENTER);
        box.add(startBtn, BorderLayout.SOUTH);
        box.setPreferredSize(new Dimension(560, 340));

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 24));
        wrapper.add(box);
        return wrapper;
    }

    private JComponent buildQuizCard() {
        headerLabel.setFont(headerLabel.getFont().deriveFont(Font.BOLD, 14f));
        scoreLabel.setFont(scoreLabel.getFont().deriveFont(Font.BOLD, 14f));
        timeLabel.setFont(timeLabel.getFont().deriveFont(Font.BOLD, 14f));
        timeLabel.setPreferredSize(new Dimension(50, 20));

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        JPanel line1 = new JPanel(new BorderLayout());
        line1.add(headerLabel, BorderLayout.WEST);
        line1.add(scoreLabel, BorderLayout.EAST);
        JPanel line2 = new JPanel(new BorderLayout(6, 0));
        line2.add(new JLabel("Time left"), BorderLayout.WEST);
        line2.add(timerBar, BorderLayout.CENTER);
        line2.add(timeLabel, BorderLayout.EAST);
        top.add(line1);
        top.add(line2);

        questionArea.setEditable(false);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setOpaque(false);
        questionArea.setFont(questionArea.getFont().deriveFont(Font.BOLD, 19f));

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.add(questionArea, BorderLayout.NORTH);
        center.add(answerHolder, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttons.add(lifelineBtn);
        buttons.add(skipBtn);
        nextBtn.setFont(nextBtn.getFont().deriveFont(Font.BOLD, 14f));
        buttons.add(nextBtn);

        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBorder(new EmptyBorder(12, 16, 10, 16));
        p.add(top, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        p.add(buttons, BorderLayout.SOUTH);
        return p;
    }

    private JComponent buildResultCard() {
        resultTitle.setFont(resultTitle.getFont().deriveFont(Font.BOLD, 24f));
        resultSummary.setFont(resultSummary.getFont().deriveFont(Font.PLAIN, 15f));
        JPanel head = new JPanel(new GridLayout(2, 1, 0, 4));
        head.add(resultTitle);
        head.add(resultSummary);

        reviewArea.setEditable(false);
        reviewArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane sp = new JScrollPane(reviewArea);
        sp.setBorder(new TitledBorder("Answer review"));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        buttons.add(againBtn);
        buttons.add(exitBtn);

        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(12, 16, 10, 16));
        p.add(head, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        p.add(buttons, BorderLayout.SOUTH);
        return p;
    }

    private JMenuBar buildMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu quiz = new JMenu("Quiz");
        quiz.setMnemonic('Q');
        JMenuItem newQuiz = new JMenuItem("New quiz");
        newQuiz.addActionListener(e -> backToSetup());
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> confirmExit());
        quiz.add(newQuiz); quiz.addSeparator(); quiz.add(exit);

        JMenu help = new JMenu("Help");
        help.setMnemonic('H');
        JMenuItem rules = new JMenuItem("Rules");
        rules.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "+4 marks for every correct answer.\n"
          + "Wrong answer: 0 marks, or -1 if negative marking is ON.\n"
          + "Skipped / unanswered: 0 marks.\n"
          + "Multi-answer questions need ALL correct boxes ticked and no wrong ones.\n"
          + "50:50 can be used once per quiz and removes two wrong options.\n"
          + "Difficulty only changes the time per question.",
            "Rules", JOptionPane.INFORMATION_MESSAGE));
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "QuizArena - Java Swing mini application", "About", JOptionPane.INFORMATION_MESSAGE));
        help.add(rules); help.add(about);

        bar.add(quiz); bar.add(help);
        return bar;
    }

    // =====================================================================
    // 5. EVENT HANDLING
    // =====================================================================
    private void wireEvents() {
        startBtn.addActionListener(e -> startQuiz());
        nameField.addActionListener(e -> startQuiz());                 // Enter key in the name box
        nextBtn.addActionListener(e -> finishQuestion(false));
        skipBtn.addActionListener(e -> finishQuestion(true));
        lifelineBtn.addActionListener(e -> useLifeline());
        againBtn.addActionListener(e -> backToSetup());
        exitBtn.addActionListener(e -> confirmExit());

        // ItemListener: show the matching time when difficulty changes
        ItemListener diffListener = new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED) startBtn.setText("Start Quiz (" + secondsForDifficulty() + " s per question)");
            }
        };
        rbEasy.addItemListener(diffListener);
        rbMedium.addItemListener(diffListener);
        rbHard.addItemListener(diffListener);

        // Adapter class: only windowClosing is overridden
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { confirmExit(); }
        });
    }

    private int secondsForDifficulty() { return rbEasy.isSelected() ? 30 : rbHard.isSelected() ? 10 : 20; }

    private void confirmExit() {
        int r = JOptionPane.showConfirmDialog(this, "Exit QuizArena?", "Exit", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) System.exit(0);
    }

    private void backToSetup() {
        if (running) {
            int r = JOptionPane.showConfirmDialog(this, "Abandon the current quiz?", "New quiz", JOptionPane.YES_NO_OPTION);
            if (r != JOptionPane.YES_OPTION) return;
        }
        timer.stop();
        running = false;
        cards.show(cardPanel, "setup");
    }

    // =====================================================================
    // 6. QUIZ FLOW
    // =====================================================================
    private void startQuiz() {
        // ---- input validation ----
        String name = nameField.getText().trim();
        if (!name.matches("[A-Za-z][A-Za-z .]{1,29}")) {
            JOptionPane.showMessageDialog(this, "Please enter your name (2-30 letters, spaces and dots allowed).",
                "Invalid name", JOptionPane.ERROR_MESSAGE);
            nameField.requestFocusInWindow();
            return;
        }
        playerName = name;
        subject = (String) subjectBox.getSelectedItem();
        perQuestion = secondsForDifficulty();
        negative = negCb.isSelected();

        Map<String, List<Question>> bank = buildBank();
        questions = new ArrayList<Question>();
        if (subject.equals(MIXED)) {
            List<Question> all = new ArrayList<Question>();
            for (List<Question> list : bank.values()) all.addAll(list);
            Collections.shuffle(all);
            questions.addAll(all.subList(0, 10));
        } else {
            questions.addAll(bank.get(subject));
            Collections.shuffle(questions);
        }

        index = 0; score = 0; correct = 0; wrong = 0; skipped = 0;
        lifelineUsed = false;
        review = new StringBuilder();
        running = true;
        cards.show(cardPanel, "quiz");
        showQuestion();
    }

    private void showQuestion() {
        Question q = questions.get(index);
        headerLabel.setText(String.format("Question %d of %d   |   %s   |   %s",
            index + 1, questions.size(), q.typeName(), subject));
        scoreLabel.setText("Score: " + score);
        questionArea.setText(q.getText());

        answerHolder.removeAll();
        answerHolder.add(q.buildAnswerPanel(), BorderLayout.NORTH);   // polymorphism: works for every question type
        answerHolder.revalidate();
        answerHolder.repaint();

        lifelineBtn.setEnabled(q.supportsFiftyFifty() && !lifelineUsed);
        nextBtn.setText(index == questions.size() - 1 ? "Submit & Finish" : "Submit & Next");

        remaining = perQuestion;
        timerBar.setMaximum(perQuestion);
        updateTimerUi();
        timer.restart();
    }

    private void updateTimerUi() {
        timerBar.setValue(Math.max(0, remaining));
        timeLabel.setText(Math.max(0, remaining) + " s");
        timerBar.setForeground(remaining <= 5 ? new Color(0xD32F2F) : new Color(0x388E3C));
    }

    private void useLifeline() {
        questions.get(index).applyFiftyFifty();      // each question type decides what 50:50 means
        lifelineUsed = true;
        lifelineBtn.setEnabled(false);
    }

    /** Marks the current question, stores it in the review and moves on. */
    private void finishQuestion(boolean forceSkip) {
        timer.stop();
        Question q = questions.get(index);
        String mark, given;
        if (forceSkip || !q.isAnswered()) {
            skipped++;
            mark = "SKIPPED (0)";
            given = "(skipped)";
        } else if (q.isCorrect()) {
            correct++;
            score += MARKS;
            mark = "CORRECT (+" + MARKS + ")";
            given = q.givenAnswerText();
        } else {
            wrong++;
            if (negative) score -= NEGATIVE;
            mark = negative ? "WRONG (-" + NEGATIVE + ")" : "WRONG (0)";
            given = q.givenAnswerText();
        }
        review.append(String.format("Q%d  %s\n    %s\n    Your answer : %s\n    Correct     : %s\n\n",
            index + 1, mark, q.getText(), given, q.correctAnswerText()));

        index++;
        if (index < questions.size()) showQuestion();
        else showResult();
    }

    private void showResult() {
        running = false;
        int total = questions.size();
        int max = total * MARKS;
        int accuracy = Math.round(correct * 100f / total);
        String verdict = accuracy >= 80 ? "Excellent" : accuracy >= 50 ? "Good effort" : "Keep practising";
        resultTitle.setText(verdict + ", " + playerName + "!");
        resultSummary.setText(String.format("Score %d / %d     Correct %d     Wrong %d     Skipped %d     Accuracy %d%%",
            score, max, correct, wrong, skipped, accuracy));
        reviewArea.setText(review.toString());
        reviewArea.setCaretPosition(0);
        cards.show(cardPanel, "result");
        if (saveCb.isSelected()) saveResult(max);
    }

    private void saveResult(int max) {
        String line = String.format("%s | %s | %s | %d/%d | correct %d, wrong %d, skipped %d",
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
            playerName, subject, score, max, correct, wrong, skipped);
        try (FileWriter w = new FileWriter("quiz_results.txt", true)) {   // true = append
            w.write(line + System.lineSeparator());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the result: " + ex.getMessage(),
                "Save error", JOptionPane.WARNING_MESSAGE);
        }
    }

    // =====================================================================
    // 7. MAIN
    // =====================================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
                catch (Exception ignored) { }
                new QuizArena().setVisible(true);
            }
        });
    }
}
