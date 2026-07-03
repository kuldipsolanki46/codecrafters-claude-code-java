import com.openai.client.OpenAIClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class AgentLoop {

    private final OpenAIClient client;
    ReadFileTool readFileTool = new ReadFileTool();

    public AgentLoop(OpenAIClient client) {
        this.client = client;
    }

    public void run(String prompt) throws Exception {

        List<Map<String, Object>> messages = new ArrayList<>();

        messages.add(Map.of(
                "role", "user",
                "content", prompt
        ));

        while (true) {

            ChatCompletionCreateParams.Builder builder =   ChatCompletionCreateParams.builder()
                                                            .model("anthropic/claude-haiku-4.5")
                                                            .addTool(readFileTool.readTool);

            for (var msg : messages) {
                if ("user".equals(msg.get("role"))) {
                    builder.addUserMessage((String) msg.get("content"));
                }
            }

            ChatCompletion response = client.chat()
                    .completions()
                    .create(builder.build());

            var message = response.choices().get(0).message();

            messages.add(Map.of(
                    "role", "assistant",
                    "content", message.content().orElse("")
            ));

            // NO TOOL CALL → FINAL ANSWER
            if (message.toolCalls().isEmpty()) {
                System.out.print(message.content().orElse(""));
                break;
            }

            ObjectMapper mapper = new ObjectMapper();

            for (var toolCall : message.toolCalls().get()) {

                String argsJson = toolCall.function().arguments();
                JsonNode args = mapper.readTree(argsJson);

                String filePath = args.get("file_path").asText();

                try {
                    String content = Files.readString(Path.of(filePath));
                    messages.add(Map.of(
                            "role", "user",
                            "content", content
                    ));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}