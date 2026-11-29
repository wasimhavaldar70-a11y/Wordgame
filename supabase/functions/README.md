# Word Hunt — Supabase Backend Setup

1. Run the SQL migration in `supabase/migrations/001_word_hunt_schema.sql` against your Supabase project (`supabase db push`).
2. Deploy Edge Functions (`initialize-player`, `synchronize-player-progress`, `get-leaderboard`, `claim-daily-reward`, `submit-level-completion`) using the service-role key on the server only.
3. In Google AI Studio, open the **Secrets** panel and configure:
   - `SUPABASE_URL` (your `https://<project-ref>.supabase.co` URL)
   - `SUPABASE_ANON_KEY` (your public anon key — never use the service-role key on Android)
4. Without Supabase secrets configured, Word Hunt automatically runs in full offline-first mode using Room local storage and queues attempts for sync once linked.
