package ma.enset.securedocs.resource;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResourceRepository extends JpaRepository<Resource, Long> {

    List<Resource> findByOwnerIdOrderById(Long ownerId);

    // V2 (V-04): parameterized search. The text is a bound parameter, never concatenated.
    @Query("SELECT r FROM Resource r WHERE r.owner.id = :userId"
            + " AND (LOWER(r.title) LIKE LOWER(CONCAT('%', :text, '%'))"
            + " OR LOWER(r.content) LIKE LOWER(CONCAT('%', :text, '%'))) ORDER BY r.id")
    List<Resource> search(@Param("userId") Long userId, @Param("text") String text);
}
