package com.lldplayground.game.controller;

import com.lldplayground.game.model.ActionType;
import com.lldplayground.game.model.GameSession;
import com.lldplayground.game.service.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/game")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createGame(@RequestParam String playerName) {
        try {
            if (playerName == null || playerName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Player name is required"));
            }
            GameSession session = gameService.createGame(playerName.trim());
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
            GameSession session = gameService.joinGame(roomId.trim(), playerName.trim());
            return ResponseEntity.ok(session);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/action")
    public ResponseEntity<?> submitAction(@RequestParam String roomId, @RequestParam String playerName, @RequestParam ActionType action) {
        try {
            GameSession session = gameService.submitAction(roomId, playerName, action);
            return ResponseEntity.ok(session);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/state/{roomId}")
    public ResponseEntity<?> getGameState(@PathVariable String roomId) {
        GameSession session = gameService.getGame(roomId);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(session);
    }

    @GetMapping("/spells")
    public ResponseEntity<?> getSpells() {
        return ResponseEntity.ok(ActionType.values());
    }
}
