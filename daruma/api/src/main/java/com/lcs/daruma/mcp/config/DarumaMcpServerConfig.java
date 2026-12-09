package com.lcs.daruma.mcp.config;

import com.lcs.daruma.mcp.controller.DarumaMcpRoutes;
import com.lcs.daruma.mcp.tool.DarumaTool;
import com.lcs.daruma.mcp.tool.DarumaToolSet;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.ToolAnnotations;
import java.util.List;
import org.springframework.ai.mcp.server.webmvc.transport.WebMvcStreamableServerTransportProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;
import tools.jackson.databind.json.JsonMapper;

/**
 * Daruma's own MCP server, a second one beside findraco's at {@code /mcp}. Neither its transport nor the server is a
 * bean (a bean of either type would make Spring AI's auto-configuration back off and break findraco's {@code /mcp});
 * a holder of ours keeps them and closes the server with the context, and only a router function, under its own
 * name, is exposed. Its tools are specifications, never {@code @McpTool}: Spring AI registers every annotated bean
 * on findraco's server.
 */
@Configuration(proxyBeanMethods = false)
public class DarumaMcpServerConfig {

    private static final String SERVER_NAME = "daruma";
    private static final String SERVER_VERSION = "0.1";

    /** Holds the server so the context closes it; its type is ours, so no MCP auto-configuration condition sees it. */
    public static final class DarumaMcpServer implements AutoCloseable {

        private final WebMvcStreamableServerTransportProvider transport;
        private final McpSyncServer server;

        DarumaMcpServer(WebMvcStreamableServerTransportProvider transport, McpSyncServer server) {
            this.transport = transport;
            this.server = server;
        }

        RouterFunction<ServerResponse> routerFunction() {
            return transport.getRouterFunction();
        }

        @Override
        public void close() {
            server.closeGracefully();
        }
    }

    @Bean
    public DarumaToolScopes darumaToolScopes(List<DarumaToolSet> toolSets) {
        return DarumaToolScopes.of(toolSets);
    }

    @Bean
    public DarumaMcpServer darumaMcpServer(List<DarumaToolSet> toolSets) {
        McpJsonMapper json = new JacksonMcpJsonMapper(JsonMapper.builder().build());
        WebMvcStreamableServerTransportProvider transport = WebMvcStreamableServerTransportProvider.builder()
                .jsonMapper(json)
                .mcpEndpoint(DarumaMcpRoutes.MCP)
                .build();
        List<SyncToolSpecification> specifications = toolSets.stream()
                .flatMap(set -> set.tools().stream())
                .map(tool -> specification(tool, json))
                .toList();
        McpSyncServer server = McpServer.sync(transport)
                .serverInfo(SERVER_NAME, SERVER_VERSION)
                .capabilities(
                        McpSchema.ServerCapabilities.builder().tools(false).build())
                .jsonMapper(json)
                // The tool runner reads the caller from the security context of the request thread.
                .immediateExecution(true)
                .tools(specifications)
                .build();
        return new DarumaMcpServer(transport, server);
    }

    @Bean
    public RouterFunction<ServerResponse> darumaMcpRouterFunction(DarumaMcpServer server) {
        return server.routerFunction();
    }

    private static SyncToolSpecification specification(DarumaTool tool, McpJsonMapper json) {
        return SyncToolSpecification.builder()
                .tool(McpSchema.Tool.builder(tool.name(), json, tool.inputSchema())
                        .title(tool.title())
                        .description(tool.description())
                        .annotations(ToolAnnotations.builder()
                                .readOnlyHint(tool.readOnly())
                                .openWorldHint(false)
                                .build())
                        .build())
                .callHandler((exchange, request) -> tool.handler().handle(request.arguments()))
                .build();
    }
}
