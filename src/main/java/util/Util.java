package util;

import entity.Category;
import entity.Question;
import entity.Quiz;
import jakarta.json.*;
import jakarta.json.stream.JsonGenerator;

import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Util {
    public static JsonObject fromCategorytoJsonObject(Category category){
        return Json.createObjectBuilder()
                .add("category_id", category.getCategoryId())
                .add("name", category.getName())
                .build();
    }
    public static JsonObject fromCQuestionToJsonObject(Question question){
        JsonArrayBuilder options = Json.createArrayBuilder();
        question.getOptions().forEach(options::add);
        return Json.createObjectBuilder()
                .add("question_id", question.getQuestionId())
                .add("text", question.getText())
                .add("options", options)
                .add("correct_answer", question.getCorrectAnswer())
                .build();
    }
    public static JsonObject fromQuizToJsonObject(Quiz quiz){
        JsonArrayBuilder questions = Json.createArrayBuilder();
        quiz.getQuestions().forEach(q -> questions.add(fromCQuestionToJsonObject((Question) q)));
        return Json.createObjectBuilder()
                .add("quiz_id", quiz.getQuizId())
                .add("name", quiz.getName())
                .add("score", quiz.getScore())
                .add("questions", questions)
                .add("category", fromCategorytoJsonObject(quiz.getCategory()))
                .build();
    }
    public static Category toCategory(JsonObject o){
        return Category.builder()
                .categoryId(o.getString("category_id"))
                .name(o.getString("name"))
                .build();
    }
    public static Question toQuestion(JsonObject o){
        List<String> options = new ArrayList<>();
        o.getJsonArray("options").forEach(v -> options.add(((JsonString)v).getString()));
        return Question.builder()
                .questionId(o.getString("question_id"))
                .text(o.getString("text"))
                .options(options)
                .correctAnswer(o.getString("correct_answer"))
                .build();
    }
    public static Quiz toQuiz(JsonObject o){
        List<Question> questions = new ArrayList<>();
        o.getJsonArray("questions").forEach(v -> questions.add(toQuestion(v.asJsonObject())));
        return  Quiz.builder()
                .quizId(o.getString("quiz_id"))
                .name(o.getString("name"))
                .score(o.getInt("score"))
                .questions(questions)
                .category(toCategory(o.getJsonObject("category")))
                .build();
    }
    public static JsonArray fromQuizsToJsonArray(List<Quiz> quizzes){
        JsonArrayBuilder builder = Json.createArrayBuilder();
        quizzes.forEach(q -> builder.add(fromQuizToJsonObject(q)));
        return builder.build();
    }
    public static List<Quiz> quizListFromJsonArray(JsonArray array){
        List<Quiz> list = new ArrayList<>();
        array.forEach(v -> list.add(toQuiz(v.asJsonObject())));
        return list;
    }

    public static List<Quiz> readQuizFromFile(Path path) {
        try (InputStream inputStream = Files.newInputStream(path)) {
            // Tạo JsonReader từ InputStream
            JsonReader jsonReader = Json.createReader(inputStream);
            
            // Đọc JsonArray từ file
            JsonArray jsonArray = jsonReader.readArray();
            
            // Chuyển đổi JsonArray thành danh sách Quiz
            return quizListFromJsonArray(jsonArray);
        } catch (IOException e) {
            throw new RuntimeException("Cannot read file: " + path, e);
        }
    }
    public static void writeToFile(List<Quiz> quizzes, Path outputPath) {
        // Tạo JsonArray từ danh sách Quiz
        JsonArray jsonArray = fromQuizsToJsonArray(quizzes);
        
        // Tạo config với Pretty Printing
        Map<String, Object> config = Map.of(JsonGenerator.PRETTY_PRINTING, true);
        
        try (Writer writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            // Tạo JsonWriter factory với config
            JsonWriterFactory writerFactory = Json.createWriterFactory(config);
            
            // Tạo JsonWriter từ writer
            JsonWriter jsonWriter = writerFactory.createWriter(writer);
            
            // Ghi JsonArray ra file
            jsonWriter.write(jsonArray);
            
            // JsonWriter tự động đóng qua try-with-resources
        } catch (IOException e) {
            throw new RuntimeException("Cannot write file: " + outputPath, e);
        }
    }
}
