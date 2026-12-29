package ma.enset.securedocs.resource;

import jakarta.persistence.EntityManager;
import java.util.List;
import ma.enset.securedocs.user.User;
import ma.enset.securedocs.user.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ResourceService {

    private final ResourceRepository resources;
    private final UserRepository users;
    private final EntityManager entityManager;

    public ResourceService(ResourceRepository resources, UserRepository users, EntityManager entityManager) {
        this.resources = resources;
        this.users = users;
        this.entityManager = entityManager;
    }

    /** A USER lists their own documents, an ADMIN lists all of them. */
    public List<ResourceResponse> list(Long userId, boolean admin) {
        List<Resource> found = admin
                ? resources.findAll(Sort.by("id"))
                : resources.findByOwnerIdOrderById(userId);
        return found.stream().map(ResourceResponse::from).toList();
    }

    /** Searches the title and content of the caller's own documents. */
    @SuppressWarnings("unchecked")
    public List<ResourceResponse> search(Long userId, String text) {
        // VULN-03 (v1): user input is concatenated into the SQL query
        String sql = "SELECT id, title, content, owner_id, created_at, updated_at FROM resources"
                + " WHERE owner_id = " + userId
                + " AND (title ILIKE '%" + text + "%' OR content ILIKE '%" + text + "%')";
        List<Resource> found = entityManager.createNativeQuery(sql, Resource.class).getResultList();
        return found.stream().map(ResourceResponse::from).toList();
    }

    public ResourceResponse get(Long id) {
        return ResourceResponse.from(find(id));
    }

    public ResourceResponse create(Long userId, ResourceRequest request) {
        User owner = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown user"));
        return ResourceResponse.from(resources.save(new Resource(request.title(), request.content(), owner)));
    }

    public ResourceResponse update(Long id, ResourceRequest request) {
        Resource resource = find(id);
        resource.update(request.title(), request.content());
        return ResourceResponse.from(resource);
    }

    public void delete(Long id) {
        resources.delete(find(id));
    }

    // VULN-01 (v1): the owner is never checked, any user can reach any document by its id
    private Resource find(Long id) {
        return resources.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found"));
    }
}
