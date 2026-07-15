package com.lldplayground.game.xox.controller;

import com.lldplayground.game.xox.model.XoxSession;
import com.lldplayground.game.xox.service.XoxService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/xox")
public class XoxController {
    private final XoxService xoxService;

    public XoxController(XoxService xoxService) {
        this.xoxService = xoxService;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createGame(@RequestParam String playerName, @RequestParam boolean isLocal) {
        try {
            if (playerName == null || playerName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Player name is required"));
            }
            XoxSession session = xoxService.createGame(playerName.trim(), isLocal);
            return ResponseEntity.ok(session);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/join")
    public ResponseEntity<?> joinGame(@RequestParam String roomId, @RequestParam String playerName) {
        try {
            if (roomId == null || roomId.trim().isEmpty() || playerName == null || playerName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Room ID and player name are required"));
            }
            XoxSession session = xoxService.joinGame(roomId.trim(), playerName.trim());
            return ResponseEntity.ok(session);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/move")
    public ResponseEntity<?> makeMove(@RequestParam String roomId, @RequestParam String playerName, @RequestParam int position) {
        try {
            XoxSession session = xoxService.makeMove(roomId, playerName, position);
            return ResponseEntity.ok(session);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/reset")
    public ResponseEntity<?> resetGame(@RequestParam String roomId) {
        try {
            XoxSession session = xoxService.resetGame(roomId);
            return ResponseEntity.ok(session);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/state/{roomId}")
    public ResponseEntity<?> getGameState(@PathVariable String roomId) {
        XoxSession session = xoxService.getGame(roomId);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(session);
    }
}
