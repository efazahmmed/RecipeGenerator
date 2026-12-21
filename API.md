# RecipeGenerator API v1

The Java server listens on 127.0.0.1:8080 by default. The static demo offers a catalogue download, with search performed in the browser. It does not host the Java API.

## Example

```sh
curl -G http://127.0.0.1:8080/api/v1/recipes --data-urlencode "ingredients=banana" --data-urlencode "diet=vegetarian" --data-urlencode "maxMissing=1"
```

Expected response from the starter catalogue:

```json
[{
  "name": "Banana lassi",
  "ingredients": "banana,yogurt",
  "steps": "Blend one medium banana and 180 g plain whole milk yogurt with a splash of cold water until smooth. Serve chilled.",
  "minutes": 3,
  "cuisine": "South Asian",
  "tags": "vegetarian,gluten-free",
  "kcal": 215,
  "protein": 8,
  "percent": 50,
  "missing": ["yogurt"]
}]
```

## GET /api/v1/recipes

| Optional key | Values |
| --- | --- |
| ingredients | URL-encoded comma-separated English names. The UI translates known Bangla inputs before searching. |
| diet | Empty, vegetarian, vegan or gluten-free |
| maxMissing | Integer 0 to 10, default 2 |

An empty pantry browses all recipes within the diet. All required items are listed as missing when browsing. Otherwise at least one ingredient must match. The service ranks by percentage present, fewer missing items and shorter cooking time. It ignores salt, water and duplicates. Measurements are not compared.

HTTP 200 returns a UTF-8 JSON array, including [] when nothing matches. Calories and protein grams are estimated per serving. Legacy records return null for those values and empty tags. Invalid query keys, diets or limits return 400, unknown paths 404 and unsupported methods 405. Errors are JSON objects with an error string.

## Public catalogue

[recipes.json](https://efazahmmed.github.io/RecipeGenerator/recipes.json) is a static snapshot of the starter recipes using the same response shape as the unfiltered endpoint. No credentials or MySQL data are needed. Keep the local API behind a trusted network boundary. It has no authentication, rate limiting or cross-origin access configuration.
