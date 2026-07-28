## Introduction

This project builds an MCP (Model Context Protocol) Server directly with the official [MCP Java SDK 2.0.0](https://java.sdk.modelcontextprotocol.io/latest/overview/) and Spring Boot 4.1.0—without relying on Spring AI starters—gives you full control over the protocol execution and underlying transport.

## About the `McpStatelessSyncServer` bean

When Spring Boot processes the `@Configuration` class, the IoC container automatically calls your @Bean method, injecting the `HttpServletStreamableServerTransportProvider` and `CalculatorTool` as arguments to instantiate the server.

The integration happens inside the SDK's `.build()` method:
1. When `.build()` is called, the `McpStatelessSyncServer` internally registers its JSON-RPC request and notification handlers directly onto the provided `transport` object.

Because the `transport` is bound to the Servlet container via `ServletRegistrationBean`, it automatically routes incoming HTTP requests to those registered server handlers.

Once built, the server and transport are permanently wired together. It is declared as a @Bean simply to let Spring manage its lifecycle (ensuring it is initialized at startup and gracefully shut down), but no other components actually need to `@Autowired` it for the MCP protocol to operate successfully.

Note that the stateless servers don’t support message requests to the MCP client (e.g., elicitation, sampling, ping).

## Can I add tools dynamically after startup?

Yes. The `McpStatelessSyncServer` fully supports dynamic capability modifications at runtime.

The class provides an `.addTool()` and a `.removeTool()` method. Because you configured the server capabilities with `.tools(true)`, the server automatically supports the `notifications/tools/list_changed` protocol signal. When you add or remove a tool dynamically, the server can notify connected clients so they know to re-fetch the available tools.

You can inject the `McpStatelessSyncServer` bean into any Spring service or `@RestController` to add tools on the fly based on user requests. See `ToolManagementController` for an example of how to do this.

## About MCP 2026-07-28 Specification

The MCP Java SDK version 2.0.0 supports the MCP 2026-07-28 Specification. 

The key updates in v2.0.0 for the 2026-07-28 Specification is the stateless protocol support. 
- In microservice architectures, the stateless protocol simplifies operations by removing the burden of managing connection states on the server.
- State Management: Stateless and "on-demand." The client manages the lifecycle—starting and stopping the server session per request. This makes it highly efficient for horizontal scaling and handling many concurrent users without holding open resources.
