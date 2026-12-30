package ma.enset.securedocs.resource;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService service;

    public ResourceController(ResourceService service) {
        this.service = service;
    }

    @GetMapping
    public List<ResourceResponse> list(
            @AuthenticationPrincipal Jwt jwt, @RequestParam(name = "q", required = false) String q) {
        if (q != null && !q.isBlank()) {
            return service.search(userId(jwt), q);
        }
        return service.list(userId(jwt), "ADMIN".equals(jwt.getClaimAsString("role")));
    }

    @GetMapping("/{id}")
    public ResourceResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id) {
        return service.get(id, userId(jwt), isAdmin(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ResourceRequest request) {
        return service.create(userId(jwt), request);
    }

    @PutMapping("/{id}")
    public ResourceResponse update(
            @AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id, @Valid @RequestBody ResourceRequest request) {
        return service.update(id, userId(jwt), isAdmin(jwt), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") Long id) {
        service.delete(id, userId(jwt), isAdmin(jwt));
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    private static boolean isAdmin(Jwt jwt) {
        return "ADMIN".equals(jwt.getClaimAsString("role"));
    }
}
