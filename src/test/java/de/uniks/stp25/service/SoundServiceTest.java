//package de.uniks.stp25.service;
//
//import de.uniks.stp25.service.sound.SoundService;
//import de.uniks.stp25.service.sound.enums.SoundEffect;
//import javafx.embed.swing.JFXPanel;
//import javafx.scene.media.AudioClip;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//
//import java.lang.reflect.Field;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.never;
//import static org.mockito.Mockito.verify;
//
//class SoundServiceTest {
//
//    @BeforeAll
//    static void initJavaFx() {
//        new JFXPanel();
//    }
//
//    @Test
//    void testDefaultMutedIsFalse() {
//        SoundService service = new SoundService();
//        assertFalse(service.isMuted(), "Standardmäßig darf muted nicht gesetzt sein");
//    }
//
//    @Test
//    void testMuteSetterAndIsMuted() {
//        SoundService service = new SoundService();
//        service.mute(true);
//        assertTrue(service.isMuted(), "Nach mute(true) muss isMuted() true liefern");
//        service.mute(false);
//        assertFalse(service.isMuted(), "Nach mute(false) muss isMuted() false liefern");
//    }
//
//    @Test
//    void testPlayNullEffectDoesNotThrow() {
//        SoundService service = new SoundService();
//        assertDoesNotThrow(() -> service.play(null),
//                "play(null) darf keine Exception werfen");
//    }
//
//    @Test
//    void testPlayWhileMutedDoesNothing() {
//        SoundService service = new SoundService();
//        service.mute(true);
//        assertDoesNotThrow(() -> service.play(SoundEffect.LOGIN_SIGNUP),
//                "play(...) im gemuteten Zustand darf keine Exception werfen");
//    }
//
//    @SuppressWarnings("unchecked")
//    @Test
//    void testPreloadAllLoadsAudioClips() throws Exception {
//        SoundService service = new SoundService();
//        Field clipsField = SoundService.class.getDeclaredField("clips");
//        clipsField.setAccessible(true);
//        Map<SoundEffect, AudioClip> clips =
//                (Map<SoundEffect, AudioClip>) clipsField.get(service);
//        assertFalse(clips.isEmpty(), "preloadAll() sollte AudioClips laden");
//
//        assertTrue(clips.containsKey(SoundEffect.LOGIN_SIGNUP),
//                "LOGIN_SIGNUP sollte vorgeladen sein");
//        assertNotNull(clips.get(SoundEffect.LOGIN_SIGNUP).getSource(),
//                "AudioClip-Quelle darf nicht null sein");
//    }
//
//    @SuppressWarnings("unchecked")
//    @Test
//    void testPlayUnmutedInvokesAudioClipPlay() throws Exception {
//        SoundService service = new SoundService();
//        Field clipsField = SoundService.class.getDeclaredField("clips");
//        clipsField.setAccessible(true);
//        Map<SoundEffect, AudioClip> clips =
//                (Map<SoundEffect, AudioClip>) clipsField.get(service);
//
//        AudioClip fakeClip = Mockito.mock(AudioClip.class);
//        clips.put(SoundEffect.LOGIN_SIGNUP, fakeClip);
//
//        service.mute(false);
//        service.play(SoundEffect.LOGIN_SIGNUP);
//
//        verify(fakeClip).play();
//    }
//
//    @SuppressWarnings("unchecked")
//    @Test
//    void testPlayWhileMutedDoesNotInvokeAudioClipPlay() throws Exception {
//        SoundService service = new SoundService();
//        Field clipsField = SoundService.class.getDeclaredField("clips");
//        clipsField.setAccessible(true);
//        Map<SoundEffect, AudioClip> clips =
//                (Map<SoundEffect, AudioClip>) clipsField.get(service);
//
//        AudioClip fakeClip = Mockito.mock(AudioClip.class);
//        clips.put(SoundEffect.LOGIN_SIGNUP, fakeClip);
//
//        service.mute(true);
//        service.play(SoundEffect.LOGIN_SIGNUP);
//
//        verify(fakeClip, never()).play();
//    }
//
//}
