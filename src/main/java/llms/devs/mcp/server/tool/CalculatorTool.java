package llms.devs.mcp.server.tool;

import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpStatelessServerFeatures;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class CalculatorTool {
    public McpStatelessServerFeatures.SyncToolSpecification  getCalculatorToolSpec() {
        Map<String, Object> inputSchema = Map.of(
                "type", "object",
                "properties", Map.of(
                        "operation", Map.of(
                                "type", "string",
                                "enum", List.of("add", "sub", "mul", "div"),
                                "description", "The math operation to perform"
                        ),
                        "a", Map.of("type", "number", "description", "First number"),
                        "b", Map.of("type", "number", "description", "Second number")
                ),
                "required", List.of("operation", "a", "b")
        );


        // 2. Create Tool definition
        McpSchema.Tool tool = McpSchema.Tool.builder("calculator", inputSchema)
                .description("Basic arithmetic operations")
                .build();

        // 3. Define the handler/operation
        return new McpStatelessServerFeatures.SyncToolSpecification(
                tool,
                (exchange, request) -> {
                    String op = (String) request.arguments().get("operation");
                    double a = ((Number) request.arguments().get("a")).doubleValue();
                    double b = ((Number) request.arguments().get("b")).doubleValue();

                    double result = switch (op) {
                        case "add" -> a + b;
                        case "sub" -> a - b;
                        case "mul" -> a * b;
                        case "div" -> a / b;
                        default -> throw new IllegalArgumentException("Unknown operation: " + op);
                    };

                    return McpSchema.CallToolResult.builder()
                            .addTextContent("Result: " + result)
                            .build();
                }
        );
    }
}