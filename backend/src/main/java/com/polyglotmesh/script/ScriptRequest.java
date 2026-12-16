package com.polyglotmesh.script;

import com.polyglotmesh.model.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ScriptRequest(
        @NotBlank(message = "name is required") @Size(max = 120) String name,
        @NotNull(message = "language is required") Language language,
        @NotBlank(message = "code must not be empty") @Size(max = 20000) String code) {
}
