# FieldSync

An offline-first field-agent Android app for recording shop visits. Visits are saved in Room immediately and remain available on the device; WorkManager attempts synchronization when a network connection is available.

## Run

Open the project in Android Studio and run the `app` configuration on an emulator or device. A compatible Android SDK and JDK are required. From the project root:

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Architecture

- **Presentation:** Jetpack Compose screens and a Hilt-provided `VisitsViewModel` manage today's visit list and the add-visit form.
- **Domain:** visit and status models, repository/service/scheduler contracts, and `SyncVisitsUseCase`.
- **Data:** Room is the source of truth. `RoomVisitRepository` creates UUIDs and stores new visits as `PENDING`; the fake sync service simulates a remote endpoint.
- **DI:** Hilt provides the database, repository, and `HiltWorkerFactory`.
- **Background work:** `WorkManagerVisitSyncScheduler` enqueues unique, connectivity-constrained WorkManager jobs. `SyncVisitsWorker` delegates sync orchestration to the domain use case and retries transient failures using exponential backoff.

## Offline storage and synchronization

Saving a visit writes it to Room before scheduling any network work. The UI observes Room as a Flow, so it displays local data immediately and reflects status changes without a separate cache. Pending, interrupted, and retryable rows are retried; successful uploads update their status to `SYNCED`. Each upload carries the visit UUID, which is the idempotency key used by the fake service to avoid accepting the same visit twice.

The fake service accepts uploads when WorkManager runs with connectivity, and uses the visit UUID to avoid accepting the same visit twice during the app process. While offline, visits stay queued in `PENDING` and the UI shows “WAITING TO SYNC”; active uploads are marked `SYNCING`. Transient I/O failures return the visit to pending and WorkManager retries with exponential backoff. The retry test injects a fail-once service to verify this path without making normal first attempts fail.

## Tests

`VisitRepositoryTest` uses Robolectric and Room to verify persistence after database reopen, retry after a transient upload failure, and the observable `SYNCING` → `SYNCED` status transition.

## Limitation and future improvement

The sync service is in-memory simulation, not a real backend, so its accepted-ID ledger does not survive process termination and there is no server-side conflict handling. A production improvement would replace it with an authenticated API that enforces UUID-based idempotency and reports durable server acknowledgements.
