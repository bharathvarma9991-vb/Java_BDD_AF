package core.api.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * Request/Response POJO for User entity.
 * DRY: Single class serves both request and response.
 * Lombok eliminates all boilerplate (getters, setters, toString, equals, hashCode).
 * @Accessors(fluent=true) enables builder-style: UserPayload.create().name("x").job("y")
 */
@Data
@NoArgsConstructor
@Accessors(fluent = true, chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserPayload {

    private String id;
    private String name;
    private String email;
    private String job;
    private String createdAt;
    private String updatedAt;

    public static UserPayload create() {
        return new UserPayload();
    }
}
