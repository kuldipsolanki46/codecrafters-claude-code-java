import com.openai.client.OpenAIClient;
import com.openai.models.chat.completions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class AgentLoop {

    private final OpenAIClient client;
    ReadFileTool readFileTool = new ReadFileTool();
    WriteFileTool writeFileTool = new WriteFileTool();

    public AgentLoop(OpenAIClient client) {
        this.client = client;
    }

    public void run(String prompt) throws Exception {

        // Keep a list of actual SDK message parameters, starting with the prompt
        List<ChatCompletionMessageParam> messages = new ArrayList<>();
        messages.add(ChatCompletionMessageParam.ofUser(
                ChatCompletionUserMessageParam.builder().content(prompt).build()
        ));

        while (true) {
            // 1. Pass the entire message history into the builder
            ChatCompletionCreateParams request = ChatCompletionCreateParams.builder()
                    .model("anthropic/claude-haiku-4.5")
                    .addTool(readFileTool.readTool)
                    .addTool(writeFileTool.writeTool)
                    .messages(messages) // Add all messages at once!
                    .build();

            ChatCompletion response = client.chat().completions().create(request);
            var message = response.choices().get(0).message();

            // 2. If there are NO tool calls, we have our final answer.
            if (message.toolCalls().isEmpty()) {
                System.out.print(message.content().orElse(""));
                break;
            }

            // 3. If there ARE tool calls, we MUST add the assistant's message to the history
            ChatCompletionAssistantMessageParam.Builder assistantBuilder = ChatCompletionAssistantMessageParam.builder();

            if (message.content().isPresent()) {
                assistantBuilder.content(message.content().get());
            }
            if (message.toolCalls().isPresent()) {
                assistantBuilder.toolCalls(message.toolCalls().get());
            }

            messages.add(ChatCompletionMessageParam.ofAssistant(assistantBuilder.build()));

            ObjectMapper mapper = new ObjectMapper();

            // 4. Process each tool call and append the results as TOOL messages
            for (var toolCall : message.toolCalls().get()) {

                String name = toolCall.function().name();
                String argsJson = toolCall.function().arguments();
                JsonNode args = mapper.readTree(argsJson);

                try {

                    // =========================
                    // READ TOOL
                    // =========================
                    if ("Read".equals(name)) {

                        String filePath = args.get("file_path").asText();
                        String content = Files.readString(Path.of(filePath));

                        messages.add(ChatCompletionMessageParam.ofTool(
                                ChatCompletionToolMessageParam.builder()
                                        .toolCallId(toolCall.id())
                                        .content(content)
                                        .build()
                        ));
                    }

                    // =========================
                    // WRITE TOOL
                    // =========================
                    else if ("Write".equals(name)) {

                        String filePath = args.get("file_path").asText();
                        String content = args.get("content").asText();

                        // create parent dirs if needed (important in tests)
                        Path path = Path.of(filePath);
                        Files.createDirectories(path.getParent());

                        // write file (overwrite if exists)
                        Files.writeString(path, content);

                        messages.add(ChatCompletionMessageParam.ofTool(
                                ChatCompletionToolMessageParam.builder()
                                        .toolCallId(toolCall.id())
                                        .content("written")
                                        .build()
                        ));
                    }

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}