package hu.arcadefx.controllers.user;

import hu.arcadefx.models.Model;
import hu.arcadefx.views.UserMenuOption;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;

import java.net.URL;
import java.util.ResourceBundle;

public class UserMenuController implements Initializable {
    public Button games_button;
    public Button logout_button;
    public Button report_button;


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        addListeners();
    }

    private void addListeners() {
        games_button.setOnAction(event -> onGames());
        logout_button.setOnAction(event -> onLogout());
    }

    private void onGames() {
        Model.getInstance().getView().getUserSelectedMenuItem().set(UserMenuOption.GAMES);
    }

    private void onLogout() {
        Model.getInstance().getView().getUserSelectedMenuItem().set(UserMenuOption.LOGOUT);
    }
}
