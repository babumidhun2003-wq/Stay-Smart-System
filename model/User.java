package model;
import service.UserOperations;

public class User implements UserOperations {

    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @Override
    public boolean login(String username, String password) {
        return this.username.equals(username)
                && this.password.equals(password);
    }
}