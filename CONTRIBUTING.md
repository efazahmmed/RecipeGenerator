# RecipeGenerator 1.1.0

Turn a list of pantry ingredients into dinner ideas. Try **eggs, onions, tomato** to see a tomato omelette missing only oil. Add oil to move it to Ready to cook.

[Live demo](https://efazahmmed.github.io/RecipeGenerator/) · [API reference](API.md) · [DIU SEC workshop](WORKSHOP.md) · [Contribute](CONTRIBUTING.md)

Switch to **বাংলা** and try **ডিম, পেঁয়াজ, টমেটো, তেল**. The interface supports mixed Bangla and English input. The ten starter recipes include Bangla instructions. Imported MySQL recipes keep their original text.

## Run locally

Use a JDK 17 or newer. From the repository root run:

```sh
javac -encoding UTF-8 -d build RecipeGenerator.java RecipeTest.java
java -cp build RecipeTest
java -cp build RecipeGenerator
```

Open **http://127.0.0.1:8080**. Stop with Ctrl+C. Pass a port instead (e.g. `java -cp build RecipeGenerator 8181`) or use `java -cp build RecipeGenerator --cli` for the console. On Windows you can also double-click **Start.cmd** with a JDK on PATH.

## Docker

With Docker running, execute these commands from the repository root. The image runs tests during the build and serves the starter catalogue as a non-root user.

```sh
docker build -t recipegenerator:1.1 .
docker run --rm -p 127.0.0.1:8080:8080 recipegenerator:1.1
```

## What changed in 1.1.0

- English and Bangla ingredient search, controls, nutrition labels and cooking instructions.
- Static export for GitHub Pages, browser search tests, container build and contributor workshop.
- API examples, project architecture and pull request guidance.

## Architecture

```mermaid
flowchart TD
  A["Starter recipes"] --> B["Java catalogue"]
  M["Optional MySQL"] --> C["Local server"]
  B --> C
  C --> D["JSON search API"]
  D --> E["Local browser"]
  B --> F["Static export without MySQL"]
  F --> G["GitHub Pages demo"]
  G --> H["Search in browser"]
```

## Static demo and tests

After compiling, unset RECIPE_DB_URL and run these commands with Node 20 or newer.

```sh
java -cp build RecipeGenerator --export
node test-search.cjs
```

Serve the generated site directory over HTTP, for example with `python -m http.server 8000 --directory site --bind 127.0.0.1`. The static version downloads recipes.json once and searches locally. The Java version sends the pantry to the local server. Both store preferences in the current browser.

[English screenshot](https://efazahmmed.github.io/RecipeGenerator/english.png) · [Bangla screenshot](https://efazahmmed.github.io/RecipeGenerator/bangla.png)

## Features introduced in 1.0.0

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

## Before opening a pull request

See [the workshop](WORKSHOP.md) for starter tasks and acceptance criteria. Check open issues and discuss changes that affect data formats or matching rules. Use a feature branch in your fork.

Compile the Java files and run RecipeTest as described in the README. Run the static export and test-search.cjs as well. If adding a recipe, include a unique name, a Bangla label and matching instructions in index.html. Verify both language modes using the same ingredient list.

Do not include generated build or site directories in your pull request. Describe limitations honestly and document any testing you could not perform.
