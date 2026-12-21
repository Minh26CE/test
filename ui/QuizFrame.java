package com.quiz.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

import com.quiz.lib.Question;
import com.quiz.lib.Quiz;
import com.quiz.lib.Result;
import com.quiz.service.QuizService;

/** Màn hình làm bài: thẻ câu hỏi, chọn đáp án, bảng điều hướng, nộp bài và xem lại kết quả. */
public class QuizFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final Quiz quiz;
    private final QuizService service;
    private final int[] answers;
    private int index = 0;
    private boolean finished = false;

    private final JLabel lblTitle = Theme.label("", Font.BOLD, 18, Theme.TEXT);
    private final JLabel lblCounter = Theme.label("", Font.PLAIN, 14, Theme.MUTED);
    private final ProgressBar progress = new ProgressBar();
    private final JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JTextArea txtQuestion = new JTextArea();
    private final JPanel optionPanel = new JPanel(new GridLayout(0, 1, 0, 10));
    private final List<OptionButton> options = new ArrayList<>();
    private final JPanel palette = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
    private final Theme.RoundButton btnPrev = Theme.secondary("Câu trước");
    private final Theme.RoundButton btnNext = Theme.primary("Câu tiếp");
    private final Theme.RoundButton btnSubmit = Theme.success("Nộp bài");

    public QuizFrame(Quiz quiz, QuizService service) {
        this.quiz = quiz;
        this.service = service;
        this.answers = new int[quiz.size()];
        Arrays.fill(answers, -1);

        setSize(820, 680);
        setMinimumSize(new Dimension(680, 580));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        // Đầu trang: tiêu đề, bộ đếm, thanh tiến độ
        lblTitle.setText(quiz.getTitle());
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(lblTitle, BorderLayout.WEST);
        row.add(lblCounter, BorderLayout.EAST);
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(row, BorderLayout.NORTH);
        top.add(progress, BorderLayout.CENTER);

        // Thẻ câu hỏi
        chips.setOpaque(false);
        txtQuestion.setEditable(false);
        txtQuestion.setLineWrap(true);
        txtQuestion.setWrapStyleWord(true);
        txtQuestion.setOpaque(false);
        txtQuestion.setFocusable(false);
        txtQuestion.setBorder(null);
        txtQuestion.setFont(Theme.font(Font.BOLD, 20));
        txtQuestion.setForeground(Theme.TEXT);
        JScrollPane qScroll = new JScrollPane(txtQuestion, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        qScroll.setBorder(null);
        qScroll.setOpaque(false);
        qScroll.getViewport().setOpaque(false);
        qScroll.setPreferredSize(new Dimension(100, 100));

        optionPanel.setOpaque(false);
        JPanel optWrap = new JPanel(new BorderLayout());
        optWrap.setOpaque(false);
        optWrap.add(optionPanel, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(qScroll, BorderLayout.NORTH);
        body.add(optWrap, BorderLayout.CENTER);

        Theme.RoundedPanel card = new Theme.RoundedPanel(new BorderLayout(0, 16), Theme.CARD, Theme.BORDER, 20);
        card.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        card.add(chips, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);

        // Chân trang: bảng số câu + nút điều hướng
        palette.setOpaque(false);
        JScrollPane paletteScroll = new JScrollPane(palette, ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        paletteScroll.setBorder(null);
        paletteScroll.setOpaque(false);
        paletteScroll.getViewport().setOpaque(false);
        paletteScroll.setPreferredSize(new Dimension(100, 60));

        JLabel hint = Theme.label("Phím trái/phải: chuyển câu  ·  A-D hoặc 1-4: chọn đáp án", Font.PLAIN, 12,
                Theme.MUTED);
        hint.setHorizontalAlignment(JLabel.CENTER);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(btnNext);
        right.add(btnSubmit);
        JPanel nav = new JPanel(new BorderLayout(10, 0));
        nav.setOpaque(false);
        nav.add(btnPrev, BorderLayout.WEST);
        nav.add(hint, BorderLayout.CENTER);
        nav.add(right, BorderLayout.EAST);

        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setOpaque(false);
        footer.add(paletteScroll, BorderLayout.NORTH);
        footer.add(nav, BorderLayout.SOUTH);

        root.add(top, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        btnPrev.addActionListener(e -> jump(index - 1));
        btnNext.addActionListener(e -> jump(index + 1));
        btnSubmit.addActionListener(e -> submit());

        bind("LEFT", () -> jump(index - 1));
        bind("RIGHT", () -> jump(index + 1));
        for (int i = 0; i < 9; i++) {
            final int k = i;
            bind(String.valueOf(i + 1), () -> selectOption(k));
        }
        for (int i = 0; i < 4; i++) {
            final int k = i;
            bind(String.valueOf((char) ('A' + i)), () -> selectOption(k));
        }

        showQuestion();
    }

    private void bind(String key, Runnable action) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), "key-" + key);
        getRootPane().getActionMap().put("key-" + key, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (!finished) {
                    action.run();
                }
            }
        });
    }

    private void selectOption(int i) {
        if (i >= 0 && i < options.size()) {
            options.get(i).doClick();
        }
    }

    private void jump(int target) {
        if (target < 0 || target >= quiz.size()) {
            return;
        }
        index = target;
        showQuestion();
    }

    private int answeredCount() {
        int n = 0;
        for (int a : answers) {
            if (a != -1) {
                n++;
            }
        }
        return n;
    }

    private void showQuestion() {
        Question q = quiz.getQuestions().get(index);
        setTitle(quiz.getTitle() + " (" + (index + 1) + "/" + quiz.size() + ")");

        chips.removeAll();
        chips.add(Theme.chip(q.getType(), Theme.PRIMARY_SOFT, Theme.PRIMARY));
        chips.add(Theme.chip(q.getTopic(), Theme.SOFT, Theme.MUTED));
        chips.add(Theme.difficultyChip(q.getDifficulty()));
        chips.revalidate();
        chips.repaint();

        txtQuestion.setText("Câu " + (index + 1) + ". " + q.getContent());
        txtQuestion.setCaretPosition(0);

        optionPanel.removeAll();
        options.clear();
        ButtonGroup group = new ButtonGroup();
        String[] choices = q.getChoices();
        for (int i = 0; i < choices.length; i++) {
            final int choiceIndex = i;
            OptionButton ob = new OptionButton(i, choices[i]);
            ob.addActionListener(e -> {
                answers[index] = choiceIndex;
                refreshProgress();
                rebuildPalette();
            });
            group.add(ob);
            options.add(ob);
            optionPanel.add(ob);
            if (answers[index] == i) {
                ob.setSelected(true);
            }
        }
        optionPanel.revalidate();
        optionPanel.repaint();

        btnPrev.setEnabled(index > 0);
        btnNext.setEnabled(index < quiz.size() - 1);
        refreshProgress();
        rebuildPalette();
    }

    private void refreshProgress() {
        int a = answeredCount();
        progress.setValues(a, quiz.size());
        lblCounter.setText("Câu " + (index + 1) + "/" + quiz.size() + "   ·   Đã trả lời " + a + "/" + quiz.size());
    }

    private void rebuildPalette() {
        palette.removeAll();
        for (int i = 0; i < quiz.size(); i++) {
            final int target = i;
            boolean current = i == index;
            boolean done = answers[i] != -1;
            Color base = current ? Theme.PRIMARY_BTN : done ? Theme.PRIMARY_SOFT : Theme.CARD;
            Color hover = current ? Theme.PRIMARY_BTN_HOVER : done ? Theme.PRIMARY_SOFT_HOVER : Theme.SOFT;
            Color fg = current ? Color.WHITE : done ? Theme.PRIMARY : Theme.MUTED;
            Theme.RoundButton b = new Theme.RoundButton(String.valueOf(i + 1), base, hover, fg,
                    current || done ? null : Theme.BORDER);
            b.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            b.setFont(Theme.font(Font.BOLD, 13));
            b.setPreferredSize(new Dimension(38, 32));
            b.addActionListener(e -> jump(target));
            palette.add(b);
            if (current) {
                SwingUtilities.invokeLater(
                        () -> b.scrollRectToVisible(new Rectangle(-40, 0, b.getWidth() + 80, b.getHeight())));
            }
        }
        palette.revalidate();
        palette.repaint();
    }

    private void submit() {
        int unanswered = quiz.size() - answeredCount();
        if (unanswered > 0) {
            int c = JOptionPane.showConfirmDialog(this,
                    "Bạn còn " + unanswered + " câu chưa trả lời.\nVẫn nộp bài?", "Nộp bài",
                    JOptionPane.YES_NO_OPTION);
            if (c != JOptionPane.YES_OPTION) {
                return;
            }
        }

        int score = 0;
        for (int i = 0; i < quiz.size(); i++) {
            if (answers[i] != -1 && quiz.getQuestions().get(i).checkAnswer(answers[i])) {
                score++;
            }
        }

        try {
            service.saveResult(new Result(quiz.getTitle(), score, quiz.size()));
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        showResult(score);
    }

    // ---------------------------------------------------------------- kết quả

    private void showResult(int score) {
        finished = true;
        int total = quiz.size();
        double pct = total == 0 ? 0 : score * 100.0 / total;
        Color accent = pct >= 80 ? Theme.SUCCESS : pct >= 50 ? Theme.WARNING : Theme.DANGER;
        String verdict = pct >= 80 ? "Xuất sắc!" : pct >= 50 ? "Khá tốt, cố gắng thêm nhé" : "Cần ôn tập thêm";

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        Theme.RoundedPanel summary = new Theme.RoundedPanel(new GridLayout(0, 1, 0, 2), Theme.CARD, Theme.BORDER, 20);
        summary.setBorder(BorderFactory.createEmptyBorder(22, 20, 22, 20));
        JLabel big = Theme.label(score + " / " + total, Font.BOLD, 44, accent);
        big.setHorizontalAlignment(JLabel.CENTER);
        JLabel sub = Theme.label(String.format("%.0f%%  ·  %s", pct, verdict), Font.PLAIN, 16, Theme.MUTED);
        sub.setHorizontalAlignment(JLabel.CENTER);
        summary.add(big);
        summary.add(sub);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        for (int i = 0; i < total; i++) {
            list.add(reviewCard(i, quiz.getQuestions().get(i)));
            list.add(Box.createVerticalStrut(12));
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(list, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(wrap);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);

        JPanel mid = new JPanel(new BorderLayout(0, 10));
        mid.setOpaque(false);
        mid.add(Theme.label("Xem lại bài làm", Font.BOLD, 16, Theme.TEXT), BorderLayout.NORTH);
        mid.add(sp, BorderLayout.CENTER);

        Theme.RoundButton btnClose = Theme.primary("Đóng");
        btnClose.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        south.setOpaque(false);
        south.add(btnClose);

        root.add(summary, BorderLayout.NORTH);
        root.add(mid, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);

        setTitle(quiz.getTitle() + " - Kết quả");
        setContentPane(root);
        revalidate();
        repaint();
    }

    private JPanel reviewCard(int i, Question q) {
        int chosen = answers[i];
        boolean correct = chosen != -1 && q.checkAnswer(chosen);
        String[] ch = q.getChoices();
        int right = q.getCorrectIndex();

        Theme.RoundedPanel card = new Theme.RoundedPanel(null, Theme.CARD, Theme.BORDER, 14);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        head.setOpaque(false);
        head.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        head.add(Theme.label("Câu " + (i + 1), Font.BOLD, 14, Theme.MUTED));
        head.add(correct ? Theme.chip("Đúng", Theme.SUCCESS_SOFT, Theme.SUCCESS)
                : chosen == -1 ? Theme.chip("Bỏ trống", Theme.WARNING_SOFT, Theme.WARNING)
                        : Theme.chip("Sai", Theme.DANGER_SOFT, Theme.DANGER));
        card.add(head);
        card.add(Box.createVerticalStrut(6));
        card.add(htmlLine(Theme.esc(q.getContent()), Font.BOLD, 15, Theme.TEXT));

        if (!correct) {
            card.add(Box.createVerticalStrut(6));
            if (chosen == -1) {
                card.add(htmlLine("Bạn chưa trả lời", Font.PLAIN, 14, Theme.MUTED));
            } else {
                card.add(htmlLine("Bạn chọn: " + (char) ('A' + chosen) + ". " + Theme.esc(ch[chosen]), Font.PLAIN,
                        14, Theme.DANGER));
            }
        }
        card.add(Box.createVerticalStrut(4));
        card.add(htmlLine("Đáp án đúng: " + (char) ('A' + right) + ". " + Theme.esc(ch[right]), Font.PLAIN, 14,
                Theme.SUCCESS));

        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private JLabel htmlLine(String escapedText, int style, float size, Color color) {
        JLabel l = Theme.label("<html><div style='width:600px'>" + escapedText + "</div></html>", style, size,
                color);
        l.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return l;
    }

    // ------------------------------------------------------- thành phần riêng

    /** Thanh tiến độ mảnh, bo tròn. */
    private static class ProgressBar extends JComponent {
        private static final long serialVersionUID = 1L;
        private int value;
        private int max = 1;

        ProgressBar() {
            setPreferredSize(new Dimension(100, 8));
        }

        void setValues(int value, int max) {
            this.value = value;
            this.max = Math.max(1, max);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight();
            g2.setColor(Theme.BORDER);
            g2.fillRoundRect(0, 0, getWidth(), h, h, h);
            int w = (int) ((long) getWidth() * value / max);
            if (w > 0) {
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, Math.max(w, h), h, h, h);
            }
            g2.dispose();
        }
    }

    /** Một đáp án dạng thẻ bấm được: huy hiệu chữ cái + nội dung. */
    private static class OptionButton extends JToggleButton {
        private static final long serialVersionUID = 1L;
        private final char letter;
        private final String text;
        private boolean over;

        OptionButton(int i, String text) {
            this.letter = (char) ('A' + i);
            this.text = text;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(Theme.font(Font.PLAIN, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(100, 52));
            setToolTipText(text);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    over = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    over = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean sel = isSelected();

            g2.setColor(sel ? Theme.PRIMARY_SOFT : over ? Theme.HOVER_SOFT : Theme.CARD);
            g2.fillRoundRect(1, 1, w - 3, h - 3, 14, 14);
            g2.setColor(sel ? Theme.PRIMARY : Theme.BORDER);
            g2.setStroke(new java.awt.BasicStroke(sel ? 2f : 1f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);

            int d = 28;
            int by = (h - d) / 2;
            g2.setColor(sel ? Theme.PRIMARY_BTN : Theme.SOFT);
            g2.fillOval(14, by, d, d);
            g2.setFont(Theme.font(Font.BOLD, 13));
            FontMetrics bm = g2.getFontMetrics();
            g2.setColor(sel ? Color.WHITE : Theme.MUTED);
            String l = String.valueOf(letter);
            g2.drawString(l, 14 + (d - bm.stringWidth(l)) / 2, by + (d + bm.getAscent() - bm.getDescent()) / 2);

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.TEXT);
            g2.drawString(fit(text, fm, w - 56 - 16), 56, (h + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }

        private static String fit(String s, FontMetrics fm, int avail) {
            if (fm.stringWidth(s) <= avail) {
                return s;
            }
            String t = s;
            while (t.length() > 1 && fm.stringWidth(t + "...") > avail) {
                t = t.substring(0, t.length() - 1);
            }
            return t + "...";
        }
    }
}
