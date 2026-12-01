package hr.markocaleta.prvih11.competition;

public record ClubResponse(Long id, String name, String shortName) {

    public static ClubResponse from(Club club) {
        return new ClubResponse(
                club.getId(),
                club.getName(),
                club.getShortName()
        );
    }
}
