# 3. The engine: reflection and annotations

## Beginner
**How does the engine call the method named in the sheet?** Java reflection: `Method.invoke`.
`KeywordRegistry` finds the methods once with `getMethods()` and keeps a name-to-method map.

**Why not an if/else chain?** Every new keyword would need an engine change (sheet Legacy_v1 and
the `Engine` Javadoc show the 2022 version). Reflection keeps the engine closed for change and
open for extension.

## Intermediate
**Why the `@Keyword` annotation?** Without it, any public method is callable from a sheet,
including `getClass`, `wait` and `notify`. The annotation also carries aliases for old sheets.

**What is `InvocationTargetException`?** The wrapper reflection puts around an exception thrown
by the invoked method. `Engine.execute` unwraps it into `StepFailedException` with the row number.

**Why must keyword methods take a `TestStep`?** The step carries locator and data. In 2022 they
were static fields, which made every class depend on hidden global state.

## Advanced
**How do you catch a typo before the browser starts?** Validate at build time: `WorkbookTest`
checks every keyword against the registry and parses every locator.

**Reflection versus a map of lambdas?** `Map.of("click", keywords::click, ...)` is checked by the
compiler and faster to navigate in an IDE, but every keyword needs a registration line.
Reflection plus annotations needs none. Both are valid; say why you chose one.

**How do you support keywords from several classes?** Build one registry per class and merge, or
scan a package; keep the duplicate-name check.

## Scenarios
- A sheet row says `clickSearch`, which was renamed. The 2022 engine skipped it silently and the
  test "passed". Now it fails: "Unknown keyword 'clickSearch' at row 9. Known keywords: ...".

## Common mistakes
Looping over all methods for every row; calling static methods through an instance; swallowing
exceptions; naming a method `wait()` (it clashes with `Object.wait`).

## Official documentation
- Java reflection: https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/reflect/package-summary.html
- Annotations tutorial: https://docs.oracle.com/javase/tutorial/java/annotations/
