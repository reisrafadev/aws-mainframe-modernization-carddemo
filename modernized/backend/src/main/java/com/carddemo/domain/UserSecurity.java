package com.carddemo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** SEC-USER-DATA (app/cpy/CSUSR01Y.cpy), the USRSEC VSAM file. */
@Entity
@Table(name = "user_security")
public class UserSecurity {

    public static final String TYPE_ADMIN = "A";
    public static final String TYPE_USER = "U";

    @Id
    @Column(name = "usr_id")
    private String usrId;
    private String firstName;
    private String lastName;
    private String passwordHash;
    private String usrType;

    public String getUsrId() { return usrId; }
    public void setUsrId(String usrId) { this.usrId = usrId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getUsrType() { return usrType; }
    public void setUsrType(String usrType) { this.usrType = usrType; }

    public boolean isAdmin() {
        return TYPE_ADMIN.equals(usrType);
    }
}
