# Git Report

## Repository status

- Current branch: `main`
- Current commit: `4c8e791` — `Flushed out Controller module, Included Imports and Functions including expanded method headers and explanatory comments.`
- Upstream: `origin/main`
- At the time of review, `main` matched `origin/main` and the working tree was clean.
- There are 108 commits reachable from the current `main` history.

## Latest commit

Commit `4c8e791` was made on 8 December 2026. It changed 22 files, with 893 insertions and 210 deletions. The changes cover controller, repository, and service scaffolding, including imports, method headers, comments, and message-processing structure.

The commit also:

- Moved the old `DatabaseController` into `DeprecatedAssets`.
- Added `Database/dematic-broker.db` and its SQLite `-wal` and `-shm` sidecar files.
- Created this report file, which was empty in that commit.

## Full commit history

All 108 commits reachable from `main`, in chronological order from the start of the project (30 November 2026) to the current date (8 December 2026).

### 2026-11-30 — Project setup and test commits

| Commit | Author | Subject |
| --- | --- | --- |
| `0d3b07d` | rjb1990 | Initial Commital |
| `17e6195` | rjb1990 | Test |
| `5c158fa` | JosephB2 | Add useless file |
| `da0483d` | josh-col | TestCommit |
| `1294787` | josh-col | This is a test |
| `7ea6507` | josh-col | CommitTest |

### 2026-12-01 — File structure, models, and initial scaffolding

| Commit | Author | Subject |
| --- | --- | --- |
| `15b53ec` | JosephB2 | Create file structure |
| `4a0f295` | JosephB2 | Add ExceptionStatus enum |
| `f1eccbc` | JosephB2 | Add MessageStatus enum |
| `753cf7e` | JosephB2 | Add fields of Message |
| `93eec82` | JosephB2 | Add fields of RoutingRule |
| `c34ba8d` | JosephB2 | Add fields of ExceptionRecord |
| `09b9e72` | JosephB2 | Add fields of InferenceResult |
| `a880b00` | JosephB2 | Add missing access modifiers |
| `2bb33b7` | JosephB2 | Add repository interfaces |
| `4002c17` | josh-col | Add fields and method headers to DataFeederService |
| `ac3aa75` | josh-col | Merge branch 'main' of https://github.com/rjb1990/HackCamp |
| `47739d4` | JosephB2 | Fix package declaration of model |
| `f77cd4d` | JosephB2 | Fix package declaration of repository |
| `17509cc` | josh-col | Add fields and method headers to controller classes |
| `bfcf62a` | JosephB2 | Add exception package |
| `70287a4` | JosephB2 | Merge branch 'main' of https://github.com/rjb1990/HackCamp |
| `3584e03` | JosephB2 | Add config package |
| `cede893` | josh-col | Add fields and method headers to MessageBrokerService |
| `3d34178` | josh-col | Merge branch 'main' of https://github.com/rjb1990/HackCamp |
| `e70cb9c` | josh-col | Add fields and method headers to rest of service |
| `6de755d` | josh-col | Fix class scope for packages |
| `64b5368` | JosephB2 | Apply small fixes to classes used by DataFeederService |
| `952e4af` | JosephB2 | Merge branch 'main' of https://github.com/rjb1990/HackCamp |
| `6f22d6b` | josh-col | Add test class |
| `6b4e11e` | JosephB2 | Add main to test |
| `3d4476a` | JosephB2 | Add getters and setters to Message class |
| `2bf36b8` | JosephB2 | Upload Ryan's diagrams |
| `e4b30c3` | josh-col | Add constructor for Message |
| `4b3c0a4` | josh-col | Merge branch 'main' of https://github.com/rjb1990/HackCamp |

### 2026-12-02 — Spring Boot restructure and database creation

