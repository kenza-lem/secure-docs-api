package ma.enset.securedocs.resource;

import java.time.Instant;

public record ResourceResponse(
        Long id, String title, String content, String owner, Instant createdAt, Instant updatedAt) {

    static ResourceResponse from(Resource resource) {
        return new ResourceResponse(
                resource.getId(),
                resource.getTitle(),
                resource.getContent(),
                resource.getOwner().getEmail(),
                resource.getCreatedAt(),
                resource.getUpdatedAt());
    }
}
