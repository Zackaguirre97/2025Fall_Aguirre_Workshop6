package com.pluralsight;

import com.pluralsight.ui.UserInterface;

import java.sql.SQLException;

public class Program {
    public static void main(String[] args) throws SQLException {
        // Store the db access credentials passed to main
        String dbUrl = args[0];
        String dbUser = args[1];
        String dbPassword = args[2];

        UserInterface userInterface = new UserInterface(dbUrl, dbUser, dbPassword);
        userInterface.display();
        System.exit(0);
    }
}
