package hr.markocaleta.prvih11.seed;

import hr.markocaleta.prvih11.competition.*;
import hr.markocaleta.prvih11.player.Player;
import hr.markocaleta.prvih11.player.PlayerPricing;
import hr.markocaleta.prvih11.player.Position;

import java.math.BigDecimal;
import java.time.*;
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
    private static final int CYCLES = 4;
    private static final ZoneId ZAGREB = ZoneId.of("Europe/Zagreb");

    private static final List<KickoffSlot> SLOTS = List.of(
            new KickoffSlot(0, LocalTime.of(15, 0)),
            new KickoffSlot(0, LocalTime.of(17, 30)),
            new KickoffSlot(0, LocalTime.of(20, 0)),
            new KickoffSlot(1, LocalTime.of(15, 0)),
            new KickoffSlot(1, LocalTime.of(17, 30))
    );

    private final Random random;

    private record ClubTemplate(String name, String shortName) {
    }

    private record KickoffSlot(int dayOffset, LocalTime time) {
    }

    public LeagueGenerator(long seed) {
        this.random = new Random(seed);
    }

    public GeneratedLeague generate(LocalDate firstMatchday) {
        if (firstMatchday.getDayOfWeek() != DayOfWeek.SATURDAY) {
            throw new IllegalArgumentException("First matchday must be a Saturday, got " + firstMatchday);
        }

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

        List<Round<Club>> rounds = RoundRobinScheduler.schedule(clubs, CYCLES);
        List<Gameweek> gameweeks = new ArrayList<>();
        List<Match> matches = new ArrayList<>();

        for (int i = 0; i < rounds.size(); i++) {
            List<Pairing<Club>> pairingList = rounds.get(i).matches();
            LocalDate saturday = firstMatchday.plusWeeks(i);
            Instant firstKickoff = ZonedDateTime.of(saturday, SLOTS.getFirst().time(), ZAGREB).toInstant();
            Gameweek gameweek = new Gameweek(season, i + 1, firstKickoff.minus(Duration.ofHours(1)));
            gameweeks.add(gameweek);

            for (int j = 0; j < pairingList.size(); j++) {
                KickoffSlot slot = SLOTS.get(j);
                LocalDate day = saturday.plusDays(slot.dayOffset());
                Instant kickoff = ZonedDateTime.of(day, slot.time(), ZAGREB).toInstant();
                Pairing<Club> pairing = pairingList.get(j);
                matches.add(new Match(gameweek, pairing.home(), pairing.away(), kickoff));
            }
        }

        return new GeneratedLeague(competition, season, clubs, players, gameweeks, matches);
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
