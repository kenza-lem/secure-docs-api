package ma.enset.securedocs.admin;

import java.util.List;
import ma.enset.securedocs.user.UserRepository;
import ma.enset.securedocs.user.UserResponse;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository users;

    public AdminController(UserRepository users) {
        this.users = users;
    }

    // VULN-02 (v1): the ADMIN role is not required, see SecurityConfig
    @GetMapping("/users")
    public List<UserResponse> listUsers() {
        return users.findAll(Sort.by("id")).stream().map(UserResponse::from).toList();
    }
}
