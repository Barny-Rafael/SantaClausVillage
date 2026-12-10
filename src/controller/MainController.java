package controller;

import building.Building;
import character.Character;
import character.creature.Lycanthrope;
import core.Village;
import enumeration.CleanlinessLevel;
import exception.AccessDeniedException;
import exception.CapacityExceededException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Contrôleur : crée les boutons des bâtiments et relie les clics au modèle (Village). */
public class MainController {
    private static final String SELECTED_STYLE = "-fx-background-color: #f2c94c; -fx-font-weight: bold;";

    @FXML private Label infoLabel;
    @FXML private TabPane tabPane;
    @FXML private Tab charactersTab;
    @FXML private Tab buildingTab;
    @FXML private TextArea villageArea;
    @FXML private ListView<Character> characterList;
    @FXML private TextArea characterArea;
    @FXML private TextArea buildingArea;
    @FXML private VBox buildingButtons;
    @FXML private ComboBox<Building> destinationBox;
    @FXML private Button maintainButton;
    @FXML private Button transferButton;
    @FXML private Button endTurnButton;
    @FXML private TextArea consoleArea;

    private final Village village = Village.createDefault();
    private Building selectedBuilding;
    private Button selectedButton;

    /** Appelée automatiquement par JavaFX après le chargement du FXML. */
    @FXML
    private void initialize() {
        redirectConsole();

        // Un bouton par bâtiment
        for (Building building : village.getBuildings()) {
            Button button = new Button(building.getName());
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(e -> selectBuilding(building, button));
            buildingButtons.getChildren().add(button);
        }

        // Afficher les noms (et pas le toString) dans les listes
        destinationBox.getItems().addAll(village.getBuildings());
        destinationBox.setCellFactory(list -> buildingCell());
        destinationBox.setButtonCell(buildingCell());
        characterList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Character c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? null
                        : c.getName() + " (" + c.getClass().getSimpleName() + ")" + Village.statusOf(c));
            }
        });
        characterList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldCharacter, newCharacter) -> showCharacter(newCharacter));

        village.playTurn();   // tour 1 : le Père Noël reçoit ses 5 actions
        refresh();
    }

    private void selectBuilding(Building building, Button button) {
        if (selectedButton != null) {
            selectedButton.setStyle("");
        }
        selectedBuilding = building;
        selectedButton = button;
        button.setStyle(SELECTED_STYLE);
        tabPane.getSelectionModel().select(buildingTab);
        refresh();
    }

    // ------------------------------------------------------------ Actions du Père Noël

    /** Examiner est gratuit : la console liste les occupants du bâtiment. */
    @FXML
    private void onExamine() {
        if (selectedBuilding == null) {
            System.out.println("Choisissez d'abord un bâtiment.");
            return;
        }
        village.getSanta().examineBuilding(selectedBuilding);
        System.out.println("== " + selectedBuilding.getName() + " ==");
        System.out.println(selectedBuilding);
        for (Character c : selectedBuilding.getPresentCharacters()) {
            System.out.println("   " + c.getName() + " (" + c.getClass().getSimpleName() + ") faim="
                    + c.getHunger() + " repos=" + c.isResting() + " magie=" + c.getChristmasMagic()
                    + Village.statusOf(c));
        }
    }

    /** L'entretien ne coûte une action que s'il a réellement lieu (bâtiment sale et vide). */
    @FXML
    private void onMaintain() {
        if (selectedBuilding == null) {
            System.out.println("Choisissez d'abord un bâtiment.");
            return;
        }
        if (!hasActionLeft()) {
            return;
        }
        if (selectedBuilding.getCleanlinessLevel() != CleanlinessLevel.BAD
                || !selectedBuilding.getPresentCharacters().isEmpty()) {
            System.out.println("Entretien impossible : " + selectedBuilding.getName()
                    + " doit être sale et vide. (aucune action utilisée)");
            return;
        }
        village.getSanta().requestMaintenance(selectedBuilding);
        village.useAction();
        refresh();
    }

    /** Un transfert ne coûte une action que s'il réussit. Un loup en meute déplace toute sa meute. */
    @FXML
    private void onTransfer() {
        Character character = characterList.getSelectionModel().getSelectedItem();
        Building destination = destinationBox.getValue();
        if (character == null || destination == null) {
            System.out.println("Choisissez un personnage (onglet Personnages) et une destination.");
            return;
        }
        if (!hasActionLeft()) {
            return;
        }
        try {
            if (character instanceof Lycanthrope wolf && wolf.getPack() != null) {
                village.getSanta().transferPack(wolf.getPack(), destination);
            } else {
                village.transfer(character, destination);   // contrôle accès + capacité avant de bouger
            }
            village.useAction();
            System.out.println("Transfert réussi vers " + destination.getName() + ".");
        } catch (AccessDeniedException | CapacityExceededException | IllegalStateException e) {
            System.out.println("Transfert impossible : " + e.getMessage() + " (aucune action utilisée)");
        }
        refresh();
    }

    @FXML
    private void onEndTurn() {
        village.playTurn();
        refresh();
    }

    private boolean hasActionLeft() {
        if (village.isGameOver()) {
            System.out.println("La partie est terminée.");
            return false;
        }
        if (!village.hasActionsLeft()) {
            System.out.println("Plus d'action ce tour-ci : cliquez sur « Fin du tour ».");
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------ Affichage

    /** Met à jour la fenêtre à partir du modèle. */
    private void refresh() {
        infoLabel.setText(village.getClock() + "   |   Tour " + village.getTurn()
                + "   |   Magie de Noël : " + village.getTotalMagic()
                + "   |   Actions restantes : " + village.getActionsLeft());

        StringBuilder text = new StringBuilder("Personnages présents : " + village.getCharacterCount() + "\n\n");
        for (Building b : village.getBuildings()) {
            text.append(b.getName()).append(" : ").append(b.getPresentCharactersNumber()).append("/")
                    .append(b.getCapacity()).append(" personnage(s), propreté ")
                    .append(b.getCleanlinessLevel()).append("\n");
        }
        villageArea.setText(text.toString());

        if (selectedBuilding != null) {
            buildingArea.setText(selectedBuilding.getName()
                    + "\nSuperficie : " + selectedBuilding.getArea() + " m²"
                    + "\nCapacité : " + selectedBuilding.getCapacity()
                    + "\nPropreté : " + selectedBuilding.getCleanlinessLevel()
                    + "\nOuvert : " + (selectedBuilding.isOpen() ? "oui" : "non")
                    + "\nOccupants : " + selectedBuilding.getPresentCharactersNumber());
            Character selected = characterList.getSelectionModel().getSelectedItem();
            characterList.getItems().setAll(selectedBuilding.getPresentCharacters());
            charactersTab.setText("Personnages (" + selectedBuilding.getName() + ")");
            if (selected != null && characterList.getItems().contains(selected)) {
                characterList.getSelectionModel().select(selected);
            }
        }

        boolean over = village.isGameOver();
        boolean noAction = over || !village.hasActionsLeft();
        maintainButton.setDisable(noAction);
        transferButton.setDisable(noAction);
        endTurnButton.setDisable(over);
    }

    private void showCharacter(Character c) {
        if (c == null) {
            characterArea.clear();
            return;
        }
        String text = c.getName() + " (" + c.getClass().getSimpleName() + ")" + Village.statusOf(c)
                + "\nSexe : " + c.getGender()
                + "\nÂge : " + c.getAge()
                + "\nFaim : " + c.getHunger()
                + "\nAu repos : " + (c.isResting() ? "oui" : "non")
                + "\nMagie de Noël : " + c.getChristmasMagic();
        if (c instanceof Lycanthrope wolf) {
            text += "\nMeute : " + (wolf.getPack() == null
                    ? "solitaire"
                    : wolf.getPack().getLycanthropes().size() + " loup(s)");
        }
        characterArea.setText(text);
    }

    private static ListCell<Building> buildingCell() {
        return new ListCell<>() {
            @Override
            protected void updateItem(Building b, boolean empty) {
                super.updateItem(b, empty);
                setText(empty || b == null ? null : b.getName());
            }
        };
    }

    /** Tout ce qui est affiché avec System.out va aussi dans la console de la fenêtre (accents compris). */
    private void redirectConsole() {
        PrintStream original = System.out;
        OutputStream toWindow = new OutputStream() {
            private final ByteArrayOutputStream line = new ByteArrayOutputStream();

            @Override
            public void write(int b) {
                original.write(b);
                line.write(b);
                if (b == '\n') {
                    consoleArea.appendText(line.toString(StandardCharsets.UTF_8));
                    line.reset();
                }
            }
        };
        System.setOut(new PrintStream(toWindow, true, StandardCharsets.UTF_8));
    }
}