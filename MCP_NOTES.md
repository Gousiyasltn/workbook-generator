# Workbook MCP Server Notes

## What this project does

This Java project generates `.xlsx` workbooks from column definitions supplied through Model Context Protocol (MCP) tools. Apache POI creates the workbook, while the MCP Java SDK exposes the generator and workbook-management operations to an MCP client such as MCP Inspector.

## MCP concepts used here

- **MCP server:** The application started by `WorkbookMCPServer`.
- **Tool:** A named operation the MCP client can discover and call. Each tool has a description, an input JSON Schema, and a call handler.
- **Tool list:** MCP clients request `tools/list` to discover available tools. A tool with an invalid schema may fail during registration and prevent later tools from being added.
- **stdio transport:** This server exchanges MCP messages over standard input and output. The client launches the Java process; it is not an HTTP server.
- **Input schema:** JSON Schema describing the arguments a client should send. Tool schema strings must be valid JSON.
- **Structured result:** `generate_workbook` returns a file path and row count as structured content, as well as a readable text message.

## Server startup and registration

`WorkbookMCPServer` configures the stdio transport, advertises tool support, and registers these tools:

| Tool | Purpose |
| --- | --- |
| `get_greeting` | Returns a greeting for a supplied name. |
| `generate_workbook` | Generates a workbook from a filename, row count, and column specifications. |
| `list_workbooks` | Lists `.xlsx` files in the output directory. |
| `clear_workbooks` | Deletes `.xlsx` files in the output directory. |

The `.mcp.json` file configures an MCP client to launch the server using Maven. The `exec-maven-plugin` in `pom.xml` identifies `WorkbookMCPServer` as the Java entry point; the MCP SDK dependency supplies the server and stdio transport APIs.

The server also provides MCP resources: a column-spec schema, a column-types guide, and a placeholder resource. Its `workbook-tools://workbooks/{fileName}` resource template exposes generated workbook contents as CSV.

## Generating a workbook

Call `generate_workbook` with:

- `fileName`: destination filename; `.xlsx` is added if omitted.
- `rowCount`: number of data rows.
- `columns`: a non-empty array of column definitions.
- `seed` (optional): makes random data reproducible.

Supported column types and their fields:

| Type | Additional fields |
| --- | --- |
| `text` | Optional `words` array. |
| `integer` | `min` and `max`. |
| `decimal` | `min` and `max`. |
| `date` | `start` and `end` in `YYYY-MM-DD` form. |
| `choice` | `options` array. |

Any column can also include optional `blankProbability`, from `0` to `1`.

Example `columns` value for MCP Inspector:

```json
[
  {
    "header": "Name",
    "type": "text",
    "words": ["Avery", "Jordan", "Taylor"]
  },
  {
    "header": "Age",
    "type": "integer",
    "min": 18,
    "max": 65
  },
  {
    "header": "Join Date",
    "type": "date",
    "start": "2023-01-01",
    "end": "2025-12-31"
  },
  {
    "header": "Department",
    "type": "choice",
    "options": ["Sales", "Engineering", "Support"]
  }
]
```

In addition to `columns`, provide `fileName` and `rowCount` in the tool arguments.

## Output location and opening the file

The default output directory is `generated-workbooks`, relative to the server process's working directory. The `workbook.output.dir` Java system property can override it. The generator creates the directory if needed and reports the resulting path.

Use `list_workbooks` to find generated filenames. Open the reported `.xlsx` file in Excel or another spreadsheet application. VS Code can open the file, but generally needs an installed spreadsheet-viewer extension to display workbook cells.

## Troubleshooting tool visibility

If MCP Inspector only shows some tools:

1. Check the server process output for startup or schema errors.
2. Ensure every tool's input schema is valid JSON.
3. Restart or reconnect the Inspector after changing or registering tools.
4. Send `tools/list` and check whether all expected tool names are returned.

**Issue found and fixed:** the `fileName` property in the `generate_workbook` input schema had an unquoted `description` key, making the schema invalid JSON. It has been corrected. The server was then checked with an MCP `tools/list` request, which returned all four tools.
