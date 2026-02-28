package de.uni_bremen.cs.swp.bokerfi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Repräsentiert einen Benutzer der Anwendung (Mitarbeiter oder Admin).
 */
@Entity
@jakarta.persistence.Table(name = "app_user")
public class User extends DBEntity {

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String password;

    @Column(unique = true)
    private String personnelNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private boolean active = true;

    @Column
    private java.time.LocalDate birthDate;

    /**
     * Konstruktor für einen neuen Benutzer.
     *
     * @param email     Die E-Mail-Adresse.
     * @param firstName Der Vorname.
     * @param lastName  Der Nachname.
     * @param password  Das (gehashte) Passwort.
     * @param role      Die Rolle (z.B. ADMIN, EMPLOYEE).
     */
    public User(String email, String firstName, String lastName, String password, UserRole role) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
        this.role = role;
    }

    /**
     * Standard-Konstruktor.
     */
    public User() {
    }

    /**
     * Gibt die E-Mail-Adresse zurück.
     *
     * @return Die E-Mail.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Setzt die E-Mail-Adresse.
     *
     * @param email Die neue E-Mail.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gibt den Vornamen zurück.
     *
     * @return Der Vorname.
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Setzt den Vornamen.
     *
     * @param firstName Der neue Vorname.
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gibt den Nachnamen zurück.
     *
     * @return Der Nachname.
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Setzt den Nachnamen.
     *
     * @param lastName Der neue Nachname.
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gibt das Passwort (Hash) zurück.
     *
     * @return Das Passwort.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Setzt das Passwort.
     *
     * @param password Das neue Passwort (sollte gehasht sein).
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Gibt die Personalnummer zurück.
     *
     * @return Die Personalnummer.
     */
    public String getPersonnelNumber() {
        return personnelNumber;
    }

    /**
     * Setzt die Personalnummer.
     *
     * @param personnelNumber Die neue Personalnummer.
     */
    public void setPersonnelNumber(String personnelNumber) {
        this.personnelNumber = personnelNumber;
    }

    /**
     * Gibt die Rolle des Benutzers zurück.
     *
     * @return Die Rolle.
     */
    public UserRole getRole() {
        return role;
    }

    /**
     * Setzt die Rolle des Benutzers.
     *
     * @param role Die neue Rolle.
     */
    public void setRole(UserRole role) {
        this.role = role;
    }

    /**
     * Prüft, ob der Benutzer aktiv ist.
     *
     * @return true, wenn aktiv, sonst false.
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Setzt den Aktiv-Status des Benutzers.
     *
     * @param active true für aktiv, false für inaktiv.
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    public java.time.LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(java.time.LocalDate birthDate) {
        this.birthDate = birthDate;
    }

}
