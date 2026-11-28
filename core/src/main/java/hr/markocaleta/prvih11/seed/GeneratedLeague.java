package hr.markocaleta.prvih11.seed;

import hr.markocaleta.prvih11.competition.Club;
import hr.markocaleta.prvih11.competition.Competition;
import hr.markocaleta.prvih11.competition.Season;
import hr.markocaleta.prvih11.player.Player;

import java.util.List;

public record GeneratedLeague(Competition competition, Season season,
                              List<Club> clubs, List<Player> players) {}
