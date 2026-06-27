package core.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request/Response POJO for User entity.
 * DRY: Single class serves both request and response (ignores unknown fields).
 * Uses builder-style setters for fluent construction.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserPayload {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("email")
    private String email;

    @JsonProperty("job")
    private String job;

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("updatedAt")
    private String updatedAt;

    // Builder-style factory
    public static UserPayload create() {
        return new UserPayload();
    }

    public UserPayload name(String name) {
        this.name = name;
        return this;
    }

    public UserPayload email(String email) {
        this.email = email;
        return this;
    }

    public UserPayload job(String job) {
        this.job = job;
        return this;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getJob() { return job; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }
}

