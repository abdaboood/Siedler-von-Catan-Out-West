//package de.uniks.stp25;
//
//import de.uniks.stp25.component.MusicSettingComponent;
//import de.uniks.stp25.service.MusicService;
//import de.uniks.stp25.util.Constants;
//import javafx.application.Platform;
//import javafx.scene.control.Slider;
//import javafx.scene.image.ImageView;
//import javafx.scene.layout.HBox;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//@ExtendWith(MockitoExtension.class)
//public class MusicTest {
//
//    @Mock
//    MusicService musicService;
//
//    @BeforeAll
//    public static void initJfxToolkit() {
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException ignored) {
//        }
//    }
//
//    @BeforeEach
//    void setup() {
//    }
//
//    @Test
//    void test() {
//        MusicSettingComponent c = new MusicSettingComponent(musicService);
//        c.muteImage = new ImageView(Constants.MUTE_ICON);
//        c.stopMusicImage = new ImageView(Constants.PAUSE_ICON);
//        c.volumeSlider = new Slider();
//        c.musicPopUp = new HBox();
//        c.muteImage = new ImageView(Constants.MUTE_ICON);
//
//        c.render();
//
//        Mockito.verify(musicService).playMusic();
//        Mockito.verify(musicService).isMuted();
//
//        c.lastTrack();
//        Mockito.verify(musicService).lastTrack();
//
//        c.nextTrack();
//        Mockito.verify(musicService).nextTrack();
//
//        c.mute();
//        Mockito.verify(musicService).mute();
//
//        c.playPause();
//        Mockito.verify(musicService, Mockito.times(1)).pauseMusic();
//
//    }
//}