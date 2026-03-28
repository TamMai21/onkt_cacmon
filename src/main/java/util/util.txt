package util;

import entity.Category;
import entity.Question;
import entity.Quiz;
import jakarta.json.*;
import jakarta.json.stream.JsonCollectors;
import jakarta.json.stream.JsonGenerator;

import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Util2 {
    public static JsonObject fromCategoryToJsonObject(Category category){
        return Json.createObjectBuilder()
                .add("category_id",category.getCategoryId())
                .add("name", category.getName())
                .build();
    }
    public static JsonObject fromQuestionToJsonObject(Question question){
        JsonArrayBuilder options = Json.createArrayBuilder();
        question.getOptions().forEach(options::add);
        return Json.createObjectBuilder()
                .add("question_id", question.getQuestionId())
                .add("text", question.getText())
                .add("correct_answer", question.getCorrectAnswer())
                .add("options", options)
                .build();
    }
    public static JsonObject fromQuizToJsonObject(Quiz quiz){
        JsonArrayBuilder questions = Json.createArrayBuilder();
        quiz.getQuestions().forEach(q->questions.add(fromQuestionToJsonObject(q)));
        return Json.createObjectBuilder()
                .add("quiz_id", quiz.getQuizId())
                .add("name", quiz.getName())
                .add("score", quiz.getScore())
                .add("category", fromCategoryToJsonObject(quiz.getCategory()))
                .add("questions", questions)
                .build();
    }
    public static Category toCategory(JsonObject object){
        return Category.builder()
                .categoryId(object.getString("category_id"))
                .name(object.getString("name"))
                .build();
    }
    public static Question toQuestion(JsonObject object){
        return Question.builder()
                .questionId(object.getString("question_id"))
                .text(object.getString("text"))
                .correctAnswer(object.getString("correct_answer"))
                .options(object.getJsonArray("options").stream()
                        .map(v -> ((JsonString)v).getString()).toList())
                .build();
    }
    public static Quiz toQuiz(JsonObject object){
        return Quiz.builder()
                .quizId(object.getString("quiz_id"))
                .name(object.getString("name"))
                .score(object.getInt("score"))
                .category(toCategory(object.getJsonObject("category")))
                .questions(object.getJsonArray("questions").stream()
                        .map(v -> toQuestion((JsonObject) v)).toList())
                .build();
    }
    public static List<Quiz> readFromFile(Path path) throws IOException {
        try(InputStream inputStream = Files.newInputStream(path)){
            JsonReader jsonReader = Json.createReader(inputStream);
            JsonArray jsonArray = jsonReader.readArray();
            return jsonArray.stream()
                    .map(v -> toQuiz((JsonObject) v))
                    .toList();
        }
    }
    public static void writeToFile(List<Quiz> quizList, Path outputPath){
        JsonArray jsonArray = quizList.stream().map(Util2::fromQuizToJsonObject)
                .collect(JsonCollectors.toJsonArray());
        Map<String, Object> config = Map.of(JsonGenerator.PRETTY_PRINTING, true);
        try (Writer writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            JsonWriterFactory writerFactory = Json.createWriterFactory(config);

            JsonWriter jsonWriter = writerFactory.createWriter(writer);
            jsonWriter.write(jsonArray);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
