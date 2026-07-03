import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;


public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length < 2 || !"-p".equals(args[0])) {
            System.err.println("Usage: program -p <prompt>");
            System.exit(1);
        }

        String prompt = args[1];

        String apiKey = System.getenv("OPENROUTER_API_KEY");
        String baseUrl = System.getenv("OPENROUTER_BASE_URL");
        if (baseUrl == null || baseUrl.isEmpty()) {
            baseUrl = "https://openrouter.ai/api/v1";
        }

        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("OPENROUTER_API_KEY is not set");
        }

        OpenAIClient client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .build();

        AgentLoop agent = new AgentLoop(client);
        agent.run(prompt);

//
//        ReadFileTool readFileTool = new ReadFileTool();
//        ChatCompletion response =
//                client.chat()
//                        .completions()
//                        .create(
//                                ChatCompletionCreateParams.builder()
//                                        .model("anthropic/claude-haiku-4.5")
//                                        .addTool(readFileTool.readTool)
//                                        .addUserMessage(prompt)
//                                        .build());
//
//        if (response.choices().isEmpty()) {
//            throw new RuntimeException("no choices in response");
//        }
//
//        // You can use print statements as follows for debugging, they'll be visible
//        // when running tests.
//        System.err.println("Logs from your program will appear here!");
//
//        // TODO: Uncomment the line below to pass the first stage
//        var message = response.choices().get(0).message();
//
//        // CASE 1: TOOL CALL EXISTS
//        if (message.toolCalls().isPresent() && !message.toolCalls().get().isEmpty()) {
//
//            var toolCall = message.toolCalls().get().get(0);
//
//            String argsJson = toolCall.function().arguments();
//
//            try {
//                com.fasterxml.jackson.databind.ObjectMapper mapper =
//                        new com.fasterxml.jackson.databind.ObjectMapper();
//
//                com.fasterxml.jackson.databind.JsonNode toolArgs  =
//                        mapper.readTree(argsJson);
//
//                String filePath = toolArgs.get("file_path").asText();
//
//                String content = java.nio.file.Files.readString(
//                        java.nio.file.Path.of(filePath)
//                );
//
//                System.out.print(content);
//
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//
//        }
//        // CASE 2: NORMAL RESPONSE
//        else {
//            System.out.print(message.content().orElse(""));
//        }
    }
}
