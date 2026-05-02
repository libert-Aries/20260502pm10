import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

public class TypingGUI extends JFrame implements TypingPractice.PracticeCallback {
    private static final String UI_FONT_NAME = "Microsoft YaHei";
    private static final String MONO_FONT_NAME = "Consolas";
    
    private TypingPractice practice;

    private JTextPane textPane;
    private JTextField inputField;
    private JLabel timerLabel;
    private JLabel speedLabel;
    private JLabel wpmLabel;
    private JLabel accuracyLabel;
    private JLabel errorsLabel;

    private JButton startButton;
    private JButton pauseButton;
    private JButton stopButton;
    private JButton newTextButton;

    private JComboBox<String> difficultyCombo;
    private JComboBox<String> durationCombo;
    private JComboBox<String> textTypeCombo;
    private JButton importTextButton;

    private Style defaultStyle;
    private Style correctStyle;
    private Style errorStyle;
    private Style pendingStyle;

    private String currentText;
    private List<Integer> currentErrors;
    
    private Font uiFontPlain12;
    private Font uiFontBold12;
    private Font uiFontBold14;
    private Font uiFontBold16;
    private Font uiFontBold24;
    private Font monoFontPlain13;
    private Font monoFontPlain18;

    public TypingGUI() {
        initFonts();
        
        practice = new TypingPractice();
        practice.setCallback(this);

        setTitle("打字练习软件");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 750);
        setLocationRelativeTo(null);
        setResizable(true);

        initStyles();
        initComponents();
        initLayout();
        initListeners();

