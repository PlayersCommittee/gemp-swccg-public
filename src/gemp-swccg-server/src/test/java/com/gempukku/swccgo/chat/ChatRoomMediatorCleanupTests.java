package com.gempukku.swccgo.chat;

import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ChatRoomMediatorCleanupTests {
    @Test
    public void ChatRoomCleanupKeepsOnlySpecifiedPlayersWhoStoppedPolling() throws Exception {
        ChatRoomMediator room = new ChatRoomMediator("Game Hall", true, 0, false, null, true, false);
        room.joinUser("alice", false, false);
        room.joinUser("bob", false, false);
        Thread.sleep(20);

        room.cleanup(Collections.singleton("alice"));
        assertTrue(room.getUsersInRoom().contains("alice"));
        assertFalse(room.getUsersInRoom().contains("bob"));

        room.cleanup();
        assertFalse(room.getUsersInRoom().contains("alice"));
    }

    @Test
    public void ChatRoomCleanupKeepsPlayersWhoAreStillPolling() throws Exception {
        ChatRoomMediator room = new ChatRoomMediator("Game Hall", true, 60, false, null, true, false);
        room.joinUser("alice", false, false);
        Thread.sleep(20);

        room.cleanup();
        assertTrue(room.getUsersInRoom().contains("alice"));
    }
}
