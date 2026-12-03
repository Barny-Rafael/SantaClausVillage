package views;

import building.Building;
import character.Character;
import core.SantaClaus;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;

public class MainView {
    private final BorderPane root = new BorderPane();

    private final ListView<Builgind> buildingListView = new ListView<>();
    private final ListView<Character> inhabitantListView = new ListView<>();
    private final ComboBox<Building> destinationChoices = new ComboBox<>();

    private final TextArea descriptionArea = new TextArea();
    private final TextArea consoleArea = new TextArea();
    private final VBox buttonsBox = new Vbox(8);

    public MainView(List<Building> buildings){
        builgindListView.getItems().addAll(buildings);
        destinationChoices.getItems().addAll(buildings);

        buildTopBar();
        buildCenterArea();
        buildRightActions();
        buildConsoleArea();

        buildingListView.getSelectionModel().selectedItemProperty().addListener((obs,oldVal,newVal) -> {
            refreshInhabitants();
            descriptionArea.setText(newVal != null ? newVal.toString() : "");
        });

        inhabitantListView.getSelectionModel().selectedItemProperty().addListener((obs,oldVal,newVal) -> {
            refreshInhabitants();
            descriptionArea.setText(newVal != null ? newVal.toString() : "");
        });




    }

}