        practice.generateNewText();
    }
    
    private void initFonts() {
        uiFontPlain12 = new Font(UI_FONT_NAME, Font.PLAIN, 12);
        uiFontBold12 = new Font(UI_FONT_NAME, Font.BOLD, 12);
        uiFontBold14 = new Font(UI_FONT_NAME, Font.BOLD, 14);
        uiFontBold16 = new Font(UI_FONT_NAME, Font.BOLD, 16);
        uiFontBold24 = new Font(UI_FONT_NAME, Font.BOLD, 24);
        monoFontPlain13 = new Font(MONO_FONT_NAME, Font.PLAIN, 13);
        monoFontPlain18 = new Font(MONO_FONT_NAME, Font.PLAIN, 18);
    }

    private void initStyles() {
        StyleContext sc = new StyleContext();
        defaultStyle = sc.addStyle("default", null);
        StyleConstants.setFontFamily(defaultStyle, MONO_FONT_NAME);
        StyleConstants.setFontSize(defaultStyle, 18);
        StyleConstants.setForeground(defaultStyle, Color.GRAY);

        correctStyle = sc.addStyle("correct", null);
        StyleConstants.setFontFamily(correctStyle, MONO_FONT_NAME);
        StyleConstants.setFontSize(correctStyle, 18);
        StyleConstants.setForeground(correctStyle, new Color(0, 150, 0));
        StyleConstants.setBackground(correctStyle, new Color(230, 255, 230));

        errorStyle = sc.addStyle("error", null);
        StyleConstants.setFontFamily(errorStyle, MONO_FONT_NAME);
        StyleConstants.setFontSize(errorStyle, 18);
        StyleConstants.setForeground(errorStyle, Color.WHITE);
        StyleConstants.setBackground(errorStyle, new Color(220, 50, 50));

        pendingStyle = sc.addStyle("pending", null);
        StyleConstants.setFontFamily(pendingStyle, MONO_FONT_NAME);
        StyleConstants.setFontSize(pendingStyle, 18);
        StyleConstants.setForeground(pendingStyle, Color.BLACK);
        StyleConstants.setBackground(pendingStyle, new Color(255, 255, 200));
    }

    private void initComponents() {
        textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setFont(monoFontPlain18);
        textPane.setMargin(new Insets(10, 10, 10, 10));
        textPane.setFocusable(false);

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "练习文本",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                uiFontBold12
        ));

        inputField = new JTextField();
        inputField.setFont(monoFontPlain18);
        inputField.setEnabled(false);
        inputField.setToolTipText("在此输入文本");

        timerLabel = new JLabel("时间: 01:00", JLabel.CENTER);
        timerLabel.setFont(uiFontBold24);
        timerLabel.setForeground(new Color(70, 130, 180));

        speedLabel = new JLabel("速度: 0 字/分");
        speedLabel.setFont(uiFontBold16);

        wpmLabel = new JLabel("WPM: 0");
        wpmLabel.setFont(uiFontBold16);
        wpmLabel.setForeground(new Color(138, 43, 226));

        accuracyLabel = new JLabel("正确率: 100%");
        accuracyLabel.setFont(uiFontBold16);

        errorsLabel = new JLabel("错误: 0");
        errorsLabel.setFont(uiFontBold16);

        startButton = new JButton("开始练习");
        startButton.setFont(uiFontBold14);
        startButton.setBackground(new Color(50, 205, 50));
        startButton.setForeground(Color.WHITE);

        pauseButton = new JButton("暂停");
        pauseButton.setFont(uiFontBold14);
        pauseButton.setEnabled(false);

        stopButton = new JButton("停止");
        stopButton.setFont(uiFontBold14);
        stopButton.setEnabled(false);

        newTextButton = new JButton("换一段文本");
        newTextButton.setFont(uiFontBold14);

        String[] difficulties = {"简单", "中等", "困难"};
        difficultyCombo = new JComboBox<>(difficulties);
        difficultyCombo.setFont(uiFontPlain12);

        String[] durations = {"30秒", "1分钟", "3分钟", "5分钟", "10分钟"};
        durationCombo = new JComboBox<>(durations);
        durationCombo.setFont(uiFontPlain12);
        durationCombo.setSelectedIndex(1);

        String[] textTypes = {"单词", "句子", "代码", "数字符号", "自定义文本"};
        textTypeCombo = new JComboBox<>(textTypes);
        textTypeCombo.setFont(uiFontPlain12);

        importTextButton = new JButton("导入自定义文本");
        importTextButton.setFont(uiFontPlain12);
    }

    private void initLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        JPanel settingsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        settingsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "设置",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                uiFontBold12
        ));

        JPanel diffPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel diffLabel = new JLabel("难度:");
        diffLabel.setFont(uiFontPlain12);
        diffPanel.add(diffLabel);
        diffPanel.add(difficultyCombo);
        settingsPanel.add(diffPanel);

        JPanel durationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel durLabel = new JLabel("时长:");
        durLabel.setFont(uiFontPlain12);
        durationPanel.add(durLabel);
        durationPanel.add(durationCombo);
        settingsPanel.add(durationPanel);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel typeLabel = new JLabel("文本类型:");
        typeLabel.setFont(uiFontPlain12);
        typePanel.add(typeLabel);
        typePanel.add(textTypeCombo);
        settingsPanel.add(typePanel);

        JPanel importPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        importPanel.add(importTextButton);
        settingsPanel.add(importPanel);

        topPanel.add(settingsPanel, BorderLayout.NORTH);
        topPanel.add(timerLabel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        JPanel textPanel = new JPanel(new BorderLayout(5, 5));
        textPanel.add(new JScrollPane(textPane), BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "输入区域",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                uiFontBold12
        ));
        inputPanel.add(inputField, BorderLayout.CENTER);

        textPanel.add(inputPanel, BorderLayout.SOUTH);
        centerPanel.add(textPanel, BorderLayout.CENTER);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "实时统计",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                uiFontBold12
        ));

        JPanel speedPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        speedPanel.add(speedLabel);
        statsPanel.add(speedPanel);

        JPanel wpmPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wpmPanel.add(wpmLabel);
        statsPanel.add(wpmPanel);

        JPanel accPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        accPanel.add(accuracyLabel);
        statsPanel.add(accPanel);

        JPanel errPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        errPanel.add(errorsLabel);
        statsPanel.add(errPanel);

        centerPanel.add(statsPanel, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                "控制",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                uiFontBold12
        ));

        bottomPanel.add(startButton);
        bottomPanel.add(pauseButton);
        bottomPanel.add(stopButton);
        bottomPanel.add(newTextButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void initListeners() {
        startButton.addActionListener(e -> startPractice());
        pauseButton.addActionListener(e -> togglePause());
        stopButton.addActionListener(e -> stopPractice());
        newTextButton.addActionListener(e -> generateNewText());

        difficultyCombo.addActionListener(e -> updateSettings());
        durationCombo.addActionListener(e -> updateSettings());
        textTypeCombo.addActionListener(e -> updateSettings());
        importTextButton.addActionListener(e -> importCustomText());

        inputField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void handleInputChange() {
                String text = inputField.getText();
                practice.handleUserInput(text);
                updateTextDisplay();
            }
            
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                handleInputChange();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                handleInputChange();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                handleInputChange();
            }
        });
    }

    private void startPractice() {
        updateSettings();
        practice.startPractice();
    }

    private void togglePause() {
        if (practice.isPaused()) {
            practice.resumePractice();
        } else {
            practice.pausePractice();
        }
    }

    private void stopPractice() {
        practice.stopPractice();
    }

    private void generateNewText() {
        updateSettings();
        practice.generateNewText();
    }

    private void updateSettings() {
        String diffStr = (String) difficultyCombo.getSelectedItem();
        switch (diffStr) {
            case "简单":
                practice.setDifficulty(TextUtil.Difficulty.EASY);
                break;
            case "中等":
                practice.setDifficulty(TextUtil.Difficulty.MEDIUM);
                break;
            case "困难":
                practice.setDifficulty(TextUtil.Difficulty.HARD);
                break;
        }

        String durationStr = (String) durationCombo.getSelectedItem();
        switch (durationStr) {
            case "30秒":
                practice.setPracticeDuration(30);
                break;
            case "1分钟":
                practice.setPracticeDuration(60);
                break;
            case "3分钟":
                practice.setPracticeDuration(180);
                break;
            case "5分钟":
                practice.setPracticeDuration(300);
                break;
            case "10分钟":
                practice.setPracticeDuration(600);
                break;
        }

        String typeStr = (String) textTypeCombo.getSelectedItem();
        switch (typeStr) {
            case "单词":
                practice.setTextType(TextUtil.TextType.WORDS);
                break;
            case "句子":
                practice.setTextType(TextUtil.TextType.SENTENCES);
                break;
            case "代码":
                practice.setTextType(TextUtil.TextType.CODE);
                break;
            case "数字符号":
                practice.setTextType(TextUtil.TextType.NUMBERS);
                break;
            case "自定义文本":
                practice.setTextType(TextUtil.TextType.CUSTOM);
                break;
        }
    }

    private void importCustomText() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "文本文件 (*.txt)", "txt"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            boolean success = practice.getTextUtil().loadCustomTextFromFile(selectedFile);
            if (success) {
                textTypeCombo.setSelectedItem("自定义文本");
                practice.setTextType(TextUtil.TextType.CUSTOM);
                practice.generateNewText();
                JOptionPane.showMessageDialog(this, "文本导入成功!", "成功",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "文本导入失败!", "错误",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void updateTextDisplay() {
        if (currentText == null) return;

        String input = inputField.getText();
        StyledDocument doc = textPane.getStyledDocument();

        try {
            doc.remove(0, doc.getLength());

            for (int i = 0; i < currentText.length(); i++) {
                char c = currentText.charAt(i);
                Style style;

                if (i < input.length()) {
                    if (currentErrors != null && currentErrors.contains(i)) {
                        style = errorStyle;
                    } else {
                        style = correctStyle;
                    }
                } else if (i == input.length()) {
                    style = pendingStyle;
                } else {
                    style = defaultStyle;
                }

                doc.insertString(doc.getLength(), String.valueOf(c), style);
            }
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onTextGenerated(String text) {
        currentText = text;
        currentErrors = null;
        inputField.setText("");
        updateTextDisplay();
    }

    @Override
    public void onInputUpdate(List<Integer> errorPositions) {
        currentErrors = errorPositions;
        updateTextDisplay();
    }

    @Override
    public void onTimerUpdate(int remainingSeconds) {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        String timeStr = String.format("时间: %02d:%02d", minutes, seconds);
        timerLabel.setText(timeStr);

        if (remainingSeconds <= 10) {
            timerLabel.setForeground(Color.RED);
        } else {
            timerLabel.setForeground(new Color(70, 130, 180));
        }
    }

    @Override
    public void onPracticeStart() {
        startButton.setEnabled(false);
        pauseButton.setEnabled(true);
        pauseButton.setText("暂停");
        stopButton.setEnabled(true);
        newTextButton.setEnabled(false);
        difficultyCombo.setEnabled(false);
        durationCombo.setEnabled(false);
        textTypeCombo.setEnabled(false);
        importTextButton.setEnabled(false);

        inputField.setEnabled(true);
        inputField.setText("");
        inputField.requestFocusInWindow();

        timerLabel.setForeground(new Color(70, 130, 180));
    }

    @Override
    public void onPracticePause() {
        pauseButton.setText("继续");
        inputField.setEnabled(false);
    }

    @Override
    public void onPracticeResume() {
        pauseButton.setText("暂停");
        inputField.setEnabled(true);
        inputField.requestFocusInWindow();
    }

    @Override
    public void onPracticeFinish(Score score, int rank, int wpm) {
        startButton.setEnabled(true);
        pauseButton.setEnabled(false);
        pauseButton.setText("暂停");
        stopButton.setEnabled(false);
        newTextButton.setEnabled(true);
        difficultyCombo.setEnabled(true);
        durationCombo.setEnabled(true);
        textTypeCombo.setEnabled(true);
        importTextButton.setEnabled(true);

        inputField.setEnabled(false);

        showResultDialog(score, rank, wpm);
    }

    private String mapDifficultyToEnglish(String chineseDifficulty) {
        switch (chineseDifficulty) {
            case "简单":
                return "EASY";
            case "中等":
                return "MEDIUM";
            case "困难":
                return "HARD";
            default:
                return chineseDifficulty;
        }
    }

    private String mapDifficultyToChinese(String englishDifficulty) {
        if (englishDifficulty == null) return "未知";
        switch (englishDifficulty.toUpperCase()) {
            case "EASY":
                return "简单";
            case "MEDIUM":
                return "中等";
            case "HARD":
                return "困难";
            default:
                return englishDifficulty;
        }
    }

    private void showResultDialog(Score score, int rank, int wpm) {
        ScoreManager sm = practice.getScoreManager();
        String currentDifficulty = score.getDifficulty();
        
        List<Score> topAllScores = sm.getTopScores(10);
        List<Score> topSameDifficultyScores = sm.getTopScoresByDifficulty(10, currentDifficulty);
        
        int totalAll = sm.getTotalSessions();
        int totalSameDiff = sm.getTotalSessionsByDifficulty(currentDifficulty);

        StringBuilder message = new StringBuilder();
        message.append("===== 本次成绩 =====\n");
        message.append(String.format("速度: %d 字/分钟\n", score.getSpeed()));
        message.append(String.format("WPM: %d (每分钟单词数, 约5字符=1词)\n", wpm));
        message.append(String.format("正确率: %.1f%%\n", score.getAccuracy() * 100));
        message.append(String.format("练习时长: %d 秒\n", score.getDuration()));
        message.append(String.format("难度: %s\n", mapDifficultyToChinese(score.getDifficulty())));
        message.append(String.format("同难度历史排名: 第 %d 名 (共 %d 条记录)\n", rank, totalSameDiff));
        message.append(String.format("全局历史排名: 第 %d 名 (共 %d 条记录)\n\n", 
                sm.getRank(score), totalAll));

        message.append("===== 同难度历史最佳 TOP 10 =====\n");
        if (topSameDifficultyScores.isEmpty()) {
            message.append("  (暂无同难度历史记录)\n");
        } else {
            for (int i = 0; i < topSameDifficultyScores.size(); i++) {
                Score s = topSameDifficultyScores.get(i);
                message.append(String.format("%d. 速度:%d字/分 (%d WPM) 正确率:%.1f%%\n",
                        i + 1, s.getSpeed(), s.getWpm(), s.getAccuracy() * 100));
            }
        }

        message.append("\n===== 全局历史最佳 TOP 10 (难度加权) =====\n");
        if (topAllScores.isEmpty()) {
            message.append("  (暂无历史记录)\n");
        } else {
            for (int i = 0; i < topAllScores.size(); i++) {
                Score s = topAllScores.get(i);
                double weighted = s.getWeightedSpeed();
                message.append(String.format("%d. 速度:%d字/分 (%d WPM) 正确率:%.1f%% 难度:%s (加权:%.1f)\n",
                        i + 1, s.getSpeed(), s.getWpm(), s.getAccuracy() * 100, 
                        mapDifficultyToChinese(s.getDifficulty()), weighted));
            }
        }

        message.append("\n===== 统计信息 =====\n");
        message.append(String.format("总练习次数: %d 次\n", totalAll));
        message.append(String.format("全局平均速度: %.1f 字/分\n", sm.getAverageSpeed()));
        message.append(String.format("全局平均正确率: %.1f%%\n", sm.getAverageAccuracy() * 100));
        message.append(String.format("历史最佳速度: %d 字/分 (%d WPM)\n", sm.getBestSpeed(), sm.getBestWpm()));
        message.append(String.format("历史最佳正确率: %.1f%%\n", sm.getBestAccuracy() * 100));
        
        message.append("\n===== 难度说明 =====\n");
        message.append(" - 简单模式: 基础单词库\n");
        message.append(" - 中等模式: 混合单词库\n");
        message.append(" - 困难模式: 专业词汇库\n");
        message.append(" - 难度权重: 简单×0.8, 中等×1.0, 困难×1.3\n");
        message.append(" - 全局排名使用加权速度，鼓励挑战更高难度！\n");

        JTextArea textArea = new JTextArea(message.toString());
        textArea.setFont(uiFontPlain12);
        textArea.setEditable(false);
        textArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(620, 520));

        JOptionPane.showMessageDialog(this, scrollPane,
                "练习结束 - 成绩报告", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void onStatsUpdate(int speed, int wpm, double accuracy, int errors) {
        speedLabel.setText(String.format("速度: %d 字/分", speed));
        wpmLabel.setText(String.format("WPM: %d", wpm));
        accuracyLabel.setText(String.format("正确率: %.1f%%", accuracy * 100));
        errorsLabel.setText(String.format("错误: %d", errors));

        if (accuracy < 0.8) {
            accuracyLabel.setForeground(Color.RED);
        } else if (accuracy < 0.95) {
            accuracyLabel.setForeground(new Color(255, 140, 0));
        } else {
            accuracyLabel.setForeground(new Color(0, 150, 0));
        }
    }

    public void showGUI() {
        setVisible(true);
    }
}
