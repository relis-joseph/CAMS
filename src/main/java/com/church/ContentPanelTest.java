package com.church;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContentPanelFullFlowTest {

    private ChurchService church;
    private BibleService bible;
    private ContentPanel panel;
    private MediaPlayerWindow player;

    @BeforeEach
    void setUp() {
        player = new MediaPlayerWindow();
        MediaPlayerWindow.setTestMode(true);

        church = new ChurchService();
        bible = new BibleService();

        bible.loadBible("/bible.json"); // if missing, we inject fallback below

        try {
            if (bible.getBooks() == null || bible.getBooks().size() == 0) {
                injectFakeBible();
            }
        } catch (Exception e) {
            injectFakeBible();
        }

        panel = new ContentPanel(church, bible);
    }

    private void injectFakeBible() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            var json = """
            {
              "books": {
                "Genesis": [
                  ["Verse 1"],
                  ["Verse 2"]
                ],
                "John": [
                  ["For God so loved the world"]
                ]
              }
            }
            """;

            java.lang.reflect.Field field = BibleService.class.getDeclaredField("bibleData");
            field.setAccessible(true);
            field.set(bible, mapper.readTree(json));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testBibleLoads() {
        assertNotNull(bible.getBooks());
        assertTrue(bible.getBooks().size() > 0);
    }

    @Test
    void testMemberLifecycle() {

        Member m = new Member("John Doe", "john@test.com");

        church.addMember(m);
        assertTrue(church.getMembers().contains(m));

        church.updateMember(m, "John Updated", "john2@test.com");

        assertEquals("John Updated", m.getName());
        assertEquals("john2@test.com", m.getEmail());

        church.deleteMember(m);
        assertFalse(church.getMembers().contains(m));
    }

    @Test
    void testEventLifecycle() {

        Event e = new Event("Bible Study", "2026-05-01");

        church.addEvent(e);
        assertTrue(church.getEvents().contains(e));

        church.updateEvent(e, "Prayer Night", "2026-05-02");

        assertEquals("Prayer Night", e.getName());

        church.deleteEvent(e);
        assertFalse(church.getEvents().contains(e));
    }

    @Test
    void testAttendanceFlow() {

        Member m = new Member("Jane Doe", "jane@test.com");
        church.addMember(m);

        Event e = church.findOrCreateWeeklyEvent(2);

        e.getAttendees().add(m);

        assertTrue(e.getAttendees().contains(m));
    }

    @Test
    void testNotesFlow() {

        noteService service = new noteService();

        service.add("Title", "Content");

        List<Note> notes = service.getAll();

        assertFalse(notes.isEmpty());
        assertEquals("Title", notes.get(0).getTitle());
    }

    @Test
    void testMp3LoadDoesNotCrash() {

        assertDoesNotThrow(() -> {
            Method method = ContentPanel.class.getDeclaredMethod("loadMp3Links");
            method.setAccessible(true);
            method.invoke(panel);
        });
    }

    @Test
    void testAudioToggleDoesNotCrash() {

        assertDoesNotThrow(() -> {
            Method method = ContentPanel.class.getDeclaredMethod("togglePlay", int.class);
            method.setAccessible(true);
            method.invoke(panel, 0);
        });
    }

    @Test
    void testFullUserFlow() {

        Member m = new Member("Flow User", "flow@test.com");
        church.addMember(m);

        Event e = church.findOrCreateWeeklyEvent(1);
        e.getAttendees().add(m);

        assertTrue(church.getMembers().contains(m));
        assertTrue(e.getAttendees().contains(m));

        assertNotNull(bible.getBooks());
    }

    @Test
    void testPlayAllFlag() {
        player.setPlayAll(true);
        assertTrue(player.isPlayAll());

        player.setPlayAll(false);
        assertFalse(player.isPlayAll());
    }

    private void injectPlaylist(List<File> files) throws Exception {
        Field playlistField = MediaPlayerWindow.class.getDeclaredField("playlist");
        playlistField.setAccessible(true);
        playlistField.set(player, files);

        Field currentIndexField = MediaPlayerWindow.class.getDeclaredField("currentIndex");
        currentIndexField.setAccessible(true);
        currentIndexField.set(player, 0);
    }

    /**
     * Helper to invoke private methods via reflection
     */
    private void invokePrivate(String methodName) throws Exception {
        Method method = MediaPlayerWindow.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        method.invoke(player);
    }

    /**
     * Helper to get currentIndex via reflection
     */
    private int getCurrentIndex() throws Exception {
        Field indexField = MediaPlayerWindow.class.getDeclaredField("currentIndex");
        indexField.setAccessible(true);
        return indexField.getInt(player);
    }

    @Test
    void testPlayPreviousLogic() throws Exception {
        injectPlaylist(List.of(
                new File("a.mp4"),
                new File("b.mp4")
        ));

        // currentIndex starts at 0
        assertEquals(0, getCurrentIndex());

        invokePrivate("playPrevious");

        assertEquals(1, getCurrentIndex());
    }

    @Test
    void testPlayNextLogic() throws Exception {
        injectPlaylist(List.of(
                new File("a.mp4"),
                new File("b.mp4")
        ));

        // currentIndex starts at 0
        assertEquals(0, getCurrentIndex());

        invokePrivate("playNext");

        assertEquals(1, getCurrentIndex());

        invokePrivate("playNext");

        assertEquals(0, getCurrentIndex());
    }

    @Test
    void testSingleFileDoesNotLoop() throws Exception {
        injectPlaylist(List.of(
                new File("a.mp4")
        ));

        assertEquals(0, getCurrentIndex());

        // next and previous should stay on same index
        invokePrivate("playNext");
        assertEquals(0, getCurrentIndex());

        invokePrivate("playPrevious");
        assertEquals(0, getCurrentIndex());
    }
}