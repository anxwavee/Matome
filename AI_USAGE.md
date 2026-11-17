# AI Usage — SIS 4 (MVVM refactor)

## 1. Which AI tools did I use?

- **Claude** (Anthropic) — as a step-by-step tutor for the whole SIS 4 refactor.
- Android Studio autocomplete while typing the code.

## 2. What did I use AI for?

- **Planning.** Claude read my SIS 3 code and suggested refactoring the **All tasks** screen, because it already had
  filter chips and a task list. Together we wrote the plan in `design/architecture.md`
  (screens, ViewModel, `TasksUiState` fields, events, repository, "trace one click").
- **Explaining the concepts** before each step: what a Repository is, why `suspend` and `delay()` are needed,
  why `_uiState` is private and `uiState` is public, what `copy()` does, why a ViewModel survives rotation,
  what `collectAsStateWithLifecycle()` does, and why the screen should be stateless.
- **Code.** Claude gave me the code for `TaskRepository`, `TasksUiState`, `TasksViewModel`, `TasksRoute`, the stateless
  `TasksScreen` with the four state previews, the lifecycle logs in `MainActivity`, and the two Gradle dependencies
  (`lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`).
- **Git problems.** Help with a failed push (DNS error, then "non-fast-forward" because GitHub had commits I didn't
  have locally) — solved with a rebase instead of a force push.
- **Writing.** Help writing the README architecture section, the rotation explanation and this file.

## 3. What did I do myself?

- Typed the code into the project step by step, built it after each step and fixed the build problems.
- Ran the app on the emulator and did the rotation test: search, filter and checkboxes stayed after rotating.
- Tested the error state with `shouldFail = true` and the *Retry* button.
- Collected the Logcat output for the README.
- Checked that every preview (loading, content, empty, error) shows in the Preview panel.

## 4. How did I check that the AI's code was correct?

- Built the project after every step (Build → Assemble Project).
- Checked the Logcat: `TasksViewModel init` appears **once**, the Activity goes through
  `onDestroy → onCreate` on every rotation, and `onCleared` appears only after pressing Back.
  This proves the ViewModel survived and the Activity did not.
- Checked the assignment checklist item by item (private `MutableStateFlow` + public `StateFlow`, only `val` in
  `UiState`, updates with `copy()`, 4 states, 4 actions, no filtering inside composables, Route with
  `collectAsStateWithLifecycle()`).

## 5. Where did AI put logic in the wrong layer, and how did I move it?

In SIS 3 (written with AI help), the filtering logic lived **inside the `TasksScreen` composable**:

```kotlin
var selectedFilter by remember { mutableStateOf(TaskFilter.All) }

val visibleTasks = when (selectedFilter) {
    TaskFilter.All -> tasks
    TaskFilter.Urgent -> tasks.filter { it.isUrgent && !it.isCompleted }
    TaskFilter.Today -> tasks.filter { it.isDueToday && !it.isCompleted }
    TaskFilter.Done -> tasks.filter { it.isCompleted }
}
```

The screen also read the data directly from `SampleData.tasks` as a default parameter.

This was wrong for two reasons:
1. **Business logic in the UI layer.** Filtering is a decision about data, so it belongs in the ViewModel. The
   screen should only draw what it is given.
2. **The filter was lost on rotation.** `remember` keeps state only while the composable is alive. When the
   Activity is recreated after rotation, the state is gone and the filter jumps back to "All".

**How I moved it:**
- The `when (filter)` block moved into a private `applyFilters()` function in `TasksViewModel`,
  together with the new search by title and description.
- `selectedFilter` (and the new `searchQuery`) moved into `TasksUiState`, so they live in the ViewModel and
  survive rotation.
- The data moved from `SampleData` into `TaskRepository`, which the ViewModel asks for the tasks.
- `TasksScreen` now only shows `uiState.tasks` and calls `onFilterSelected(filter)` when a chip is tapped.
  It has no `remember`, no filtering and no `SampleData`.

## 6. What did I learn?

- The difference between state that belongs in the ViewModel (data, and things the user would be annoyed to lose
  on rotation: search, filter, completed tasks) and UI state where `remember` is still fine.
- Events go up, state comes down: the screen reports what the user did, the ViewModel decides what changes.
- Because `TasksScreen` only takes `uiState` and lambdas, I can preview the loading, empty and error states
  without running the app.
