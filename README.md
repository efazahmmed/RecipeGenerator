# RecipeGenerator 1.0.0

Turn a list of pantry ingredients into dinner ideas. Try **eggs, onions, tomato** to see a tomato omelette missing only oil. Add oil to move it to Ready to cook.

## Run locally

Use a JDK 17 or newer. From the repository root run:

```sh
javac -encoding UTF-8 -d build RecipeGenerator.java RecipeTest.java
java -cp build RecipeTest
java -cp build RecipeGenerator
```

Open **http://127.0.0.1:8080**. Stop with Ctrl+C. Pass a port instead (e.g. `java -cp build RecipeGenerator 8181`) or use `java -cp build RecipeGenerator --cli` for the console. On Windows you can also double-click **Start.cmd** with a JDK on PATH.

## What changed in 1.0.0

- Local browser UI with ingredient shortcuts, saved pantry, dietary filters and expandable instructions. Reset pantry clears the saved choices.
- Ten single-serving starter recipes including aloo bhorta and masoor dal. No database required.
- Ranked matches with ingredient aliases, missing items, estimated calories and protein. Amounts are approximate and vary with portions and brands. Diet tags describe ingredients only. Check packaged products and allergens separately.
- Read-only JSON API and automated Java tests. The console and optional MySQL import remain available.

## Search API

```sh
curl "http://127.0.0.1:8080/api/v1/recipes?ingredients=banana,yogurt&maxMissing=0&diet=vegetarian"
```

GET /api/v1/recipes returns an array. Each object has name, ingredients (comma-separated), steps, minutes, cuisine, tags, kcal, protein (grams), percent and missing (array). Unknown nutrition is null.

| Query | Default | Meaning |
| --- | --- | --- |
| ingredients | blank | Comma-separated pantry. Blank or only salt and water browses the full catalogue within the diet. |
| maxMissing | 2 | Integer 0–10. Use 0 for complete matches. Ignored when browsing. |
| diet | blank | vegan, vegetarian, gluten-free or blank for all |

We ignore case, duplicate items, salt and water. Common aliases include eggs/egg, dal/lentils and chana/chickpeas. A search requires at least one shared ingredient. Percent is the fraction of distinct required ingredients present, rounded down to a whole percentage. Ties prefer fewer missing items and then shorter cooking time. Quantities are not checked. Invalid filters return 400, unknown routes 404 and other methods 405.

## Optional MySQL import

Set RECIPE_DB_URL (example jdbc:mysql://localhost:3306/recipe_db), RECIPE_DB_USER and RECIPE_DB_PASSWORD in your local environment. Use a read-only database account and keep secrets out of Git. Include Connector/J on the runtime classpath:

```sh
java -cp "build:mysql-connector-j-9.3.0.jar" RecipeGenerator
```

On Windows use a semicolon instead of the colon between classpath entries. The server reads recipes(name, ingredients, instructions, cook_time, cuisine) at startup and appends them to the starter set. Use comma-separated ingredients and minutes. Imported rows lack diet and nutrition metadata and are excluded when filtering by diet. Restart after changes. Only import data you intend to expose to local users. The server binds to loopback and has no authentication.

## Contribute

DIU Software Engineering Club members and other contributors are welcome. Try a regional recipe, an ingredient alias with a regression test, or a keyboard accessibility improvement. See [CONTRIBUTING.md](CONTRIBUTING.md).

## Licence

Original code and starter data are under the [MIT licence](LICENSE). MySQL Connector/J is a separate third-party component distributed under its own terms.
