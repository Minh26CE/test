package com.quiz.ui;

import javax.swing.SwingUtilities;

import com.quiz.lib.MultiChoice;
import com.quiz.lib.TrueFalse;
import com.quiz.service.QuestionBank;
import com.quiz.service.QuizService;
import com.quiz.storage.FileStorage;
import com.quiz.storage.Storage;

public class Input {

    public static void main(String[] args) {
        Storage storage = new FileStorage();
        QuestionBank bank = new QuestionBank(storage);
        QuizService service = new QuizService(bank, storage);

        if (bank.getAll().isEmpty()) {
            addSampleData(bank);
        }

        SwingUtilities.invokeLater(() -> new Menu(bank, service).setVisible(true));
    }

    private static void addSampleData(QuestionBank bank) {
        bank.add(new MultiChoice("Từ khóa nào dùng để kế thừa trong Java?", "OOP", "Dễ",
                new String[] { "implements", "extends", "inherits", "super" }, 1));
        bank.add(new MultiChoice("Tính chất nào cho phép một lớp con ghi đè phương thức của lớp cha?",
                "OOP", "Vừa", new String[] { "Đóng gói", "Đa hình", "Trừu tượng", "Nạp chồng" }, 1));
        bank.add(new MultiChoice("Kiểu dữ liệu nào lưu số nguyên 32 bit?", "Java cơ bản", "Dễ",
                new String[] { "long", "short", "int", "byte" }, 2));
        bank.add(new TrueFalse("Lớp abstract có thể được tạo đối tượng trực tiếp.", "OOP", "Dễ", false));
        bank.add(new TrueFalse("Một lớp có thể implements nhiều interface.", "OOP", "Vừa", true));
        bank.add(new TrueFalse("Chỉ số đầu tiên của mảng trong Java là 1.", "Java cơ bản", "Dễ", false));
    }
}
