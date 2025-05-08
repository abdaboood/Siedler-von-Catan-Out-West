package de.uniks.stp25.controller;

import javafx.scene.Parent;

public interface Controller {
    public void init();
    public void destoy();
    public void setup();
    public Parent render();
}
