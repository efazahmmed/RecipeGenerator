import com.sun.net.httpserver.*;
import java.net.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.stream.*;
import static java.nio.charset.StandardCharsets.UTF_8;

public class RecipeGenerator {
    record Recipe(String name, String ingredients, String steps, int minutes, String cuisine,
                  String tags, int kcal, int protein) {}
    record Match(Recipe recipe, List<String> missing, int percent) {}

    static List<Recipe> catalog() throws Exception {
        List<Recipe> rows = new ArrayList<>();
        for (String line : Files.readAllLines(Path.of("recipes.tsv")).stream().skip(1).toList()) {
            if (line.isBlank()) continue;
            String[] f = line.split("\t", -1);
            if (f.length != 8 || f[0].isBlank() || f[1].isBlank() || f[2].isBlank()
                || Integer.parseInt(f[3]) < 1 || Integer.parseInt(f[6]) < 1 || Integer.parseInt(f[7]) < 1)
                throw new IllegalArgumentException("Invalid starter recipe: " + f[0]);
            rows.add(new Recipe(f[0], f[1], f[2], Integer.parseInt(f[3]), f[4], f[5],
                                Integer.parseInt(f[6]), Integer.parseInt(f[7])));
        }
        String url = System.getenv("RECIPE_DB_URL");
        if (url != null && !url.isBlank()) {
            try (Connection db = DriverManager.getConnection(url, System.getenv("RECIPE_DB_USER"),
                    System.getenv("RECIPE_DB_PASSWORD"));
                 Statement stmt = db.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT name, ingredients, instructions, cook_time, cuisine FROM recipes")) {
                while (rs.next()) rows.add(new Recipe(rs.getString(1), rs.getString(2),
                    rs.getString(3), rs.getInt(4), rs.getString(5), "", 0, 0));
            }
        }
        return List.copyOf(rows);
    }

    static Set<String> items(String input) {
        Set<String> out = new LinkedHashSet<>();
        for (String raw : input.toLowerCase(Locale.ROOT).split(",")) {
            String word = raw.strip().replaceAll("\\s+", " ");
            if (!word.isEmpty()) out.add(switch (word) {
                case "eggs" -> "egg";
                case "onions" -> "onion";
                case "tomatoes" -> "tomato";
                case "potatoes" -> "potato";
                case "bananas" -> "banana";
                case "dal", "lentil" -> "lentils";
                case "chickpea", "chana" -> "chickpeas";
                case "chilli", "chilies" -> "chili";
                default -> word;
            });
        }
        return out;
    }

    static List<Match> search(List<Recipe> rows, String input, String diet, int limit) {
        Set<String> have = items(input);
        have.removeAll(Set.of("salt","water"));
        List<Match> hits = new ArrayList<>();
        for (Recipe r : rows) {
            if (!diet.isEmpty() && !items(r.tags).contains(diet)) continue;
            Set<String> need = items(r.ingredients);
            need.removeAll(Set.of("salt","water"));
            int total = need.size();
            if (total == 0) continue;
            need.removeAll(have);
            if (!have.isEmpty() && (need.size() == total || need.size() > limit)) continue;
            hits.add(new Match(r, List.copyOf(need), 100 * (total - need.size()) / total));
        }
        hits.sort(Comparator.comparingInt(Match::percent).reversed()
            .thenComparingInt(m -> m.missing.size()).thenComparingInt(m -> m.recipe.minutes));
        return hits;
    }

