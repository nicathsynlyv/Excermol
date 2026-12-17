package com.example.Excermol.entity;

import com.example.Excermol.enums.AuthProvider;
import com.example.Excermol.enums.UserRole;
import com.example.Excermol.enums.UserStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
//setting page in de UserProfile ile eyni seydir
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ad boş ola bilmez")
    @Size(min = 2, max = 50, message = "Ad 2-50 simvol arasında olmalıdır")
    @Column(name = "full_name", nullable = false, length = 50)
    private String fullName;


    @Email(message = "Email formatı düzgün deyil")
    @NotBlank(message = "Email boş ola bilməz")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Şifrə boş ola bilməz")
    @Size(min = 6, message = "Şifrə minimum 6 simvol olmalıdır")
    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)  // ← bunu yaz
    private String password;


    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.USER;


    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Utility methods

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    //task entitysi ile elaqe
    @ManyToMany(mappedBy = "assignees")
    private Set<Task> tasks;

    //comments entitysi ile elaqe
    @OneToMany(mappedBy = "author")
    private Set<Comment> comments;

    //attachments entitysi ile elaqe
    @OneToMany(mappedBy = "uploadedBy")
    private Set<Attachment> attachments;

    //pipeline entitysi ile
    @ManyToMany(mappedBy = "assignees")
    private List<Pipeline> pipelines;

    //new changes person user elage
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Person> persons = new ArrayList<>();

    //  Company ilə əlaqə new changes
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Company> companies = new ArrayList<>();

    //new changes compaign user relation
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Campaign> campaigns;

    //form ile
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Form> forms = new ArrayList<>();


//    oauth2 elave edende bunu elave etdim cunki kim google ile kim facebook ile kim de localdan giris etdiyini bilmek ucun
    @Enumerated(EnumType.STRING)
    @Column(name = "auth_provider")
    private AuthProvider authProvider = AuthProvider.LOCAL;


}
//.