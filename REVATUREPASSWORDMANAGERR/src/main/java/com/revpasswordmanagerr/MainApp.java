package com.revpasswordmanagerr;

import com.revpasswordmanager.dao.PasswordDAO;
import com.revpasswordmanager.dao.UserDAO;
import com.revpasswordmanager.model.PasswordEntry;
import com.revpasswordmanager.model.User;
import com.revpasswordmanager.util.EmailValidator;
import com.revpasswordmanager.util.OTPGenerator;
import com.revpasswordmanager.util.PasswordValidator;

import java.util.Scanner;
import java.util.List;
import com.revpasswordmanager.dao.SecurityQuestionDAO;
import com.revpasswordmanager.model.SecurityQuestion;
import java.util.List;



public class MainApp {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UserDAO userDAO = new UserDAO();
        PasswordDAO passwordDAO = new PasswordDAO();
        SecurityQuestionDAO sqDAO = new SecurityQuestionDAO();


        int loggedInUserId = 1; // For now we assume user_id = 1

        while (true) {

            System.out.println("\n********* REV PASSWORD MANAGER *********");
            System.out.println("1. Register");
            System.out.println("2. User Login");
            System.out.println("3. Add Password");
            System.out.println("4. View All Passwords");
            System.out.println("5. Search Password");
            System.out.println("6. Add Security Question");
            System.out.println("7. Manage Security Questions");
            System.out.println("8. Generate Verification Code (OTP)");
            System.out.println("9. Change Master Password");
            System.out.println("10. Forgot Password");

            System.out.println("11. Exit");

            System.out.print("Choose option: ");

            int choice = Integer.parseInt(sc.nextLine());

            if (choice == 1) {

                System.out.println("\nUser Registration");

                System.out.print("Enter Name: ");
                String name = sc.nextLine();

                String email;

                while (true) {

                    System.out.println("\nEnter a valid email like: example@gmail.com");
                    System.out.print("Enter Email: ");
                    email = sc.nextLine();

                    if (EmailValidator.isValidEmail(email)) {
                        break;
                    } else {
                        System.out.println("❌ Invalid email format! Try again.");
                    }
                }

                String password;

                while (true) {

                    System.out.println("\n" + PasswordValidator.getPasswordRules());
                    System.out.print("Enter Master Password: ");
                    password = sc.nextLine();

                    if (PasswordValidator.isValidPassword(password)) {
                        break;   // valid password → continue
                    } else {
                        System.out.println("❌ Weak password! Try again.");
                    }


                }


                boolean success = false;
                if (userDAO.emailExists(email)) {
                    System.out.println("❌ Email already registered! Try another.");
                } else {

                    User user = new User(name, email, password);
                    success = userDAO.registerUser(user);

                    System.out.println(success ? "✅ Registered!" : "❌ Failed!");
                }


                System.out.println(success ? "✅ Registered!" : "❌ Failed!");

            }
            else if (choice == 2) {

                System.out.println("\nUser Login");

                String email;

                while (true) {

                    System.out.println("\n" + EmailValidator.getEmailRules());
                    System.out.print("Enter Email: ");
                    email = sc.nextLine();

                    if (EmailValidator.isValidEmail(email)) {
                        break;
                    } else {
                        System.out.println("❌ Invalid email format! Try again.");
                    }
                }


                String password;

                while (true) {

                    System.out.println("\n" + PasswordValidator.getPasswordRules());
                    System.out.print("Enter Master Password: ");
                    password = sc.nextLine();

                    if (PasswordValidator.isValidPassword(password)) {
                        break;   // password is valid → move forward
                    } else {
                        System.out.println("❌ Weak password! Try again.");
                    }
                }

                int userId = userDAO.getUserIdByEmailAndPassword(email, password);

                if (userId != -1) {
                    loggedInUserId = userId;   // STORE real user ID
                    System.out.println("✅ Login Successful! Your user ID = " + loggedInUserId);
                } else {
                    System.out.println("❌ Invalid Email or Password!");
                }


            }
            else if (choice == 3) {

                System.out.println("\nAdd New Password");

                System.out.print("Enter Account Name (e.g., Gmail): ");
                String account = sc.nextLine();

                System.out.print("Enter Username: ");
                String username = sc.nextLine();

                System.out.print("Enter Password: ");
                String pwd = sc.nextLine();

                PasswordEntry entry =
                        new PasswordEntry(account, username, pwd);

                boolean added =
                        passwordDAO.addPassword(loggedInUserId, entry);

                System.out.println(
                        added ? "✅ Password saved!" : "❌ Failed to save!"
                );
            }

            else if (choice == 4) {

                System.out.println("\n=== Your Password Vault ===");

                List<String> passwords =
                        passwordDAO.getAllPasswords(loggedInUserId);

                if (passwords.isEmpty()) {
                    System.out.println("No passwords found.");
                } else {
                    for (String p : passwords) {
                        System.out.println(p);
                    }
                }
            }
            else if (choice == 11) {
                System.out.println("Goodbye!");
                break;
            }
            else if (choice == 5) {

                if (loggedInUserId == -1) {
                    System.out.println("❌ Please login first!");
                    continue;
                }

                System.out.print("Search keyword: ");
                String key = sc.nextLine();

                List<String> results =
                        passwordDAO.searchPassword(loggedInUserId, key);

                if (results.isEmpty()) {
                    System.out.println("No match found.");
                } else {
                    results.forEach(System.out::println);
                }
            }
            else if (choice == 6) {

                if (loggedInUserId == -1) {
                    System.out.println("❌ Please login first!");
                    continue;
                }

                System.out.println("\nChoose a question:");
                System.out.println("1. What is your pet name?");
                System.out.println("2. What is your favorite city?");
                System.out.println("3. What is your school name?");

                System.out.print("Enter choice (1/2/3): ");
                int q = Integer.parseInt(sc.nextLine());

                String question = switch (q) {
                    case 1 -> "What is your pet name?";
                    case 2 -> "What is your favorite city?";
                    default -> "What is your school name?";
                };

                System.out.print("Enter answer: ");
                String ans = sc.nextLine();

                SecurityQuestion sq =
                        new SecurityQuestion(loggedInUserId, question, ans);

                boolean ok = sqDAO.addQuestion(sq);
                System.out.println(ok ? "Question saved ✅" : "Failed ❌");
            }
            else if (choice == 7) {

                if (loggedInUserId == -1) {
                    System.out.println("❌ Please login first!");
                    continue;
                }

                List<String> qs = sqDAO.getQuestions(loggedInUserId);

                if (qs.isEmpty()) {
                    System.out.println("No questions found.");
                    continue;
                }

                qs.forEach(System.out::println);

                System.out.print("\nEnter question ID to update (or 0 to skip): ");
                int qid = Integer.parseInt(sc.nextLine());

                if (qid > 0) {
                    System.out.print("Enter new answer: ");
                    String newAns = sc.nextLine();

                    boolean ok = sqDAO.updateAnswer(qid, newAns);
                    System.out.println(ok ? "Updated ✅" : "Failed ❌");
                }

                System.out.print("Enter question ID to delete (or 0 to skip): ");
                int did = Integer.parseInt(sc.nextLine());

                if (did > 0) {
                    boolean ok = sqDAO.deleteQuestion(did);
                    System.out.println(ok ? "Deleted ✅" : "Failed ❌");
                }
            }
            else if (choice == 11) {

                if (loggedInUserId == -1) {
                    System.out.println("❌ Please login first!");
                    continue;
                }

                String otp = OTPGenerator.generateOTP();
                System.out.println("Your OTP: " + otp);
                System.out.println("Valid for 5 minutes only.");
            }
            else if (choice == 9) {

                if (loggedInUserId == -1) {
                    System.out.println("❌ Please login first!");
                    continue;
                }

                // Step 1: Verify old password
                System.out.print("Enter your current master password: ");
                String oldPwd = sc.nextLine();

                boolean valid = userDAO.loginUser(
                        userDAO.getEmailByUserId(loggedInUserId),  // helper we’ll add next
                        oldPwd
                );

                if (!valid) {
                    System.out.println("❌ Wrong current password!");
                    continue;
                }

                // Step 2: Generate OTP
                String otp = OTPGenerator.generateOTP();
                System.out.println("Your OTP: " + otp);
                System.out.println("Valid for 5 minutes only.");

                System.out.print("Enter OTP: ");
                String enteredOtp = sc.nextLine();

                if (!OTPGenerator.verifyOTP(enteredOtp)) {
                    System.out.println("❌ Invalid or expired OTP!");
                    continue;
                }

                // Step 3: Get new password (validated)
                String newPwd;

                while (true) {
                    System.out.println("\n" + PasswordValidator.getPasswordRules());
                    System.out.print("Enter new master password: ");
                    newPwd = sc.nextLine();

                    if (PasswordValidator.isValidPassword(newPwd)) {
                        break;
                    } else {
                        System.out.println("❌ Weak password! Try again.");
                    }
                }

                // Step 4: Update in database
                boolean ok = userDAO.updateMasterPassword(loggedInUserId, newPwd);
                System.out.println(ok ? "✅ Master password changed successfully!"
                        : "❌ Failed to change password.");
            }
            else if (choice == 10) {

                System.out.println("\n=== FORGOT PASSWORD ===");

                System.out.print("Enter your registered email: ");
                String email = sc.nextLine();

                int userId = userDAO.getUserIdByEmail(email);

                if (userId == -1) {
                    System.out.println("❌ Email not found!");
                    continue;
                }

                // Step 1: Show security question
                String question = sqDAO.getFirstQuestion(userId);

                if (question == null) {
                    System.out.println("❌ No security question found for this account!");
                    continue;
                }

                System.out.println("Security Question: " + question);
                System.out.print("Enter your answer: ");
                String answer = sc.nextLine();

                // Step 2: Verify answer
                boolean correct =
                        sqDAO.verifyAnswer(userId, question, answer);

                if (!correct) {
                    System.out.println("❌ Wrong answer!");
                    continue;
                }

                // Step 3: Generate OTP
                String otp = OTPGenerator.generateOTP();
                System.out.println("Your OTP: " + otp);
                System.out.println("Valid for 5 minutes only.");

                System.out.print("Enter OTP: ");
                String enteredOtp = sc.nextLine();

                if (!OTPGenerator.verifyOTP(enteredOtp)) {
                    System.out.println("❌ Invalid or expired OTP!");
                    continue;
                }

                // Step 4: Get new strong password
                String newPwd;

                while (true) {
                    System.out.println("\n" + PasswordValidator.getPasswordRules());
                    System.out.print("Enter new master password: ");
                    newPwd = sc.nextLine();

                    if (PasswordValidator.isValidPassword(newPwd)) {
                        break;
                    } else {
                        System.out.println("❌ Weak password! Try again.");
                    }
                }

                // Step 5: Update in DB
                boolean ok =
                        userDAO.updateMasterPassword(userId, newPwd);

                System.out.println(
                        ok ? "✅ Password reset successful!"
                                : "❌ Failed to reset password."
                );
            }

        }
    }
}