    static String quote(String s) {
        if (s == null) return "null";
        StringBuilder out = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c < 32 || c == '"' || c == '\\') out.append(String.format("\\u%04x", (int)c));
            else out.append(c);
        }
        return out.append('"').toString();
    }
    static String json(Match m) {
        Recipe r = m.recipe;
        return """
            {"name":%s,"ingredients":%s,"steps":%s,"minutes":%d,"cuisine":%s,"tags":%s,
             "kcal":%s,"protein":%s,"percent":%d,"missing":%s}
            """.formatted(quote(r.name), quote(r.ingredients), quote(r.steps), r.minutes,
                quote(r.cuisine), quote(r.tags), r.kcal > 0 ? r.kcal : "null",
                r.protein > 0 ? r.protein : "null", m.percent,
                m.missing.stream().map(RecipeGenerator::quote).collect(Collectors.joining(",", "[", "]")));
    }

    static void send(HttpExchange x, int status, String type, String content) throws java.io.IOException {
        byte[] data = content.getBytes(UTF_8);
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.getResponseHeaders().set("X-Content-Type-Options","nosniff");
        x.sendResponseHeaders(status, data.length);
        try (var stream = x.getResponseBody()) { stream.write(data); }
    }

    static HttpServer start(int port, List<Recipe> rows) throws Exception {
        String page = Files.readString(Path.of("index.html"));
        HttpServer server = HttpServer.create(new InetSocketAddress(System.getenv().getOrDefault("RECIPE_BIND","127.0.0.1"), port), 0);
        server.createContext("/", x -> {
            String path = x.getRequestURI().getPath();
            String type = "application/json";
            if (!x.getRequestMethod().equals("GET")) {
                send(x,405,type,"{\"error\":\"GET only\"}");
            } else if (path.equals("/")) {
                send(x,200,"text/html",page);
            } else if (path.equals("/api/v1/recipes")) {
                try {
                    Map<String,String> q = new HashMap<>();
                    String raw = x.getRequestURI().getRawQuery();
                    if (raw != null) for (String pair : raw.split("&")) {
                        String[] kv = pair.split("=",2);
                        if (kv.length != 2 || !Set.of("ingredients","diet","maxMissing").contains(kv[0]))
                            throw new IllegalArgumentException();
                        q.put(kv[0],URLDecoder.decode(kv[1],UTF_8));
                    }
                    String diet = q.getOrDefault("diet","");
                    int limit = Integer.parseInt(q.getOrDefault("maxMissing","2"));
                    if (!Set.of("","vegan","vegetarian","gluten-free").contains(diet) || limit < 0 || limit > 10)
                        throw new IllegalArgumentException();
                    var results = search(rows,q.getOrDefault("ingredients",""),diet,limit);
                    send(x,200,type,results.stream().map(RecipeGenerator::json).collect(Collectors.joining(",","[","]")));
                } catch (IllegalArgumentException e) {
                    send(x,400,type,"{\"error\":\"Invalid search parameters\"}");
                }
            } else send(x,404,type,"{\"error\":\"Not found\"}");
        });
        server.start();
        return server;
    }
    public static void main(String[] args) throws Exception {
        var rows = catalog();
        if (args.length > 0 && args[0].equals("--export")) {
            if (System.getenv("RECIPE_DB_URL") != null)
                throw new IllegalStateException("Unset RECIPE_DB_URL before exporting starter recipes");
            Path site = Files.createDirectories(Path.of("site"));
            Files.writeString(site.resolve("index.html"), Files.readString(Path.of("index.html"))
                .replace("const offline=false;", "const offline=true;"));
            Files.writeString(site.resolve("recipes.json"), search(rows,"","",2).stream()
                .map(RecipeGenerator::json).collect(Collectors.joining(",","[","]")));
        } else if (args.length > 0 && args[0].equals("--cli")) {
            System.out.print("Ingredients (comma separated): ");
            var results = search(rows,new Scanner(System.in).nextLine(),"",2);
            if (results.isEmpty()) System.out.println("No matches. Try another ingredient.");
            for (var m : results) System.out.println(m.recipe.name + " | Missing: " + m.missing + "\n" + m.recipe.steps);
        } else {
            var server = start(args.length == 0 ? 8080 : Integer.parseInt(args[0]), rows);
            System.out.println("RecipeGenerator 1.1.0 at http://127.0.0.1:" + server.getAddress().getPort());
        }
    }
}
