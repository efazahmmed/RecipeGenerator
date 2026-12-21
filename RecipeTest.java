import java.net.*;
import java.net.http.*;
import java.util.*;

public class RecipeTest {
    static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }
    public static void main(String[] args) throws Exception {
        var rows = RecipeGenerator.catalog();
        var exact = RecipeGenerator.search(rows," Eggs, tomatoes, onion, oil, egg ","vegetarian",0);
        check(exact.stream().anyMatch(m -> m.recipe().name().equals("Tomato omelette") && m.percent()==100),"alias");
        var near = RecipeGenerator.search(rows,"banana","",1);
        check(near.stream().anyMatch(m -> m.missing().equals(List.of("yogurt"))),"missing");
        check(RecipeGenerator.search(rows,"banana","vegan",1).stream()
            .noneMatch(m -> m.recipe().name().equals("Banana lassi")),"diet");
        check(RecipeGenerator.search(rows,"unknownitem","",2).isEmpty(),"no overlap");
        check(RecipeGenerator.search(rows,"","gluten-free",2).stream()
            .allMatch(m -> m.recipe().tags().contains("gluten-free")),"gluten");
        var server = RecipeGenerator.start(0,rows);
        try {
            var client = HttpClient.newHttpClient();
            String base = "http://127.0.0.1:"+server.getAddress().getPort();
            for (String path : List.of("/","/api/v1/recipes?ingredients=banana%2Cyogurt&maxMissing=0",
                    "/api/v1/recipes?diet=bad","/api/v1/recipes?maxMissing=-1","/secret")) {
                var res = client.send(HttpRequest.newBuilder(URI.create(base+path)).GET().build(),
                        HttpResponse.BodyHandlers.ofString());
                int expected = path.equals("/secret") ? 404 : path.contains("bad") || path.contains("-1") ? 400 : 200;
                check(res.statusCode()==expected,path);
                if (path.contains("banana")) check(res.body().contains("Banana lassi") && res.body().contains("\"missing\":[]"),"API");
            }
        } finally { server.stop(0); }
        System.out.println("Recipe and HTTP checks passed.");
    }
}
