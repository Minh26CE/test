package com.quiz.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import com.quiz.exception.ExceptionReturn;
import com.quiz.lib.Quiz;
import com.quiz.service.QuestionBank;
import com.quiz.service.QuizService;

/** Màn hình chính: thống kê nhanh và các chức năng. */
public class Menu extends JFrame {
    private static final long serialVersionUID = 1L;

    static {
        Theme.install();
    }

    private final QuestionBank bank;
    private final QuizService service;
    private final JLabel lblQuestions = new JLabel("0");
    private final JLabel lblAttempts = new JLabel("0");
    private final JLabel lblAverage = new JLabel("0%");

    public Menu(QuestionBank bank, QuizService service) {
        this.bank = bank;
        this.service = service;

        setTitle("Quiz Offline");
        setSize(540, 620);
        setMinimumSize(new Dimension(480, 560));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 24));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(32, 40, 24, 40));

        JPanel header = new JPanel(new GridLayout(0, 1, 0, 4));
        header.setOpaque(false);
        header.add(Theme.label("Quiz Offline", Font.BOLD, 32, Theme.TEXT));
        header.add(Theme.label("Ôn tập trắc nghiệm mọi lúc, không cần mạng", Font.PLAIN, 14, Theme.MUTED));

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(Theme.statCard("Câu hỏi", lblQuestions));
        stats.add(Theme.statCard("Lần làm bài", lblAttempts));
        stats.add(Theme.statCard("Điểm trung bình", lblAverage));

        Theme.RoundButton btnQuiz = Theme.primary("Làm bài trắc nghiệm");
        Theme.RoundButton btnManage = Theme.secondary("Quản lý câu hỏi");
        Theme.RoundButton btnHistory = Theme.secondary("Lịch sử & thống kê");
        Theme.RoundButton btnExit = Theme.secondary("Thoát");
        for (Theme.RoundButton b : new Theme.RoundButton[] { btnQuiz, btnManage, btnHistory, btnExit }) {
            b.setFont(Theme.font(Font.BOLD, 16));
            b.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));
        }

        JPanel actions = new JPanel(new GridLayout(0, 1, 0, 12));
        actions.setOpaque(false);
        actions.add(btnQuiz);
        actions.add(btnManage);
        actions.add(btnHistory);
        actions.add(btnExit);

        JPanel actionWrap = new JPanel(new BorderLayout());
        actionWrap.setOpaque(false);
        actionWrap.add(actions, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(0, 24));
        middle.setOpaque(false);
        middle.add(stats, BorderLayout.NORTH);
        middle.add(actionWrap, BorderLayout.CENTER);

        JLabel footer = Theme.label("Dữ liệu được lưu ngay trên máy của bạn", Font.PLAIN, 12, Theme.MUTED);
        footer.setHorizontalAlignment(JLabel.CENTER);

        Theme.RoundButton btnTheme = Theme.secondary(Theme.isDark() ? "Chế độ sáng" : "Chế độ tối");
        btnTheme.setFont(Theme.font(Font.BOLD, 13));
        btnTheme.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JPanel themeWrap = new JPanel(new BorderLayout());
        themeWrap.setOpaque(false);
        themeWrap.add(btnTheme, BorderLayout.NORTH);
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(header, BorderLayout.WEST);
        headerRow.add(themeWrap, BorderLayout.EAST);

        root.add(headerRow, BorderLayout.NORTH);
        root.add(middle, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        btnQuiz.addActionListener(e -> startQuiz());
        btnManage.addActionListener(e -> new QuestionManagerFrame(bank).setVisible(true));
        btnHistory.addActionListener(e -> new History(service).setVisible(true));
        btnExit.addActionListener(e -> System.exit(0));
        btnTheme.addActionListener(e -> toggleTheme());

        // Cập nhật số liệu mỗi khi quay lại màn hình chính
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                refreshStats();
            }
        });
        refreshStats();
    }

    /** Đổi sáng/tối: dựng lại màn hình chính bằng bảng màu mới. */
    private void toggleTheme() {
        Theme.setDark(!Theme.isDark());
        Menu fresh = new Menu(bank, service);
        fresh.setSize(getSize());
        fresh.setLocation(getLocation());
        fresh.setVisible(true);
        dispose();
    }

    private void refreshStats() {
        lblQuestions.setText(String.valueOf(bank.getAll().size()));
        lblAttempts.setText(String.valueOf(service.getHistory().size()));
        lblAverage.setText(String.format("%.0f%%", service.getAveragePercent()));
    }

    private void startQuiz() {
        List<String> topics = new ArrayList<>();
        topics.add(QuizService.ALL_TOPICS);
        topics.addAll(bank.getTopics());

        JComboBox<String> cbTopic = new JComboBox<>(topics.toArray(new String[0]));
        JSpinner spCount = new JSpinner(new SpinnerNumberModel(5, 1, 100, 1));

        JPanel p = new JPanel(new GridLayout(0, 2, 8, 10));
        p.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        p.add(Theme.label("Chủ đề:", Font.BOLD, 14, Theme.TEXT));
        p.add(cbTopic);
        p.add(Theme.label("Số câu:", Font.BOLD, 14, Theme.TEXT));
        p.add(spCount);

        int choice = JOptionPane.showConfirmDialog(this, p, "Chọn bài quiz",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Quiz quiz = service.createQuiz((String) cbTopic.getSelectedItem(), (Integer) spCount.getValue());
            new QuizFrame(quiz, service).setVisible(true);
        } catch (ExceptionReturn ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
