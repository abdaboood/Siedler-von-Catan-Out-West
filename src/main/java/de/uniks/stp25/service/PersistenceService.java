package de.uniks.stp25.service;

import com.fasterxml.jackson.databind.ObjectMapper;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class PersistenceService {

    private ObjectMapper objectMapper = new ObjectMapper();

    // ------ Constants ------ //

    private static final String USER_SETTINGS_PATH = "";
    private static final String DATA_FOLDER_PATH = "";

    @Inject
    public PersistenceService() {

    }
}
