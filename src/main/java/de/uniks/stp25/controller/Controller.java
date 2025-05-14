package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import javafx.scene.Parent;

import java.io.IOException;

public interface Controller {
    String getTitle();
    Parent render() throws IOException;
    void init();
    void destroy();
    void setup();
}
