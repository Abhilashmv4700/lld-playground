package com.lldplayground.game.xox.service;

import com.lldplayground.game.xox.model.XoxSession;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class XoxService {
    private final Map<String, XoxSession> sessions = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public XoxSession createGame(String playerXName, boolean isLocal) {
        String roomId;
        do {
            // Generate a 4-digit room code
            roomId = String.format("%04d", random.nextInt(10000));
        } while (sessions.containsKey(roomId));

        XoxSession session = new XoxSession(roomId, playerXName, isLocal);
        sessions.put(roomId, session);
        return session;
    }

    public XoxSession joinGame(String roomId, String playerOName) {
        XoxSession session = sessions.get(roomId);
        if (session == null) {
            throw new IllegalArgumentException("Game room not found: " + roomId);
        }
        if (session.isLocal()) {
            throw new IllegalArgumentException("Cannot join a local Pass & Play game.");
        }
        if (session.getPlayerO() != null) {
            throw new IllegalArgumentException("Game room is already full.");
        }
        if (session.getPlayerX().equalsIgnoreCase(playerOName)) {
            throw new IllegalArgumentException("Name already taken by Player X.");
        }

        session.joinPlayerO(playerOName);
        return session;
    }

    public XoxSession makeMove(String roomId, String playerName, int position) {
        XoxSession session = sessions.get(roomId);
        if (session == null) {
            throw new IllegalArgumentException("Game room not found.");
        }
        session.makeMove(playerName, position);
        return session;
    }

    public XoxSession resetGame(String roomId) {
        XoxSession session = sessions.get(roomId);
        if (session == null) {
            throw new IllegalArgumentException("Game room not found.");
        }
        session.resetGame();
        return session;
    }

    public XoxSession getGame(String roomId) {
        return sessions.get(roomId);
    }
}
