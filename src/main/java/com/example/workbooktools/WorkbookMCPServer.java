package com.example.workbooktools;

import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;

public class WorkbookMCPServer {
    public static void main(String[] args){
        StdioServerTransportProvider transportProvider =
            new StdioServerTransportProvider(McpJsonDefaults.getMapper());
            /* get mapper set default and
            stdio is Standard io Server we are using here
            if we use http it is different but here we are using local server */

            var server = McpServer.sync(transportProvider)
            .capabilities(ServerCapabilities.builder().tools(true).resources(false, false).build())
            .serverInfo("workbook-tools", "0.0.1")
            .build();

            server.addTool(WorkbookTools.greetingTool());
            server.addTool(WorkbookTools.generateWorkbookTool());
            server.addTool(WorkbookTools.listWorkbooksTool());
            server.addTool(WorkbookTools.clearWorkbookTool());
            server.addResource(WorkbookResources.dummyResource());
            server.addResource(WorkbookResources.columnSpecSchemaResource());
            server.addResource(WorkbookResources.columnTypesGuideResource());
            server.addResourceTemplate(WorkbookResources.workbookFileInfoResource());

    }
}
