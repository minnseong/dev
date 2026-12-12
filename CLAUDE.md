# dev — Study Project Rules

## Branch strategy

Always work directly on `main`. Never create feature branches.
This is a personal study repo — branch overhead adds no value here.

## Commit rules

Split commits by logical unit of work (one topic, one fix, one experiment per commit).
Never batch unrelated changes into a single commit.

### Message format

```
<type>(<scope>): <subject>

[optional body]
```

**Types:**
- `feat` — new sample code or new technology applied
- `study` — notes, comments, or understanding-driven edits
- `fix` — bug fix in existing study code
- `refactor` — restructure without behavior change
- `chore` — build, config, or tooling changes
- `docs` — README or documentation only

**Scope:** the module/package (e.g., `java/concurrency`, `kotlin/library`, `java/redis`)

**Subject:** imperative, lowercase, no period, under 72 chars

### Examples

```
feat(java/concurrency): add ReentrantLock vs synchronized comparison
study(kotlin/library): add comments explaining Querydsl fetchResults removal
fix(java/redis): correct TTL unit in CustomCacheable annotation
chore(java): upgrade Redisson to 3.25.0
```
