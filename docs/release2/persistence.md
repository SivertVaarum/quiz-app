# Persistence Strategy

We looked at two ways to store quizzes:

- **Document metaphor (desktop style):** The user picks where to open or save a file (e.g. a JSON file). Nothing happens behind the scenes.
- **Implicit storage (app style):** The app saves data automatically in a hidden location and restores it next time.

We kept the document metaphor because the app already lets the user choose JSON files. `FilePickerUtil` opens a file dialog and `QuizPersistence` reads/writes that file with Jackson.

### Why this fits us
- Users always know where the quiz lives and can share it by e‑mail or Git.
- Teams can keep quizzes in a shared `quiz-archive` folder.
- There’s no hidden cache that can go out of sync.

### What we give up
- Users must remember to save.
- We don’t restore the last quiz automatically.

For our release, being explicit and keeping quizzes as files is the safest choice.
