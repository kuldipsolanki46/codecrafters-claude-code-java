import com.openai.core.JsonValue;
import com.openai.models.FunctionDefinition;
import com.openai.models.FunctionParameters;
import com.openai.models.chat.completions.ChatCompletionTool;

import java.util.List;
import java.util.Map;

public class BashTool {
    ChatCompletionTool bashTool =
            ChatCompletionTool.builder()
                    .type(JsonValue.from("function"))
                    .function(
                            FunctionDefinition.builder()
                                    .name("Bash")
                                    .description("Execute a bash command and return the output")
                                    .parameters(
                                            FunctionParameters.builder()
                                                    .putAdditionalProperty(
                                                            "type", JsonValue.from("object"))
                                                    .putAdditionalProperty(
                                                            "properties",
                                                            JsonValue.from(
                                                                    Map.of(
                                                                            "command",
                                                                            Map.of(
                                                                                    "type",
                                                                                    "string",
                                                                                    "description",
                                                                                    "The bash command to execute"))))
                                                    .putAdditionalProperty(
                                                            "required",
                                                            JsonValue.from(List.of("command")))
                                                    .build())
                                    .build())
                    .build();
}
