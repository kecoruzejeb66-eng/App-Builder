# HASH3 managed database

Storage is automatically connected. No external database URL, anon key, or SQL setup is required. Each app has isolated collections and app-scoped sessions.

Use data/Hash3Database.kt from repositories. Add OkHttp 4.12.0, Gson 2.11.0, and kotlinx-coroutines-android 1.8.1 to app/build.gradle.kts. Store only the returned app token in private SharedPreferences. Add INTERNET permission.

backend/collections.json maps collection names to private (only creator can read) or public (signed-in app users can read). Only creators can edit/delete their records. Never store secrets or trusted balances/rewards in client-editable records. Records are limited to 64 KiB; list requests support limit and offset. Media upload and trusted payment/reward operations need separately implemented services, not these records.

Before Publish, only the studio developer can sign in and test. After Publish, confirmed accounts can sign in. Registration uses the existing managed account service and requires email confirmation. Accounts share the managed sign-in service; app sessions and records are scoped to one project.

The managed endpoint must be deployed by publishing the HASH3 STUDIO website before an APK can reach it. This is separate from the developer's Publish APK action. Existing external-backend apps need an agent update and a fresh APK; existing external data is not automatically imported.
