package com.library.frontend;

import com.library.backend.DatabaseFake;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.util.stream.Collectors;
import java.util.List;

public class UserController {

    @FXML private Label lblWelcome;
    @FXML private Label lblStatus;
    
    // Available Books Table
    @FXML private TableView<DatabaseFake.Book> tableAvailableBooks;
    @FXML private TableColumn<DatabaseFake.Book, String> colAvailIsbn;
    @FXML private TableColumn<DatabaseFake.Book, String> colAvailTitle;
    @FXML private TableColumn<DatabaseFake.Book, String> colAvailAuthor;
    
    // My Borrowed Books Table
    @FXML private TableView<DatabaseFake.Book> tableBorrowedBooks;
    @FXML private TableColumn<DatabaseFake.Book, String> colBorrIsbn;
    @FXML private TableColumn<DatabaseFake.Book, String> colBorrTitle;
    @FXML private TableColumn<DatabaseFake.Book, String> colBorrAuthor;
    @FXML private TableColumn<DatabaseFake.Book, String> colBorrReturn;

    @FXML
    public void initialize() {
        if (DatabaseFake.loggedInUser != null) {
            lblWelcome.setText("Welcome back, " + DatabaseFake.loggedInUser.username);
        }

        // Available Columns setup
        colAvailIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colAvailTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAvailAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        
        // Borrowed Columns setup
        colBorrIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colBorrTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colBorrAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colBorrReturn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));

        loadBooks();
    }

    private void loadBooks() {
        List<DatabaseFake.Book> allBooks = DatabaseFake.getAllBooks();
        
        List<DatabaseFake.Book> available = allBooks.stream()
            .filter(b -> b.available)
            .collect(Collectors.toList());
            
        List<DatabaseFake.Book> mine = allBooks.stream()
            .filter(b -> !b.available && DatabaseFake.loggedInUser != null && DatabaseFake.loggedInUser.username.equals(b.borrowedBy))
            .collect(Collectors.toList());
            
        tableAvailableBooks.setItems(FXCollections.observableArrayList(available));
        tableBorrowedBooks.setItems(FXCollections.observableArrayList(mine));
    }

    @FXML
    protected void handleBorrowBook(ActionEvent event) {
        DatabaseFake.Book selectedBook = tableAvailableBooks.getSelectionModel().getSelectedItem();
        
        if (selectedBook != null) {
            if (selectedBook.available) {
                selectedBook.available = false;
                selectedBook.borrowedBy = DatabaseFake.loggedInUser.username;
                selectedBook.returnDate = DatabaseFake.getNextReturnDate();
                
                lblStatus.setText("Successfully borrowed: " + selectedBook.title + " (Due: " + selectedBook.returnDate + ")");
                lblStatus.setStyle("-fx-text-fill: #2ecc71;"); // Green
                loadBooks();
            }
        } else {
            lblStatus.setText("Please select a book from the Catalog to borrow!");
            lblStatus.setStyle("-fx-text-fill: #f39c12;"); // Orange
        }
    }

    @FXML
    protected void handleReturnBook(ActionEvent event) {
        DatabaseFake.Book selectedBook = tableBorrowedBooks.getSelectionModel().getSelectedItem();
        
        if (selectedBook != null) {
            selectedBook.available = true;
            selectedBook.borrowedBy = "";
            selectedBook.returnDate = "";
            lblStatus.setText("Successfully returned: " + selectedBook.title);
            lblStatus.setStyle("-fx-text-fill: #2ecc71;"); // Green
            loadBooks();
        } else {
            lblStatus.setText("Please select a book from your Borrowed List to return!");
            lblStatus.setStyle("-fx-text-fill: #f39c12;");
        }
    }

    @FXML
    protected void handleLogout(ActionEvent event) {
        DatabaseFake.logout();
        try {
            App.setRoot("login", "Library Login");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
