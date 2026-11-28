package hr.markocaleta.prvih11.seed;

import hr.markocaleta.prvih11.competition.Club;
import hr.markocaleta.prvih11.competition.Competition;
import hr.markocaleta.prvih11.competition.Season;
import hr.markocaleta.prvih11.competition.SeasonMode;
import hr.markocaleta.prvih11.player.Player;
import hr.markocaleta.prvih11.player.PlayerPricing;
import hr.markocaleta.prvih11.player.Position;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class LeagueGenerator {

    private static final List<ClubTemplate> CLUBS = List.of(
            new ClubTemplate("NK Zagorje", "ZAG"),
            new ClubTemplate("HNK Dalmacija", "DAL"),
            new ClubTemplate("NK Slavonija", "SLA"),
            new ClubTemplate("NK Podravina", "POD"),
            new ClubTemplate("HNK Kvarner", "KVA"),
            new ClubTemplate("NK Lika", "LIK"),
            new ClubTemplate("NK Posavina", "POS"),
            new ClubTemplate("HNK Neretva", "NER"),
            new ClubTemplate("NK Moslavina", "MOS"),
            new ClubTemplate("NK Turopolje", "TUR")
    );

    private static final List<String> FIRST_NAMES = List.of(
            "Ivan", "Josip", "Marko", "Luka", "Tomislav", "Stjepan", "Željko", "Ivica", "Ante", "Mario",
            "Nikola", "David", "Jakov", "Petar", "Filip", "Karlo", "Matej", "Roko", "Noa", "Mateo");

    private static final List<String> LAST_NAMES = List.of(
            "Horvat", "Kovačević", "Babić", "Marić", "Jurić", "Novak", "Kovačić", "Knežević", "Vuković", "Matić",
            "Marković", "Petrović", "Tomić", "Pavlović", "Kovač", "Božić", "Grgić", "Blažević", "Perić", "Pavić",
            "Radić", "Šarić", "Jukić", "Lovrić", "Vidović", "Filipović", "Perković", "Nikolić", "Barišić", "Popović");

    private static final int MIN_CLUB_STRENGTH = -5;
    private static final int MAX_CLUB_STRENGTH = 5;
    private static final int MEAN_RATING = 65;
    private static final int RATING_SPREAD = 7;
    private static final int MIN_RATING = 45;
    private static final int MAX_RATING = 90;

    private final Random random;

    private record ClubTemplate(String name, String shortName) {}

    public LeagueGenerator(long seed) {
        this.random = new Random(seed);
    }

    public GeneratedLeague generate() {

        Competition competition = new Competition("Fictional League", new BigDecimal("100.0"), 3);
        Season season = new Season(competition, "2026/27", SeasonMode.SIMULATED);

        List<Club> clubs = new ArrayList<>();
        List<Player> players = new ArrayList<>();

        for (ClubTemplate template : CLUBS) {
            Club club = new Club(competition, template.name(), template.shortName());
            clubs.add(club);
            int clubStrength = random.nextInt(MIN_CLUB_STRENGTH, MAX_CLUB_STRENGTH + 1);

            addPlayers(club, Position.GK, 3, clubStrength, players);
            addPlayers(club, Position.DEF, 8, clubStrength, players);
            addPlayers(club, Position.MID, 8, clubStrength, players);
            addPlayers(club, Position.FWD, 6, clubStrength, players);
        }

        return new GeneratedLeague(competition, season, clubs, players);
    }

    private void addPlayers(Club club, Position position, int count, int clubStrength, List<Player> players) {
        for (int i = 0; i < count; i++) {
            double raw = MEAN_RATING + random.nextGaussian() * RATING_SPREAD + clubStrength;
            int rating = Math.clamp(Math.round(raw), MIN_RATING, MAX_RATING);
            String firstName = FIRST_NAMES.get(random.nextInt(FIRST_NAMES.size()));
            String lastName = LAST_NAMES.get(random.nextInt(LAST_NAMES.size()));
            BigDecimal price = PlayerPricing.priceFor(position, rating);

            players.add(new Player(club, firstName, lastName, position, price, rating));
        }
    }
}
