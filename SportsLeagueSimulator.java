import java.util.*;

public class SportsLeagueSimulator {

    static class Team {
        String name;
        Team(String name) { this.name = name; }
        @Override
        public String toString() { return name; }
    }

    static class Stats {
        int played, won, draw, lost;
        int goalsFor, goalsAgainst, points;

        void update(int scored, int conceded) {
            played++;
            goalsFor += scored;
            goalsAgainst += conceded;
            if (scored > conceded) {
                won++;
                points += 3;
            } else if (scored == conceded) {
                draw++;
                points += 1;
            } else {
                lost++;
            }
        }
        int goalDifference() { return goalsFor - goalsAgainst; }
    }

    static class Match {
        Team home, away;
        int homeScore, awayScore;
        Match(Team home, Team away) {
            this.home = home;
            this.away = away;
        }
    }

    public static void printTableAfterMatch(
            List<Team> teams, Map<Team, Stats> table, int matchNumber) {

        // create list for sorting
        List<Map.Entry<Team, Stats>> standings = new ArrayList<>(table.entrySet());
        standings.sort((a, b) -> {
            if (b.getValue().points != a.getValue().points)
                return b.getValue().points - a.getValue().points;
            if (b.getValue().goalDifference() != a.getValue().goalDifference())
                return b.getValue().goalDifference() - a.getValue().goalDifference();
            return b.getValue().goalsFor - a.getValue().goalsFor;
        });

        System.out.println("\nTABLE AFTER MATCH " + matchNumber);
        System.out.println("Team        P  W  D  L  GF  GA  GD  Pts");
        for (Map.Entry<Team, Stats> e : standings) {
            Stats s = e.getValue();
            System.out.printf("%-10s %2d %2d %2d %2d %3d %3d %3d %3d%n",
                    e.getKey(),
                    s.played, s.won, s.draw, s.lost,
                    s.goalsFor, s.goalsAgainst,
                    s.goalDifference(), s.points);
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // ---------- USER INPUT ----------
        System.out.print("Enter number of teams: ");
        int n = sc.nextInt();
        sc.nextLine(); // consume newline

        List<Team> teams = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            System.out.print("Enter name for Team " + i + ": ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) name = "Team" + i;
            teams.add(new Team(name));
        }

        // ---------- INITIALIZE TABLE ----------
        Map<Team, Stats> table = new HashMap<>();
        for (Team t : teams) {
            table.put(t, new Stats());
        }

        Random random = new Random();

        // ---------- SIMULATE MATCHES + TABLE AFTER EACH ----------
        System.out.println("\nMATCH RESULTS");
        int matchNumber = 0;

        for (int i = 0; i < teams.size(); i++) {
            for (int j = i + 1; j < teams.size(); j++) {

                Match match = new Match(teams.get(i), teams.get(j));
                match.homeScore = random.nextInt(6); // 0–5
                match.awayScore = random.nextInt(6);

                table.get(match.home).update(match.homeScore, match.awayScore);
                table.get(match.away).update(match.awayScore, match.homeScore);

                matchNumber++;
                System.out.println(
                    "Match " + matchNumber + ": " +
                    match.home + " " + match.homeScore +
                    " - " + match.awayScore + " " + match.away
                );

                // print mini table after this match
                printTableAfterMatch(teams, table, matchNumber);
            }
        }

        sc.close();
    }
}