package hr.markocaleta.prvih11.seed;

import hr.markocaleta.prvih11.competition.*;
import hr.markocaleta.prvih11.player.Player;

import java.util.List;

public record GeneratedLeague(Competition competition, Season season,
                              List<Club> clubs, List<Player> players,
                              List<Gameweek> gameweeks, List<Match> matches) {}
