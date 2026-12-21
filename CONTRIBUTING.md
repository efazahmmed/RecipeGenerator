# Contributing to RecipeGenerator

Fork the repository, make a branch and run the README build and tests from the project root with RECIPE_DB_URL unset. Open a pull request explaining the user need, what changed and how you tested it. Include screenshots for interface changes.

- Recipes belong in recipes.tsv, one line per serving. Preserve eight tab-separated columns. Include quantities in instructions, comma-separated ingredients and applicable tags. Tag vegan meals vegetarian too. Explain the source of your nutrition estimates in the pull request. Use original instructions or material you have permission to share.
- For an alias, add both a positive match and an unrelated ingredient test to RecipeTest.java.
- Report bugs with your Java version, input, filters, expected and observed results. Remove credentials and personal information.
- Keep compiled classes, local settings and database dumps out of commits. Submit only work you can contribute under MIT.

First contribution idea for DIU SEC members: test one Bangladeshi recipe with locally available ingredients and propose an improvement based on your experience.
