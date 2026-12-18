/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package step.learning.java231web.data.models;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author vira
 */
public class UserSignupFormModel {
    private String name;
private String email;
private String login;
private String password;

public static UserSignupFormModel fromRequest(HttpServletRequest req)
{
    return new UserSignupFormModel()
        .setEmail(req.getParameter("email"))
        .setLogin(req.getParameter("login"))
        .setName(req.getParameter("name"))
        .setPassword(req.getParameter("password"));
}
  public Map<String, String> validate() {
        Map<String, String> errors = new LinkedHashMap<>();

        if (name == null || name.isBlank()) {
            errors.put("name", "Name is required");
        }
        else if (name.trim().length() < 2) {
            errors.put("name", "Name must contain at least 2 characters");
        }
        else if (name.length() > 64) {
            errors.put("name", "Name must contain at most 64 characters");
        }

        if (email == null || email.isBlank()) {
            errors.put("email", "Email is required");
        }
        else if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            errors.put("email", "Invalid email format");
        }
        else if (email.length() > 128) {
            errors.put("email", "Email must contain at most 128 characters");
        }

        if (login == null || login.isBlank()) {
            errors.put("login", "Login is required");
        }
        else if (login.length() < 3) {
            errors.put("login", "Login must contain at least 3 characters");
        }
        else if (login.length() > 64) {
            errors.put("login", "Login must contain at most 64 characters");
        }
        else if (!login.matches("^[A-Za-z0-9_.-]+$")) {
            errors.put(
                    "login",
                    "Login may contain only letters, numbers, _, . and -"
            );
        }

        if (password == null || password.isBlank()) {
            errors.put("password", "Password is required");
        }
        else if (password.length() < 6) {
            errors.put(
                    "password",
                    "Password must contain at least 6 characters"
            );
        }

        return errors;
    }

    public boolean isValid() {
        return validate().isEmpty();
    }
    public UserSignupFormModel setName(String name) {
        this.name = name;
        return this;
    }

    public UserSignupFormModel setEmail(String email) {
        this.email = email;
                return this;

    }

    public UserSignupFormModel setLogin(String login) {
        this.login = login;
                return this;

    }

    public UserSignupFormModel setPassword(String password) {
        this.password = password;
                return this;

    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }
}
