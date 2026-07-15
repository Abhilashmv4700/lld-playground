package com.lldplayground.game.service;

import com.lldplayground.game.model.ActionType;
import com.lldplayground.game.model.GameSession;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GameService {
    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public GameSession createGame(String playerName) {
        String roomId;
        do {
            // Generate a 4-digit room code
            roomId = String.format("%04d", random.nextInt(10000));
        } while (sessions.containsKey(roomId));

        GameSession session = new GameSession(roomId, playerName);
        sessions.put(roomId, session);
        return session;
    }

    public GameSession joinGame(String roomId, String playerName) {
        GameSession session = sessions.get(roomId);
        if (session == null) {
            throw new IllegalArgumentException("Game room not found: " + roomId);
        }
        if (session.getPlayer2() != null) {
            throw new IllegalArgumentException("Game room is already full.");
        }
        if (session.getPlayer1().getName().equalsIgnoreCase(playerName)) {
            throw new IllegalArgumentException("Name already taken by Player 1.");
        }

        session.joinPlayer2(playerName);
        return session;
    }

    public GameSession submitAction(String roomId, String playerName, ActionType action) {
        GameSession session = sessions.get(roomId);
        if (session == null) {
            throw new IllegalArgumentException("Game room not found: " + roomId);
        }
        session.submitAction(playerName, action);
        return session;
    }

    public GameSession getGame(String roomId) {
        return sessions.get(roomId);
    }
}
