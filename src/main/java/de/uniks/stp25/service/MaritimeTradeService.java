package de.uniks.stp25.service;

import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.HarborDto;
import javax.inject.Inject;
import java.util.HashSet;
import java.util.List;

public class MaritimeTradeService {

    @Inject
    public MaritimeTradeService() {}

    public HashSet<String> getValidHarbors(List<HarborDto> harbors, List<BuildingDto> buildings) {

        // look for settlements and cities at harbor
        HashSet<String> validHarbors = new HashSet<>();
        for (HarborDto harbor : harbors) {
            for (BuildingDto building : buildings) {
                if (harbor.side() == 1) {
                    if ((building.x() == harbor.x() && building.y() == harbor.y() && building.z() == harbor.z() && building.side() == 0)
                        || (building.x() == (harbor.x() + 1) && building.y() == harbor.y() && building.z() == (harbor.z() - 1) && building.side() == 6)){
                        validHarbors.add(harbor.type());
                    }
                } else if (harbor.side() == 3) {
                    if ((building.x() == harbor.x() && building.y() == (harbor.y() - 1) && building.z() == (harbor.z() + 1) && building.side() == 0)
                            || (building.x() == (harbor.x() + 1) && building.y() == harbor.y() && building.z() == (harbor.z() - 1) && building.side() == 6)){
                        validHarbors.add(harbor.type());
                    }
                } else if (harbor.side() == 5) {
                    if ((building.x() == harbor.x() && building.y() == (harbor.y() - 1) && building.z() == (harbor.z() + 1) && building.side() == 0)
                            || (building.x() == harbor.x() && building.y() == harbor.y() && building.z() == harbor.z() && building.side() == 6)){
                        validHarbors.add(harbor.type());
                    }
                } else if (harbor.side() == 7) {
                    if ((building.x() == (harbor.x() - 1) && building.y() == harbor.y() && building.z() == (harbor.z() + 1) && building.side() == 0)
                            || (building.x() == harbor.x() && building.y() == harbor.y() && building.z() == harbor.z() && building.side() == 6)){
                        validHarbors.add(harbor.type());
                    }
                } else if (harbor.side() == 9) {
                    if ((building.x() == (harbor.x() - 1) && building.y() == harbor.y() && building.z() == (harbor.z() + 1) && building.side() == 0)
                            || (building.x() == harbor.x() && building.y() == (harbor.y() + 1) && building.z() == (harbor.z() - 1) && building.side() == 6)){
                        validHarbors.add(harbor.type());
                    }
                } else if (harbor.side() == 11) {
                    if ((building.x() == harbor.x() && building.y() == harbor.y() && building.z() == harbor.z() && building.side() == 0)
                            || (building.x() == harbor.x() && building.y() == (harbor.y() + 1) && building.z() == (harbor.z() - 1) && building.side() == 6)){
                        validHarbors.add(harbor.type());
                    }
                }
            }
        }
        return validHarbors;
    }
}
