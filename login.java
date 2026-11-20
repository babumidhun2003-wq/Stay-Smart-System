import java.util.Scanner;

import model.User;
import exception.InvalidInputException;

public class login {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Creating User object
        User user = new User("admin", "1234");

        System.out.println("================================");
        System.out.println("       STAY SMART SYSTEM");
        System.out.println("================================");

        try {

            System.out.print("Enter Username: ");
            String username = sc.nextLine();

            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            // Username validation
            if (username.isEmpty()) {
                throw new InvalidInputException(
                    "Username cannot be empty!"
                );
            }

            // Password validation
            if (password.isEmpty()) {
                throw new InvalidInputException(
                    "Password cannot be empty!"
                );
            }

            // Password length validation
            if (password.length() < 4) {
                throw new InvalidInputException(
                    "Password must contain at least 4 characters!"
                );
            }

            // Authentication
            if (user.login(username, password)) {

                System.out.println("Login Successful!");
                System.out.println("Welcome to Stay Smart System");

            } else {

                throw new InvalidInputException(
                    "Invalid Username or Password!"
                );
            }

        } catch (InvalidInputException e) {

            System.out.println("Error: " + e.getMessage());

        } finally {

            sc.close();
        }
    }
}