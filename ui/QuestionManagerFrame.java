package com.quiz.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.quiz.exception.ExceptionReturn;
import com.quiz.lib.MultiChoice;
import com.quiz.lib.Question;
import com.quiz.lib.TrueFalse;
import com.quiz.service.QuestionBank;

/** Màn hình quản lý ngân hàng câu hỏi: xem, tìm, thêm, xóa. */
public class QuestionManagerFrame extends JFrame {
    private static final long serialVersionUID = 1L;

	private static final String[] DIFFICULTIES = { "Dễ", "Vừa", "Khó" };

    private final QuestionBank bank;
    private final JTextField txtSearch = new JTextField(15);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "ID", "Nội dung", "Loại", "Chủ đề", "Độ khó", "Đáp án đúng" }, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public QuestionManagerFrame(QuestionBank bank) {
        this.bank = bank;

        setTitle("Quản lý câu hỏi");
        setSize(760, 420);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSearch = new JButton("Tìm");
        top.add(new JLabel("Tìm kiếm:"));
        top.add(txtSearch);
        top.add(btnSearch);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnAddMc = new JButton("Thêm trắc nghiệm");
        JButton btnAddTf = new JButton("Thêm đúng/sai");
        JButton btnDelete = new JButton("Xóa câu đã chọn");
        bottom.add(btnAddMc);
        bottom.add(btnAddTf);
        bottom.add(btnDelete);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> refresh());
        txtSearch.addActionListener(e -> refresh());
        btnAddMc.addActionListener(e -> addMultipleChoice());
        btnAddTf.addActionListener(e -> addTrueFalse());
        btnDelete.addActionListener(e -> deleteSelected());

        refresh();
    }

    private void refresh() {
        model.setRowCount(0);
        for (Question q : bank.search(txtSearch.getText())) {
            model.addRow(new Object[] { q.getId(), q.getContent(), q.getType(), q.getTopic(),
                    q.getDifficulty(), q.getChoices()[q.getCorrectIndex()] });
        }
    }

    private void addMultipleChoice() {
        JTextField content = new JTextField(25);
        JTextField topic = new JTextField("OOP");
        JComboBox<String> diff = new JComboBox<>(DIFFICULTIES);
        JTextField[] opt = new JTextField[4];
        JComboBox<String> correct = new JComboBox<>(new String[] { "A", "B", "C", "D" });

        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Nội dung:"));
        p.add(content);
        p.add(new JLabel("Chủ đề:"));
        p.add(topic);
        p.add(new JLabel("Độ khó:"));
        p.add(diff);
        for (int i = 0; i < 4; i++) {
            opt[i] = new JTextField();
            p.add(new JLabel("Đáp án " + (char) ('A' + i) + ":"));
            p.add(opt[i]);
        }
        p.add(new JLabel("Đáp án đúng:"));
        p.add(correct);

        if (JOptionPane.showConfirmDialog(this, p, "Thêm câu trắc nghiệm",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String[] options = new String[4];
            for (int i = 0; i < 4; i++) {
                options[i] = opt[i].getText();
            }
            bank.add(new MultiChoice(content.getText(), topic.getText(),
                    (String) diff.getSelectedItem(), options, correct.getSelectedIndex()));
            refresh();
        } catch (ExceptionReturn ex) {
            showError(ex.getMessage());
        }
    }

    private void addTrueFalse() {
        JTextField content = new JTextField(25);
        JTextField topic = new JTextField("OOP");
        JComboBox<String> diff = new JComboBox<>(DIFFICULTIES);
        JComboBox<String> answer = new JComboBox<>(new String[] { "Đúng", "Sai" });

        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Nội dung:"));
        p.add(content);
        p.add(new JLabel("Chủ đề:"));
        p.add(topic);
        p.add(new JLabel("Độ khó:"));
        p.add(diff);
        p.add(new JLabel("Đáp án đúng:"));
        p.add(answer);

        if (JOptionPane.showConfirmDialog(this, p, "Thêm câu đúng/sai",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            bank.add(new TrueFalse(content.getText(), topic.getText(),
                    (String) diff.getSelectedItem(), answer.getSelectedIndex() == 0));
            refresh();
        } catch (ExceptionReturn ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Hãy chọn một câu hỏi để xóa");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Xóa câu hỏi này?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            bank.remove(id);
            refresh();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}
