import com.openai.core.JsonValue;
import com.openai.models.FunctionDefinition;
import com.openai.models.FunctionParameters;
import com.openai.models.chat.completions.ChatCompletionTool;

import java.util.List;
import java.util.Map;

public class WriteFileTool {
    ChatCompletionTool writeTool =
            ChatCompletionTool.builder()
                    .type(JsonValue.from("function"))
                    .function(
                            FunctionDefinition.builder()
                                    .name("Write")
                                    .description("Write content to a file")
                                    .parameters(
                                            FunctionParameters.builder()
                                                    .putAdditionalProperty(
                                                            "type", JsonValue.from("object"))
                                                    .putAdditionalProperty(
                                                            "properties",
                                                            JsonValue.from(
                                                                    Map.of(
                                                                            "file_path",
                                                                            Map.of(
                                                                                    "type",
                                                                                    "string",
                                                                                    "description",
                                                                                    "The path to the file to write"),
                                                                            "content",
                                                                            Map.of(
                                                                                    "type",
                                                                                    "string",
                                                                                    "description",
                                                                                    "The content to write to the file"))))
                                                    .putAdditionalProperty(
                                                            "required",
                                                            JsonValue.from(
                                                                    List.of("file_path", "content")))
                                                    .build())
                                    .build())
                    .build();
}
