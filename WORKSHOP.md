# DIU SEC | Contribute to RecipeGenerator

A proposed 75-minute session for students working in Java, web development, testing or Bangla localisation. No event date or club endorsement is assumed.

## Invitation draft

Bring a laptop, a GitHub account and a recipe you know well. We'll run RecipeGenerator, look for a real problem and learn how to propose a fix. Beginners can pair with a reviewer. A useful bug report is welcome even if you don't submit code.

## Facilitator plan

| Minutes | Activity | Outcome |
| --- | --- | --- |
| 0–10 | Show the demo. Search for eggs, onion and tomato, then add oil. | Explain why a missing item changes the match. |
| 10–20 | Switch to Bangla. Try a local ingredient spelling and a narrow screen. | Record one reproducible observation. |
| 20–30 | Check existing issues, fork and run tests. | Choose a distinct user problem and agree on acceptance criteria. |
| 30–55 | Work individually or in pairs. Reproduce the problem before changing code. | A small fix or a well-documented report. |
| 55–70 | Review another team's change. Test English, Bangla and filters. | Feedback with steps and expected results. |
| 70–75 | Demonstrate improvements and list follow-ups. | A maintainer reviews submissions on their merits. |

## Starter work with acceptance criteria

- Ingredient spellings. Support a documented spelling from local users. Test a positive example and an unrelated food in Java and the demo.
- Pantry quantities. Design a way to flag quantities as unknown without falsely promising that one egg is enough for a two-egg recipe.
- Regional dishes. Add one original recipe with quantities, Bangla text and an estimate calculation. Test the complete and one-missing searches.
- Keyboard access. Test the entire workflow without a mouse, document any lost focus and add a reproducible check.
- Database integration. Test an isolated MySQL instance with a legacy row including quotes and newlines. Never use personal credentials or production data.
- API consistency. Compare the Java and browser result order for a varied set of real pantry lists.

## Review checklist

Check related issues first. Avoid duplicate submissions and splitting one fix into cosmetic pull requests. Include tests, respect licences and remove personal data. Reviewers should explain the reason for each requested change. Merge only when the work improves the project and checks pass.

[Open an issue](https://github.com/efazahmmed/RecipeGenerator/issues/new) · [Contribution guide](CONTRIBUTING.md)
