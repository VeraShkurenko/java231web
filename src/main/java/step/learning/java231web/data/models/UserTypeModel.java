package step.learning.java231web.data.models;

/**
 * Дані користувача для фронтенду (UserType), відповідь на GET /user.
 * token - id доступу (user_accesses), який далі передається як Bearer
 * @author vira
 */
public class UserTypeModel {
    private String name;
    private String email;
    private String login;
    private String imageUrl;
    private String address;
    private String dob;
    private String token;

    public String getName() {
        return name;
    }

    public UserTypeModel setName(String name) {
        this.name = name;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public UserTypeModel setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getLogin() {
        return login;
    }

    public UserTypeModel setLogin(String login) {
        this.login = login;
        return this;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public UserTypeModel setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        return this;
    }

    public String getAddress() {
        return address;
    }

    public UserTypeModel setAddress(String address) {
        this.address = address;
        return this;
    }

    public String getDob() {
        return dob;
    }

    public UserTypeModel setDob(String dob) {
        this.dob = dob;
        return this;
    }

    public String getToken() {
        return token;
    }

    public UserTypeModel setToken(String token) {
        this.token = token;
        return this;
    }
}
