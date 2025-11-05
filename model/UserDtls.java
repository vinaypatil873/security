package com.sidbi.onlinepan.security.model;

import com.sidbi.onlinepan.security.annotations.NullOrNotBlank;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Data
@Setter
@Getter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "USER_DETAILS")
public class UserDtls {

    public UserDtls(UserDtls user) {
        id = user.getId();
        username = user.getUsername();
        password = user.getPassword();
        active = user.getActive();
        roles = user.getRoles();
        clientId = user.getClientId();
        pass = user.getPass();
    }

    @Id
    @Column(name = "user_id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", allocationSize = 1)
    private Long id;

    @Column(name = "username", unique = true)
    @NullOrNotBlank(message = "Username can not be blank")
    private String username;

    @Column(name = "password")
    @NotNull(message = "Password cannot be null")
    private String password;

    @Column(name = "is_active", nullable = false)
    private Boolean active;

    @Column(name = "client_Id", nullable = false)
    private String clientId;

    @Column(name = "act_pass")
    private String pass;

    @ManyToMany(fetch = FetchType.EAGER, cascade = { CascadeType.MERGE})
    @JoinTable(name = "user_authority", joinColumns = {
            @JoinColumn(name = "user_id", referencedColumnName = "user_id")}, inverseJoinColumns = {
            @JoinColumn(name = "role_id", referencedColumnName = "role_id")})
    private Set<Role> roles = new HashSet<>();


}
