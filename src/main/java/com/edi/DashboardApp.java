package com.edi;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class DashboardApp extends Application {

    private final FileProcessor processor = new FileProcessor();
    private final TableView<Produit> table = new TableView<>();
    private final ListView<String> errorList = new ListView<>();
    private final Label status = new Label();

    @Override
    public void start(Stage stage) {
        // --- Onglet Produits
        TableColumn<Produit, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Produit, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        TableColumn<Produit, Double> colPrix = new TableColumn<>("Prix");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        TableColumn<Produit, String> colDesc = new TableColumn<>("Description");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colDesc.setPrefWidth(300);
        table.getColumns().addAll(colId, colNom, colPrix, colDesc);

        // --- Onglet Errors
        Tab tabProduits = new Tab("Produits", table);
        Tab tabErrors = new Tab("Errors", errorList);
        tabProduits.setClosable(false);
        tabErrors.setClosable(false);
        TabPane tabs = new TabPane(tabProduits, tabErrors);

        // --- Barre du haut
        Button refresh = new Button("Traiter / Rafraîchir");
        refresh.setOnAction(e -> cycle());
        HBox top = new HBox(10, refresh, status);
        top.setPadding(new Insets(10));

        BorderPane root = new BorderPane(tabs);
        root.setTop(top);

        stage.setTitle("Dashboard EDI - Intégration des produits");
        stage.setScene(new Scene(root, 800, 500));
        stage.show();

        // Surveillance automatique du dossier input toutes les 5 s
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(5), e -> cycle()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        cycle();
    }

    private void cycle() {
        int n = processor.processAll();
        refreshView();
        status.setText(n + " fichier(s) traité(s) - " + table.getItems().size() + " produit(s) en base");
    }

    private void refreshView() {
        try {
            table.setItems(FXCollections.observableArrayList(processor.getDao().findAll()));
        } catch (Exception e) {
            status.setText("Erreur DB : " + e.getMessage());
        }
        try (Stream<Path> s = Files.list(processor.getErrorsDir())) {
            List<String> names = s.map(p -> p.getFileName().toString()).sorted().toList();
            errorList.setItems(FXCollections.observableArrayList(names));
        } catch (IOException e) {
            status.setText("Lecture errors impossible : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
//toutes les 5 s (ou clic sur le bouton)
//   │
//   ▼
//processor.processAll()   → questions 1 à 4 sur chaque fichier de input/
//   │
//   ▼
//refreshView()
//   ├── table  ← produits lus en base (findAll)
//   └── liste  ← noms des fichiers dans errors/