| Commit | Author | Subject |
| --- | --- | --- |
| `62cd77c` | JosephB2 | Move java package folders to src |
| `94f7a30` | josh-col | Merge pull request #2 from rjb1990/folder-restructure |
| `807dad6` | JosephB2 | Implement Spring Boot project and structure |
| `6d69f0f` | Joseph B. | Delete .vscode directory |
| `4d22d9f` | Vovk5000 | Create database and set tables |
| `57b2da4` | Vovk5000 | Merge branch 'main' of https://github.com/rjb1990/HackCamp |
| `fc07776` | Vovk5000 | Create database and set tables |
| `1539833` | JosephB2 | Add .gitignore to root |
| `d14c9c1` | Vovk5000 | Merge branch 'main' of https://github.com/rjb1990/HackCamp |
| `e7ac82b` | Joseph B. | Merge pull request #3 from rjb1990/main |
| `6c4d51f` | josh-col | Implement Spring Boot folder structure (#4) |
| `53095ad` | Joseph B. | Delete .vscode directory |
| `fe6b756` | JosephB2 | Add Bootstrap to dashboard webpage |
| `76c4ade` | JosephB2 | Merge branch 'joseph' of https://github.com/rjb1990/HackCamp into joseph |

### 2026-12-03 — Controllers, repositories, dashboard, and feeder connection

| Commit | Author | Subject |
| --- | --- | --- |
| `b05dfc1` | josh-col | Create constructor for MessageBrokerService |
| `dd03612` | josh-col | Create constructor for Message Controller |
| `279ceea` | josh-col | Add comments to MessageBrokerService |
| `a509da9` | josh-col | Change repositories from interface to class |
| `981011d` | josh-col | Update processMessage to send message to MessageRepository |
| `f6e0b64` | JosephB2 | Modify layout of index.html template |
| `f09f446` | Joseph B. | Pull Josh's Java edits to joseph branch (#5) |
| `0658b69` | JosephB2 | Add data table to index.html |
| `5c3e75e` | JosephB2 | Add minor changes to index.html |
| `1c7efef` | josh-col | Add getMessages to controller and findAll to MessageRepository |
| `c125118` | Vovk5000 | Add dataset + set feeder + Make db connection |
| `a9e54a5` | Joseph B. | Add getMessage to controller and findAll to MessageRepository (#6) |
| `4a061f2` | Joseph B. | Delete .vscode directory |
| `439c043` | Joseph B. | Add basic layout to index.html using Bootstrap (#7) |
| `e34504c` | JosephB2 | Delete untracked file |
| `5f8d195` | josh-col | Merge branch 'main' into database |
| `1eba341` | Joseph B. | Add dataset + set feeder + Make db connection (#8) |
| `aa21855` | josh-col | Remove duplicate import |

### 2026-12-04 to 2026-12-05 — Dashboard data fixes

| Commit | Author | Subject |
| --- | --- | --- |
| `56a2219` | JosephB2 | Add constructors to MessageController and MessageBroker service + fix /messages error |
| `047b176` | josh-col | Fix MessageController and MessageBrokerService so that dummy data may be loaded onto dashboard (#9) |
| `d9bd334` | josh-col | Add comments to MessageRepository and save method to MessageBrokerService |

### 2026-12-07 — Model archetype refactor, merge conflict, and resolution

| Commit | Author | Subject |
| --- | --- | --- |
| `933caeb` | josh-col | Edit typo in comment |
| `64024cf` | JosephB2 | Modify UI to show a reasonable number of messages at once |
| `f127064` | JosephB2 | Add JDBC API to pom.xml |
| `919a186` | rjb1990 | Rework of Model Archetype structure into a modular records and symbol for better integration with SpringBoot. Assigned roles and jobs to other devs to better introduce these functions. Creation of DeprecatedAssets build to work around the changes as Messages.Java is no longer needed. |
| `986c08f` | josh-col | Add listing of messages method to MessageController |
| `4195082` | Ryan Barber | Rework of Model Archetype structure into a modular records and symbol… (#10) |
| `2384a90` | JosephB2 | Add modified version of Ryan's ExceptionRepository class |
| `dcd02d9` | JosephB2 | Modify UI to show a reasonable number of messages at once |
| `2933777` | JosephB2 | Add JDBC API to pom.xml |
| `693095d` | JosephB2 | Add modified version of Ryan's ExceptionRepository class |
| `83d78bd` | JosephB2 | Merge branch 'joseph' of https://github.com/rjb1990/HackCamp into joseph |
| `72f6ff1` | josh-col | Add return of specific message method to MessageController |
| `acc0aaf` | josh-col | Add receive method to MessageController |
| `0caa5c0` | josh-col | Fix MessageController details method message variable |
| `0d7c330` | josh-col | Remove unused method headers |
| `7aee4a6` | josh-col | Change name of broker to brokerService in MessageController |
| `29b741d` | josh-col | Add constructor to DashboardController |
| `6787e7f` | josh-col | Merge branch 'main' into josh-col |
| `e443386` | rjb1990 | Removal of Deprecated config class structure and amended into true configuration usage as required by Java/Spring deliverables. Commented and Structured for cross-team understanding. |
| `5415a52` | rjb1990 | Removal of deprecated assets and clean up of existing folder structure for better intended alignment of modular architecture. |
| `1aa2fd4` | JosephB2 | Amend columnLabel cases to match existing database |
| `a0f04e9` | rjb1990 | Cleaned the rest of the folder structure, included new empty base structures for the Services Class as requested. |
| `bd88998` | JosephB2 | Add contents of MessageRepository class |
| `815b10a` | josh-col | Create DashboardController methods and better constructor |
| `99bf37e` | Ryan Barber | Josh col (#11) |
| `a4e0941` | josh-col | Remove comments from MessageRepository |
| `d4d828a` | JosephB2 | Create empty AuditRepository class |
| `53ed4ee` | Ryan Barber | Model archetype refactor (#13) |
| `2f7dd87` | Ryan Barber | Merge branch 'main' into joseph |
| `88cf7c4` | Ryan Barber | Joseph (#12) |
| `e97d931` | josh-col | Merge branch 'main' into josh-col |
| `e1667cb` | josh-col | Create other controller files |
| `ddd45ce` | josh-col | Create ApiExceptionHandler controller |
| `293caf1` | Vovk5000 | Rebuild DataFeederService |
| `49ce507` | vovk5000 | Rebuild DataFeederService (#16) |
| `f7d1b39` | josh-col | Merge branch 'main' of https://github.com/rjb1990/HackCamp |
| `f0f97e0` | josh-col | Fix Serhii merge problem (#17) |

### 2026-12-08 — Module scaffolding build-out

| Commit | Author | Subject |
| --- | --- | --- |
| `4c8e791` | rjb1990 | Flushed out Controller module, Included Imports and Functions including expanded method headers and explanatory comments. |

## Contributors

Commits on `main` were authored under the following names: rjb1990 / Ryan Barber, JosephB2 / Joseph B., josh-col, and Vovk5000 / vovk5000.

## Follow-up items recorded

- Message persistence needs to be aligned with the pre-existing database source and schema once that source is confirmed.
- The message repository/service insert contract and list responsibilities need to be reconciled.
- `pom.xml` still has a duplicate `jackson-databind` dependency; the last Maven compile attempt stopped during POM validation before Java compilation.
- The SQLite database and its `-wal`/`-shm` sidecars are tracked in the latest commit. Confirm whether those files are intended to be versioned before future database changes.

## Scope of this update

This report was populated from Git status, commit history, and the latest commit summary. No application source, database, commit, or remote branch was changed as part of this report update.