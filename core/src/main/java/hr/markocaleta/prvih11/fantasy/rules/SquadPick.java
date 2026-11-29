package hr.markocaleta.prvih11.fantasy.rules;

import hr.markocaleta.prvih11.player.Position;

import java.math.BigDecimal;

public record SquadPick(Long playerId, Position position,
                        Long clubId, BigDecimal price, boolean starter) {}
