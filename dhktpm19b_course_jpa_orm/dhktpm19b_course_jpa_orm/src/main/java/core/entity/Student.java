package core.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = {"enrollments"})
@SuperBuilder

@Entity
@DiscriminatorValue("STUDENT")
public class Student extends Person {
    private LocalDateTime enrollmentDate;

    @OneToMany(mappedBy = "student")
    private Set<Enrollment> enrollments;
}
