package main;

import entity.Category;
import entity.Question;
import entity.Quiz;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import util.Util;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static class TestResults {
        JsonObject categoryJson;
        JsonObject questionJson;
        JsonObject quizJson;
        Category categoryFromJson;
        Question questionFromJson;
        Quiz quizFromJson;
        JsonArray quizArray;
        List<Quiz> listFromArray;
        boolean questionAdded;
        int beforeQuestionCount;
        int afterQuestionCount;
    }

    public static void main(String[] args) {
        Path dataFile = Path.of("data", "quizzes.json");

        try {
            // Đọc danh sách quiz từ file
            List<Quiz> quizzes = Util.readQuizFromFile(dataFile);
            if (quizzes.isEmpty()) {
                System.out.println("Khong co du lieu trong file: " + dataFile.toAbsolutePath());
                return;
            }

            // Test các hàm convert
            TestResults results = testConversionMethods(quizzes);

            // Thêm test câu hỏi và quiz mới
            addTestQuestion(quizzes.get(0));
            addNewQuiz(quizzes);

            // Ghi lại file
            Util.writeToFile(quizzes, dataFile);
            List<Quiz> listFromFile = Util.readQuizFromFile(dataFile);
            results.afterQuestionCount = listFromFile.get(0).getQuestions().size();

            // In kết quả
            printResults(results, listFromFile);

        } catch (RuntimeException e) {
            System.out.println("Loi khi thao tac voi file data/quizzes.json: " + e.getMessage());
        }
    }

    /**
     * Test tất cả các hàm convert JsonObject <-> Entity
     */
    private static TestResults testConversionMethods(List<Quiz> quizzes) {
        Quiz firstQuiz = quizzes.get(0);
        Category category = firstQuiz.getCategory();
        Question firstQuestion = (Question) firstQuiz.getQuestions().get(0);

        TestResults results = new TestResults();
        results.categoryJson = Util.fromCategorytoJsonObject(category);
        results.questionJson = Util.fromCQuestionToJsonObject(firstQuestion);
        results.quizJson = Util.fromQuizToJsonObject(firstQuiz);

        results.categoryFromJson = Util.toCategory(results.categoryJson);
        results.questionFromJson = Util.toQuestion(results.questionJson);
        results.quizFromJson = Util.toQuiz(results.quizJson);

        results.quizArray = Util.fromQuizsToJsonArray(quizzes);
        results.listFromArray = Util.quizListFromJsonArray(results.quizArray);

        return results;
    }

    /**
     * Thêm test câu hỏi vào quiz đầu tiên (idempotent)
     */
    private static void addTestQuestion(Quiz quiz) {
        String testQuestionId = "Q-ADD-TEST";
        List<Question> questions = new ArrayList<>();

        // Kiểm tra câu hỏi đã tồn tại chưa
        boolean exists = false;
        for (Object q : quiz.getQuestions()) {
            Question question = (Question) q;
            questions.add(question);
            if (testQuestionId.equals(question.getQuestionId())) {
                exists = true;
            }
        }

        // Thêm câu hỏi test nếu chưa tồn tại
        if (!exists) {
            Question addedQuestion = Question.builder()
                    .questionId(testQuestionId)
                    .text("Test ghi them cau hoi vao data/quizzes.json")
                    .options(List.of("A", "B", "C", "D"))
                    .correctAnswer("A")
                    .build();
            questions.add(addedQuestion);
            quiz.setQuestions(questions);
        }
    }

    /**
     * Thêm quiz mới vào danh sách (Web Development)
     */
    private static void addNewQuiz(List<Quiz> quizzes) {
        Category newCategory = Category.builder()
                .categoryId("C004")
                .name("Web Development")
                .build();

        List<Question> newQuizQuestions = new ArrayList<>();
        newQuizQuestions.add(Question.builder()
                .questionId("Q015")
                .text("What does HTML stand for?")
                .options(List.of("Hyper Text Markup Language", "High Tech Modern Language", "Home Tool Mark Language", "Hyperlinks and Text Markup Language"))
                .correctAnswer("Hyper Text Markup Language")
                .build());

        newQuizQuestions.add(Question.builder()
                .questionId("Q016")
                .text("Which CSS property is used to set the text color?")
                .options(List.of("font-color", "text-color", "color", "text-style"))
                .correctAnswer("color")
                .build());

        Quiz newQuiz = Quiz.builder()
                .quizId("quiz-004")
                .name("Web Development Basics")
                .score(100)
                .questions(newQuizQuestions)
                .category(newCategory)
                .build();

        quizzes.add(newQuiz);
    }

    /**
     * In kết quả test
     */
    private static void printResults(TestResults results, List<Quiz> listFromFile) {
        System.out.println("=== Test cac ham Util voi data/quizzes.json ===");
        System.out.println("fromCategorytoJsonObject: " + results.categoryJson);
        System.out.println("fromCQuestionToJsonObject: " + results.questionJson);
        System.out.println("fromQuizToJsonObject: " + results.quizJson);
        System.out.println("toCategory: " + results.categoryFromJson);
        System.out.println("toQuestion: " + results.questionFromJson);
        System.out.println("toQuiz: " + results.quizFromJson);
        System.out.println("fromQuizsToJsonArray size: " + results.quizArray.size());
        System.out.println("quizListFromJsonArray size: " + results.listFromArray.size());
        System.out.println("readQuizFromFile(data/quizzes.json) size: " + listFromFile.size());
        System.out.println("So quiz sau khi them quiz moi: " + listFromFile.size());
    }
}