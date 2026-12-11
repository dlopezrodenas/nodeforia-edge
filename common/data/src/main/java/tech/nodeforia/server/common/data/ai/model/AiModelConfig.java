// SPDX-FileCopyrightText: Copyright The Thingsboard Authors
// SPDX-FileCopyrightText: Copyright The NodeForIA Authors
// SPDX-License-Identifier: Apache-2.0
package tech.nodeforia.server.common.data.ai.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.nodeforia.server.common.data.ai.model.chat.AmazonBedrockChatModelConfig;
import tech.nodeforia.server.common.data.ai.model.chat.AnthropicChatModelConfig;
import tech.nodeforia.server.common.data.ai.model.chat.AzureOpenAiChatModelConfig;
import tech.nodeforia.server.common.data.ai.model.chat.GitHubModelsChatModelConfig;
import tech.nodeforia.server.common.data.ai.model.chat.GoogleAiGeminiChatModelConfig;
import tech.nodeforia.server.common.data.ai.model.chat.GoogleVertexAiGeminiChatModelConfig;
import tech.nodeforia.server.common.data.ai.model.chat.MistralAiChatModelConfig;
import tech.nodeforia.server.common.data.ai.model.chat.OllamaChatModelConfig;
import tech.nodeforia.server.common.data.ai.model.chat.OpenAiChatModelConfig;
import tech.nodeforia.server.common.data.ai.provider.AiProvider;
import tech.nodeforia.server.common.data.ai.provider.AiProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.AmazonBedrockProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.AnthropicProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.AzureOpenAiProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.GitHubModelsProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.GoogleAiGeminiProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.GoogleVertexAiGeminiProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.MistralAiProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.OllamaProviderConfig;
import tech.nodeforia.server.common.data.ai.provider.OpenAiProviderConfig;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "provider",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = OpenAiChatModelConfig.class, name = "OPENAI"),
        @JsonSubTypes.Type(value = AzureOpenAiChatModelConfig.class, name = "AZURE_OPENAI"),
        @JsonSubTypes.Type(value = GoogleAiGeminiChatModelConfig.class, name = "GOOGLE_AI_GEMINI"),
        @JsonSubTypes.Type(value = GoogleVertexAiGeminiChatModelConfig.class, name = "GOOGLE_VERTEX_AI_GEMINI"),
        @JsonSubTypes.Type(value = MistralAiChatModelConfig.class, name = "MISTRAL_AI"),
        @JsonSubTypes.Type(value = AnthropicChatModelConfig.class, name = "ANTHROPIC"),
        @JsonSubTypes.Type(value = AmazonBedrockChatModelConfig.class, name = "AMAZON_BEDROCK"),
        @JsonSubTypes.Type(value = GitHubModelsChatModelConfig.class, name = "GITHUB_MODELS"),
        @JsonSubTypes.Type(value = OllamaChatModelConfig.class, name = "OLLAMA")
})
@Schema(
        name = "AiModelConfig",
        description = "Root configuration for AI models",
        discriminatorProperty = "provider",
        discriminatorMapping = {
                @DiscriminatorMapping(value = "OPENAI", schema = OpenAiChatModelConfig.class),
                @DiscriminatorMapping(value = "AZURE_OPENAI", schema = AzureOpenAiChatModelConfig.class),
                @DiscriminatorMapping(value = "GOOGLE_AI_GEMINI", schema = GoogleAiGeminiChatModelConfig.class),
                @DiscriminatorMapping(value = "GOOGLE_VERTEX_AI_GEMINI", schema = GoogleVertexAiGeminiChatModelConfig.class),
                @DiscriminatorMapping(value = "MISTRAL_AI", schema = MistralAiChatModelConfig.class),
                @DiscriminatorMapping(value = "ANTHROPIC", schema = AnthropicChatModelConfig.class),
                @DiscriminatorMapping(value = "AMAZON_BEDROCK", schema = AmazonBedrockChatModelConfig.class),
                @DiscriminatorMapping(value = "GITHUB_MODELS", schema = GitHubModelsChatModelConfig.class),
                @DiscriminatorMapping(value = "OLLAMA", schema = OllamaChatModelConfig.class)
        }
)
public interface AiModelConfig {

    @Schema(
            description = "AI Provider",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    AiProvider provider();

    @Schema(hidden = true)
    @JsonTypeInfo(
            use = JsonTypeInfo.Id.NAME,
            include = JsonTypeInfo.As.EXTERNAL_PROPERTY,
            property = "provider"
    )
    @JsonSubTypes({
            @JsonSubTypes.Type(value = OpenAiProviderConfig.class, name = "OPENAI"),
            @JsonSubTypes.Type(value = AzureOpenAiProviderConfig.class, name = "AZURE_OPENAI"),
            @JsonSubTypes.Type(value = GoogleAiGeminiProviderConfig.class, name = "GOOGLE_AI_GEMINI"),
            @JsonSubTypes.Type(value = GoogleVertexAiGeminiProviderConfig.class, name = "GOOGLE_VERTEX_AI_GEMINI"),
            @JsonSubTypes.Type(value = MistralAiProviderConfig.class, name = "MISTRAL_AI"),
            @JsonSubTypes.Type(value = AnthropicProviderConfig.class, name = "ANTHROPIC"),
            @JsonSubTypes.Type(value = AmazonBedrockProviderConfig.class, name = "AMAZON_BEDROCK"),
            @JsonSubTypes.Type(value = GitHubModelsProviderConfig.class, name = "GITHUB_MODELS"),
            @JsonSubTypes.Type(value = OllamaProviderConfig.class, name = "OLLAMA")
    })
    AiProviderConfig providerConfig();

    AiModelType modelType();

}
