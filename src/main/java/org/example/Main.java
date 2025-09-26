package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import org.example.dao.UserDAO;
import org.example.model.User;
import org.example.model.Book;
import org.example.dao.BookDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final UserDAO userDAO = new UserDAO();
    private static final BookDAO bookDAO = new BookDAO();

    public static void main(String[] args) throws SQLException {
        System.out.println("=== Welcome to Library Management System ===");
        User currentUser = null;
        
        while (currentUser == null) {
            System.out.println("1. Register\n2. Login\nChoose option:");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                System.out.print("Enter username: ");
                String u = sc.nextLine();
                System.out.print("Enter password: ");
                String p = sc.nextLine();
                if (userDAO.registerUser(u, p)) System.out.println("....Registered successfully!");
            } else if (choice == 2) {
                System.out.print("Username: ");
                String u = sc.nextLine();
                System.out.print("Password: ");
                String p = sc.nextLine();
                currentUser = userDAO.loginUser(u, p);
                if (currentUser == null) System.out.println("....Invalid credentials.");
                else System.out.println("....Login successful. Welcome " + currentUser.getUsername());
            }
        }

        while (true) {
            System.out.println("\n1. View Books\n2. Borrow Book\n3. Return Book\n4. Logout");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                List<Book> books = bookDAO.getAllBooks();
                books.forEach(b -> System.out.println(
                        b.getId() + " | " + b.getTitle() + " | " + b.getAuthor() + " | " + (b.isAvailable() ? "Available" : "Borrowed")
                ));
            } else if (ch == 2) {
                System.out.print("Enter Book ID to borrow: ");
                int bookId = sc.nextInt();
                if (bookDAO.borrowBook(bookId, currentUser.getId()))
                    System.out.println("....Borrowed successfully!");
                else System.out.println("....Book not available.");
            } else if (ch == 3) {
                System.out.print("Enter Book ID to return: ");
                int bookId = sc.nextInt();
                bookDAO.returnBook(bookId, currentUser.getId());
            } else if (ch == 4) {
                System.out.println("....Logged out.");
                break;
            }
        }
    }
}
