package com.quiz.ui;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.quiz.lib.Result;
import com.quiz.service.QuizService;

/** Lịch sử làm bài và điểm trung bình. */
public class History extends JFrame {

    private static final long serialVersionUID = 1L;

	public History(QuizService service) {
        setTitle("Lịch sử làm bài");
        setSize(520, 340);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        DefaultTableModel model = new DefaultTableModel(
                new String[] { "Thời gian", "Bài quiz", "Điểm", "Tỉ lệ" }, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Result r : service.getHistory()) {
            model.addRow(new Object[] { r.getTimeText(), r.getQuizTitle(),
                    r.getScore() + "/" + r.getTotal(), String.format("%.0f%%", r.getPercent()) });
        }

        JLabel lblAvg = new JLabel(String.format("Số lần làm: %d   |   Trung bình: %.1f%%",
                service.getHistory().size(), service.getAveragePercent()));
        lblAvg.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(lblAvg, BorderLayout.SOUTH);
    }
}
