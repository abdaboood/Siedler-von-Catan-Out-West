package de.uniks.stp25.storage;

import de.uniks.stp25.api.dto.TileDto;
import de.uniks.stp25.hex.record.HexSidePair;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class Location {

    private HexSidePair lastClickedLocation;
    private TileDto tile;
    private boolean visible;

    @Inject
    public Location() {
    }

    public TileDto getTile() {
        return tile;
    }
    public void setTile(TileDto tile) {
        this.tile = tile;
    }

    public HexSidePair getLastClickedLocation() {
        return lastClickedLocation;
    }
    public void setLastClickedLocation(HexSidePair lastClickedLocation) {
        this.lastClickedLocation = lastClickedLocation;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
    public boolean isVisible() {
        return visible;
    }
}
