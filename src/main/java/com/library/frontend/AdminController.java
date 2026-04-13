package com.library.frontend;

import com.library.backend.DatabaseFake;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

public class AdminController {

    @FXML private Label lblWelcome;
    @FXML private Label lblAdminStatus;
    
    @FXML private TableView<DatabaseFake.Book> tableBooks;
    @FXML private TableColumn<DatabaseFake.Book, String> colIsbn;
    @FXML private TableColumn<DatabaseFake.Book, String> colTitle;
    @FXML private TableColumn<DatabaseFake.Book, String> colAuthor;
    @FXML private TableColumn<DatabaseFake.Book, Boolean> colAvailable;
    @FXML private TableColumn<DatabaseFake.Book, String> colBorrowedBy;
    @FXML private TableColumn<DatabaseFake.Book, String> colReturnDate;

    @FXML private TextField txtIsbn;
    @FXML private TextField txtTitle;
    @FXML private TextField txtAuthor;
    
    @FXML private TextField txtIssueUsername;

    private ObservableList<DatabaseFake.Book> bookList;

    @FXML
    public void initialize() {
        if (DatabaseFake.loggedInUser != null) {
            lblWelcome.setText("Welcome back, " + DatabaseFake.loggedInUser.username + " (Admin)");
        }

        colIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colAvailable.setCellValueFactory(new PropertyValueFactory<>("available"));
        colBorrowedBy.setCellValueFactory(new PropertyValueFactory<>("borrowedBy"));
        colReturnDate.setCellValueFactory(new PropertyValueFactory<>("returnDate"));

        loadBooks();
    }

    private void loadBooks() {
        bookList = FXCollections.observableArrayList(DatabaseFake.getAllBooks());
        tableBooks.setItems(bookList);
    }

    @FXML
    protected void handleAddBook(ActionEvent event) {
        String isbn = txtIsbn.getText();
        String title = txtTitle.getText();
        String author = txtAuthor.getText();

        if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
            lblAdminStatus.setText("Missing fields to add catalog entry.");
            lblAdminStatus.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        DatabaseFake.Book newBook = new DatabaseFake.Book(isbn, title, author, true);
        DatabaseFake.addBook(newBook);
        
        txtIsbn.clear();
        txtTitle.clear();
        txtAuthor.clear();
        
        lblAdminStatus.setText("Book successfully added.");
        lblAdminStatus.setStyle("-fx-text-fill: #2ecc71;");
        loadBooks();
    }

    @FXML
    protected void handleRemoveBook(ActionEvent event) {
        DatabaseFake.Book selectedBook = tableBooks.getSelectionModel().getSelectedItem();
        if (selectedBook != null) {
            DatabaseFake.removeBook(selectedBook);
            lblAdminStatus.setText("Book catalog entry removed.");
            lblAdminStatus.setStyle("-fx-text-fill: #2ecc71;");
            loadBooks();
        } else {
            lblAdminStatus.setText("Select a book to remove!");
            lblAdminStatus.setStyle("-fx-text-fill: #e74c3c;");
        }
    }
    
    @FXML
    protected void handleIssueBook(ActionEvent event) {
        DatabaseFake.Book selectedBook = tableBooks.getSelectionModel().getSelectedItem();
        String targetUsername = txtIssueUsername.getText();
        
        if (selectedBook == null) {
            lblAdminStatus.setText("Select an available book to issue!");
            lblAdminStatus.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }
        
        if (targetUsername == null || targetUsername.trim().isEmpty()) {
            lblAdminStatus.setText("Please specify a user to issue to!");
            lblAdminStatus.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }
        
        if (!selectedBook.available) {
            lblAdminStatus.setText("Book is already issued out!");
            lblAdminStatus.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }
        
        selectedBook.available = false;
        selectedBook.borrowedBy = targetUsername.trim();
        selectedBook.returnDate = DatabaseFake.getNextReturnDate();
        txtIssueUsername.clear();
        
        lblAdminStatus.setText("Issued " + selectedBook.title + " to " + selectedBook.borrowedBy);
        lblAdminStatus.setStyle("-fx-text-fill: #2ecc71;");
        
        loadBooks();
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
