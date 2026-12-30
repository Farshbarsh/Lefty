package lefty.service;

import lefty.exceptions.AuthException;
import lefty.model.User;
import lefty.repository.UserRep;

public class AuthService {
    private UserRep userRepository;

    public AuthService(UserRep userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String firstName, String lastName, String username,
                         String email, String password, String repeatPassword)
            throws AuthException {

        if (firstName.isBlank() || lastName.isBlank() || username.isBlank()
                || email.isBlank() || password.isBlank() || repeatPassword.isBlank()) {
            throw new AuthException("Bitte alle Felder ausfüllen.");
        }

        if (firstName.contains(";") || lastName.contains(";")
                || username.contains(";") || email.contains(";") || password.contains(";")) {
            throw new AuthException("Das Zeichen ';' ist nicht erlaubt.");
        }

        if (!email.contains("@") || !email.contains(".")) {
            throw new AuthException("Bitte eine gültige E-Mail-Adresse eingeben.");
        }

        if (password.length() < 6) {
            throw new AuthException("Das Passwort muss mindestens 6 Zeichen lang sein.");
        }

        if (!password.equals(repeatPassword)) {
            throw new AuthException("Die Passwörter stimmen nicht überein.");
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        if (userRepository.existsByUsername(cleanUsername)) {
            throw new AuthException("Dieser Benutzername ist bereits vergeben.");
        }

        if (userRepository.existsByEmail(cleanEmail)) {
            throw new AuthException("Diese E-Mail-Adresse wird bereits verwendet.");
        }

        User newUser = new User(firstName.trim(), lastName.trim(), cleanUsername, cleanEmail, password);
        userRepository.save(newUser);
        return newUser;
    }
    public User login(String usernameOrEmail, String password) throws AuthException {
        if (usernameOrEmail.isBlank() || password.isBlank()) {
            throw new AuthException("Bitte E-Mail/Benutzername und Passwort eingeben.");
        }

        User user = userRepository.findByUsernameOrEmail(usernameOrEmail.trim());

        if (user == null || !user.getPassword().equals(password)) {
            throw new AuthException("Benutzername/E-Mail oder Passwort ist falsch.");
        }

        return user;
    }
}
