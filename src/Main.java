package src;

import src.gui.controllers.MainController;
import src.util.Settings;

public class Main {
    public static void main(String[] args) {
        Settings.initProperties();
        MainController mainController = new MainController();
        mainController.initController();
    }
}