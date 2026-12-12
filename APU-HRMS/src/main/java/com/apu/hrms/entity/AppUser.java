package com.apu.hrms.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * A single user table holds all four roles (single-table strategy keeps the
 * login query trivial). Passwords are stored as salted SHA-256 hashes, never
 * in plain text - see com.apu.hrms.util.PasswordUtil.
 */
@Entity
@Table(name = "APP_USER", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"USERNAME"})
})
@NamedQueries({
    // LOWER() makes sign-in case-insensitive: "Staff1" and "staff1" both match.
    // It also stops two accounts differing only by case from being registered.
    @NamedQuery(name = "AppUser.findByUsername",
            query = "SELECT u FROM AppUser u WHERE LOWER(u.username) = :username AND u.active = TRUE"),
    @NamedQuery(name = "AppUser.findByRole",
            query = "SELECT u FROM AppUser u WHERE u.role = :role AND u.active = TRUE ORDER BY u.fullName"),
    @NamedQuery(name = "AppUser.findStaff",
            query = "SELECT u FROM AppUser u WHERE u.role <> com.apu.hrms.entity.Role.CUSTOMER AND u.active = TRUE ORDER BY u.role, u.fullName"),
    @NamedQuery(name = "AppUser.search",
            query = "SELECT u FROM AppUser u WHERE u.active = TRUE AND u.role = :role AND "
                  + "(LOWER(u.fullName) LIKE :kw OR LOWER(u.username) LIKE :kw OR u.icNumber LIKE :kw OR LOWER(u.email) LIKE :kw)")
})
public class AppUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Size(min = 4, max = 30)
    @Column(name = "USERNAME", nullable = false, length = 30)
    private String username;

    @NotNull
    @Column(name = "PASSWORD_HASH", nullable = false, length = 128)
    private String passwordHash;

    @NotNull
    @Size(min = 2, max = 80)
    @Column(name = "FULL_NAME", nullable = false, length = 80)
    private String fullName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "ROLE", nullable = false, length = 20)
    private Role role;

    @Column(name = "GENDER", length = 10)
    private String gender;

    @Pattern(regexp = "^01\\d-?\\d{7,8}$",
             message = "Phone must be a Malaysian mobile number, e.g. 012-3456789")
    @Column(name = "PHONE", length = 15)
    private String phone;

    @Pattern(regexp = "^\\d{6}-\\d{2}-\\d{4}$",
             message = "IC must follow the format 990101-14-5678")
    @Column(name = "IC_NUMBER", length = 14)
    private String icNumber;

    @Pattern(regexp = "^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$",
             message = "Invalid e-mail address")
    @Column(name = "EMAIL", length = 80)
    private String email;

    @Size(max = 255)
    @Column(name = "ADDRESS", length = 255)
    private String address;

    @Column(name = "ACTIVE", nullable = false)
    private boolean active = true;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT")
    private Date createdAt = new Date();

    public AppUser() {
    }

    public AppUser(String username, String passwordHash, String fullName, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
    }

    // ---------- getters / setters ----------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getIcNumber() { return icNumber; }
    public void setIcNumber(String icNumber) { this.icNumber = icNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getRoleLabel() {
        return role == null ? "" : role.name().replace('_', ' ');
    }

    @Override
    public int hashCode() {
        return (id != null ? id.hashCode() : 0);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof AppUser)) {
            return false;
        }
        AppUser other = (AppUser) object;
        return !((this.id == null && other.id != null)
                || (this.id != null && !this.id.equals(other.id)));
    }

    @Override
    public String toString() {
        return "com.apu.hrms.entity.AppUser[ id=" + id + ", username=" + username + " ]";
    }
}
