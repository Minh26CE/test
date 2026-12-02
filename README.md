# QuizMaster Offline

Ứng dụng tạo và quản lý bài trắc nghiệm **offline** bằng Java Swing (đồ án OOP).

## Tính năng
- Thêm / xóa / tìm kiếm câu hỏi (trắc nghiệm và đúng/sai)
- Tạo bài quiz ngẫu nhiên theo chủ đề và số câu
- Làm bài, chấm điểm tự động, xem câu sai
- Lưu lịch sử làm bài, thống kê điểm trung bình
- Dữ liệu lưu vào file trong thư mục `data/`, không cần internet

## Tính chất OOP
| Tính chất | Thể hiện trong code |
|---|---|
| Trừu tượng | `Question` (abstract), `Storage` (interface) |
| Kế thừa | `MultipleChoiceQuestion`, `TrueFalseQuestion` kế thừa `Question` |
| Đa hình | `getChoices()`, `getCorrectIndex()`; `FileStorage` cài đặt `Storage` |
| Đóng gói | Thuộc tính `private`, truy cập qua getter |
| Xử lý ngoại lệ | `InvalidQuestionException` |

## Cấu trúc
```
src/com/quizmaster/
├── model/      Question, MultipleChoiceQuestion, TrueFalseQuestion, Quiz, Result
├── service/    QuestionBank, QuizService
├── storage/    Storage, FileStorage
├── exception/  InvalidQuestionException
└── ui/         Main, MainFrame, QuizFrame, QuestionManagerFrame, HistoryFrame
```

## Cách chạy
**Eclipse:** File → Import → Existing Projects into Workspace → chọn thư mục này → chạy `Main.java`.

**Dòng lệnh** (JDK 11+):
```
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin com.quizmaster.ui.Main
```
Chạy từ thư mục gốc của project để thư mục `data/` được tạo đúng chỗ.

## Ảnh demo
(Thêm ảnh chụp màn hình vào `docs/` rồi chèn vào đây)
