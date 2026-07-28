package llms.devs.mcp.server.controller;

import io.modelcontextprotocol.server.McpStatelessServerFeatures;
import io.modelcontextprotocol.server.McpStatelessSyncServer;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tools")
public class ToolManagementController {

    private final McpStatelessSyncServer mcpSyncServer;

    // Inject the server bean we created in McpServerConfig
    public ToolManagementController(McpStatelessSyncServer mcpSyncServer) {
        this.mcpSyncServer = mcpSyncServer;
    }

    @PostMapping("/add-echo")
    public String addDynamicTool() {

        // Add to the running MCP server
        mcpSyncServer.addTool(createEchoTool());
        // Bonus
        mcpSyncServer.addResource(createSyncResourceSpecification());
        mcpSyncServer.addPrompt(createSyncPromptSpecification());

        return "Echo tool added successfully!";
    }

    private McpStatelessServerFeatures.SyncToolSpecification createEchoTool() {
        Map<String, Object> inputSchema = Map.of(
                "type", "object",
                "properties", Map.of(
                        "message", Map.of("type", "string", "description", "Message to echo")
                ),
                "required", List.of("message" )
        );


        // 2. Create Tool definition
        McpSchema.Tool tool = McpSchema.Tool.builder("echo", inputSchema)
                .description("Dynamically added tool that echoes a message back")
                .build();

        // 3. Define the handler/operation
        return new McpStatelessServerFeatures.SyncToolSpecification(
                tool,
                (exchange, request) -> {
                    String message = (String) request.arguments().get("message");

                    return McpSchema.CallToolResult.builder()
                            .addTextContent("Echo: " + message)
                            .build();
                }
        );
    }

    // Resources
    private McpStatelessServerFeatures.SyncResourceSpecification createSyncResourceSpecification() {
        return new McpStatelessServerFeatures.SyncResourceSpecification(
                McpSchema.Resource.builder("custom://resource", "name")
                        .description("description")
                        .mimeType("text/plain")
                        .build(),
                (exchange, request) -> {
                    // Resource read implementation
                    List<McpSchema.ResourceContents> contents = List.of(); // Mock implementation
                    return McpSchema.ReadResourceResult.builder(contents).build();
                }
        );
    }

    // Prompts
    private McpStatelessServerFeatures.SyncPromptSpecification createSyncPromptSpecification() {
        return new McpStatelessServerFeatures.SyncPromptSpecification(
                McpSchema.Prompt.builder("greeting")
                        .description("description")
                        .arguments(List.of(
                                McpSchema.PromptArgument.builder("name")
                                        .description("description")
                                        .required(true)
                                        .build()
                        ))
                        .build(),
                (exchange, request) -> {
                    // Prompt implementation
                    List<McpSchema.PromptMessage> messages = List.of(); // Mock implementation
                    String description = "description"; // Mock implementation
                    return McpSchema.GetPromptResult.builder(messages).description(description).build();
                }
        );
    }
}