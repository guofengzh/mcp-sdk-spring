package llms.devs.mcp.server.config;

import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpStatelessSyncServer;
import io.modelcontextprotocol.server.transport.HttpServletStatelessServerTransport;
import io.modelcontextprotocol.spec.McpSchema;
import llms.devs.mcp.server.tool.CalculatorTool;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class McpServerConfig {

    // Streamable HTTP uses a single unified endpoint for both GET (stream) and POST (messages)
    private static final String MCP_ENDPOINT = "/mcp";

    @Bean
    public HttpServletStatelessServerTransport streamableTransportProvider(JsonMapper jsonMapper) {
        return HttpServletStatelessServerTransport.builder()
                .jsonMapper(new JacksonMcpJsonMapper(jsonMapper))
                .messageEndpoint(MCP_ENDPOINT)
                .build();
    }

    @Bean
    public ServletRegistrationBean<HttpServletStatelessServerTransport> mcpServletRegistration(
            HttpServletStatelessServerTransport transport) {

        // Register the transport servlet to intercept all requests to /mcp
        // Add "/mcp/*" so the Servlet intercepts dynamic session paths
        ServletRegistrationBean<HttpServletStatelessServerTransport> registrationBean =
                new ServletRegistrationBean<>(transport, MCP_ENDPOINT, "/mcp/*");

        registrationBean.setLoadOnStartup(1);
        return registrationBean;
    }

    @Bean
    public McpStatelessSyncServer mcpSyncServer(
            HttpServletStatelessServerTransport transport,
            CalculatorTool calculatorTool) {

        // Build the sync MCP server identically to before, passing the new streamable transport
        return McpServer.sync(transport)
                .serverInfo("custom-spring-mcp-server", "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder()
                        .tools(true)
                        .build())
                .tools(calculatorTool.getCalculatorToolSpec())
                .build();
    }
}