# Issue tracker: Local Markdown

Issues and specs for this repo live as markdown files in `.scratch/`.

## Conventions

- One feature per directory: `.scratch/<feature-slug>/`
- The spec is `.scratch/<feature-slug>/spec.md`
- Implementation issues are one file per ticket at `.scratch/<feature-slug>/issues/<NN>-<slug>.md`, numbered from `01`, never a single combined tickets file
- Triage state is recorded as a `Status:` line near the top of each issue file (see `triage-labels.md` for the role strings)
- Comments and conversation history append to the bottom of the file under a `## Comments` heading
- **Close**: when a ticket's work is done, set its `Status:` line to `resolved` (and the spec's once every ticket is resolved)

## Progress

`.scratch/PROGRESS.md` is the human-readable answer to "where are we?". Keep it in sync with the issue files, which
remain the source of truth. Update it in the same step as any of these:

- creating a spec or tickets (add the feature under **Active** with every ticket unchecked),
- claiming a ticket (mark it `[~]` and set **Now**),
- resolving a ticket (mark it `[x]`, bump the count, set **Next**),
- stopping before a ticket is done (write where the work stopped and what remains on that ticket's line),
- resolving the last ticket (move the feature to **Done** as one line).

Always refresh the `Updated:` date. Format:

```markdown
# Progress

Updated: YYYY-MM-DD

## Now

- <feature-slug> 02: <what is being done, or where it stopped>

## Active

### <feature-slug>: <title>

Spec: `.scratch/<feature-slug>/spec.md` · 1/3 resolved · Next: 02

- [x] 01 <ticket title>
- [~] 02 <ticket title>: stopped at <...>
- [ ] 03 <ticket title>: blocked by 02

## Done

- <feature-slug>: <title> (3/3, YYYY-MM-DD)
```

## Location and git

`.scratch/` is listed in `.gitignore`, so it never enters git and exists only in the main checkout.
Inside a worktree (e.g. `.claude/worktrees/*`), read and write the main checkout's copy:
`"$(git rev-parse --path-format=absolute --git-common-dir)/../.scratch"`. Never create a `.scratch/` inside a worktree.

## When a skill says "publish to the issue tracker"

Create a new file under `.scratch/<feature-slug>/` (creating the directory if needed).

## When a skill says "fetch the relevant ticket"

Read the file at the referenced path. The user will normally pass the path or the issue number directly.

## Wayfinding operations

Used by `/wayfinder`. The **map** is a file with one **child** file per ticket.

- **Map**: `.scratch/<effort>/map.md` (the Notes / Decisions-so-far / Fog body).
- **Child ticket**: `.scratch/<effort>/issues/NN-<slug>.md`, numbered from `01`, with the question in the body. A `Type:` line records the ticket type (`research`/`prototype`/`grilling`/`task`); a `Status:` line records `claimed`/`resolved`.
- **Blocking**: a `Blocked by: NN, NN` line near the top. A ticket is unblocked when every file it lists is `resolved`.
- **Frontier**: scan `.scratch/<effort>/issues/` for files that are open, unblocked, and unclaimed; first by number wins.
- **Claim**: set `Status: claimed` and save before any work.
- **Resolve**: append the answer under an `## Answer` heading, set `Status: resolved`, then append a context pointer (gist + link) to the map's Decisions-so-far in `map.md`.
