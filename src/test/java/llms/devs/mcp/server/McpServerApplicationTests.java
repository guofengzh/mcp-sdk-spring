package llms.devs.mcp.server;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

// Start the real embedded Tomcat server on a random port so native Servlets initialize
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class McpServerApplicationTests {

    // Inject the random port assigned by Spring Boot
    @LocalServerPort
    private int port;

    @Test
    @DisplayName("Should initialize session and return registered tools via McpSyncClient")
    void testListTools() {
        // 1. Construct the base URL configured in ServletRegistrationBean
        String baseUrl = "http://localhost:" + port;

        // 2. Initialize the client transport using the standard Java HttpClient
        // This automatically handles the GET stream and POST endpoint discovery
        //HttpClientSseClientTransport transport = new HttpClientSseClientTransport(baseUrl);
        McpClientTransport transport = HttpClientStreamableHttpTransport
                .builder(baseUrl)
                // TODO: OAuth2 Client
                //.httpRequestCustomizer(requestBuilder -> {
                //    requestBuilder.header("Authorization", "Bearer " + yourAuthToken);
                //})
                .endpoint("/mcp")
                .build();

        // 3. Build the synchronous MCP client
        // Building the client automatically performs the 'initialize' handshake with the server

        try (McpSyncClient client = McpClient.sync(transport)
                .clientInfo(McpSchema.Implementation.builder("spring-boot-test-client", "1.0.0").build())
                .requestTimeout(Duration.ofSeconds(10))
                .build()) {
            // 4. Fetch the tools exposed by the server via standard MCP protocol
            McpSchema.ListToolsResult toolsResult = client.listTools();

            // 5. Assert the tool registry matches what we provided in CalculatorTool
            assertThat(toolsResult).isNotNull();
            assertThat(toolsResult.tools()).isNotNull();
            assertThat(toolsResult.tools()).hasSize(1);

            McpSchema.Tool calculateTool = toolsResult.tools().getFirst();
            assertThat(calculateTool.name()).isEqualTo("calculator");
            assertThat(calculateTool.description()).contains("Basic arithmetic operations");

        }
    }
}