package com.ghost.ghost_integrations.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class KnowledgeSyncService {

    private final RestClient restClient;
    private final String notionToken;
    private final String notionDatabaseId;
    private final String obsidianVaultPath;

    public KnowledgeSyncService(
            RestClient.Builder builder,
            @Value("${integration.notion.token:}") String notionToken,
            @Value("${integration.notion.database-id:}") String notionDatabaseId,
            @Value("${integration.obsidian.vault-path:}") String obsidianVaultPath) {
        this.restClient = builder.build();
        this.notionToken = notionToken;
        this.notionDatabaseId = notionDatabaseId;
        this.obsidianVaultPath = obsidianVaultPath;
    }

    public Map<String, Object> save(String title, String content) {
        return Map.of(
                "obsidian", saveObsidian(title, content),
                "notion", saveNotion(title, content)
        );
    }

    private Map<String, Object> saveObsidian(String title, String content) {
        if (obsidianVaultPath == null || obsidianVaultPath.isBlank()) {
            return Map.of("status", "SKIPPED", "message", "OBSIDIAN_VAULT_PATH nao configurado.");
        }

        try {
            Path folder = Path.of(obsidianVaultPath, "GHOST");
            Files.createDirectories(folder);
            String safeTitle = safeName(title == null || title.isBlank() ? "ghost-note" : title);
            Path note = folder.resolve(safeTitle + ".md");
            String body = "# " + title + "\n\n" + LocalDateTime.now() + "\n\n" + content + "\n";
            Files.writeString(note, body, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            return Map.of("status", "SUCCESS", "path", note.toAbsolutePath().toString());
        } catch (Exception e) {
            return Map.of("status", "ERROR", "message", e.getMessage());
        }
    }

    private Map<String, Object> saveNotion(String title, String content) {
        if (notionToken == null || notionToken.isBlank() || notionDatabaseId == null || notionDatabaseId.isBlank()) {
            return Map.of("status", "SKIPPED", "message", "NOTION_TOKEN/NOTION_DATABASE_ID nao configurados.");
        }

        try {
            Map<String, Object> payload = Map.of(
                    "parent", Map.of("database_id", notionDatabaseId),
                    "properties", Map.of(
                            "Name", Map.of("title", List.of(Map.of("text", Map.of("content", title))))
                    ),
                    "children", List.of(Map.of(
                            "object", "block",
                            "type", "paragraph",
                            "paragraph", Map.of("rich_text", List.of(Map.of("text", Map.of("content", content))))
                    ))
            );

            Map<?, ?> response = restClient.post()
                    .uri("https://api.notion.com/v1/pages")
                    .header("Authorization", "Bearer " + notionToken)
                    .header("Notion-Version", "2022-06-28")
                    .body(payload)
                    .retrieve()
                    .body(Map.class);

            return Map.of("status", "SUCCESS", "id", response == null ? "" : String.valueOf(response.get("id")));
        } catch (Exception e) {
            return Map.of("status", "ERROR", "message", e.getMessage());
        }
    }

    private String safeName(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
