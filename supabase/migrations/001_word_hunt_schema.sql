-- ============================================================================
-- WORD HUNT — Production PostgreSQL Schema & Zero-Trust RLS Migration (v001)
-- Deploy to Supabase via `supabase db push`
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. PLAYER TABLES
CREATE TABLE IF NOT EXISTS public.profiles (
    player_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    display_name TEXT NOT NULL CHECK (char_length(display_name) BETWEEN 1 AND 32),
    avatar_emoji TEXT NOT NULL DEFAULT '🦊',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.player_progress (
    player_id UUID PRIMARY KEY REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    highest_unlocked_level INT NOT NULL DEFAULT 1 CHECK (highest_unlocked_level >= 1),
    current_world INT NOT NULL DEFAULT 1 CHECK (current_world BETWEEN 1 AND 10),
    total_xp INT NOT NULL DEFAULT 0 CHECK (total_xp >= 0),
    current_rank TEXT NOT NULL DEFAULT 'New Explorer',
    total_stars INT NOT NULL DEFAULT 0 CHECK (total_stars >= 0),
    levels_completed INT NOT NULL DEFAULT 0 CHECK (levels_completed >= 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.player_sessions (
    session_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    device_platform TEXT NOT NULL DEFAULT 'android',
    started_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 2. PUZZLE TABLES
CREATE TABLE IF NOT EXISTS public.word_categories (
    category_id TEXT PRIMARY KEY,
    display_name TEXT NOT NULL,
    emoji TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS public.word_dictionary (
    word_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    word_text TEXT NOT NULL CHECK (word_text ~ '^[A-Z]{3,18}$'),
    category_id TEXT NOT NULL REFERENCES public.word_categories(category_id),
    difficulty TEXT NOT NULL CHECK (difficulty IN ('BEGINNER','EASY','NORMAL','HARD','EXPERT','LEGENDARY')),
    language_code TEXT NOT NULL DEFAULT 'en',
    definition TEXT,
    educational_fact TEXT,
    UNIQUE (word_text, language_code)
);

CREATE TABLE IF NOT EXISTS public.worlds (
    world_id INT PRIMARY KEY CHECK (world_id BETWEEN 1 AND 10),
    name TEXT NOT NULL,
    level_start INT NOT NULL,
    level_end INT NOT NULL,
    theme_config JSONB NOT NULL DEFAULT '{}'::jsonb
);

CREATE TABLE IF NOT EXISTS public.level_configs (
    level_id INT PRIMARY KEY CHECK (level_id >= 1),
    world_id INT NOT NULL REFERENCES public.worlds(world_id),
    grid_size INT NOT NULL CHECK (grid_size IN (6, 8, 10, 12, 15, 18)),
    target_words JSONB NOT NULL,
    hidden_word_positions JSONB NOT NULL DEFAULT '[]'::jsonb,
    difficulty TEXT NOT NULL,
    timer_duration INT CHECK (timer_duration IS NULL OR timer_duration > 0),
    score_thresholds JSONB NOT NULL DEFAULT '{"star2":250,"star3":420}'::jsonb,
    puzzle_seed BIGINT NOT NULL,
    configuration_version INT NOT NULL DEFAULT 1,
    active_status BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS public.level_attempts (
    attempt_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    level_id INT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at TIMESTAMPTZ,
    selected_word_paths JSONB NOT NULL DEFAULT '[]'::jsonb,
    score INT NOT NULL DEFAULT 0 CHECK (score >= 0),
    time_taken INT NOT NULL DEFAULT 0 CHECK (time_taken >= 0),
    result TEXT NOT NULL CHECK (result IN ('IN_PROGRESS','VICTORY','FAILURE')),
    validation_status TEXT NOT NULL DEFAULT 'PENDING' CHECK (validation_status IN ('PENDING','VERIFIED','REJECTED','UNVERIFIED')),
    idempotency_key TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS public.level_completions (
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    level_id INT NOT NULL,
    best_score INT NOT NULL CHECK (best_score >= 0),
    best_stars INT NOT NULL CHECK (best_stars BETWEEN 1 AND 3),
    best_time INT NOT NULL CHECK (best_time >= 0),
    completed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (player_id, level_id)
);

CREATE TABLE IF NOT EXISTS public.puzzle_words (
    puzzle_word_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    level_id INT NOT NULL REFERENCES public.level_configs(level_id) ON DELETE CASCADE,
    word_text TEXT NOT NULL,
    is_golden BOOLEAN NOT NULL DEFAULT FALSE,
    is_secret BOOLEAN NOT NULL DEFAULT FALSE
);

-- 3. ECONOMY TABLES (IMMUTABLE LEDGER)
CREATE TABLE IF NOT EXISTS public.player_wallets (
    player_id UUID PRIMARY KEY REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    coin_balance INT NOT NULL DEFAULT 250 CHECK (coin_balance >= 0),
    gem_balance INT NOT NULL DEFAULT 5 CHECK (gem_balance >= 0),
    hint_balance INT NOT NULL DEFAULT 4 CHECK (hint_balance >= 0),
    lives_balance INT NOT NULL DEFAULT 5 CHECK (lives_balance BETWEEN 0 AND 5),
    last_life_regen_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version INT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS public.wallet_transactions (
    transaction_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    currency TEXT NOT NULL CHECK (currency IN ('COINS','GEMS','HINTS','XP')),
    amount INT NOT NULL,
    transaction_type TEXT NOT NULL,
    reference_id TEXT NOT NULL,
    idempotency_key TEXT NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.item_catalog (
    item_id TEXT PRIMARY KEY,
    item_type TEXT NOT NULL,
    coin_price INT NOT NULL CHECK (coin_price >= 0),
    gem_price INT NOT NULL DEFAULT 0 CHECK (gem_price >= 0),
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb
);

CREATE TABLE IF NOT EXISTS public.player_inventory (
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    item_id TEXT NOT NULL REFERENCES public.item_catalog(item_id),
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity >= 0),
    acquired_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (player_id, item_id)
);

CREATE TABLE IF NOT EXISTS public.life_transactions (
    tx_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    delta INT NOT NULL,
    reason TEXT NOT NULL,
    idempotency_key TEXT NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 4. REWARDS, MISSIONS & ACHIEVEMENTS
CREATE TABLE IF NOT EXISTS public.daily_rewards (
    day_number INT PRIMARY KEY CHECK (day_number BETWEEN 1 AND 7),
    reward_config JSONB NOT NULL
);

CREATE TABLE IF NOT EXISTS public.daily_reward_claims (
    claim_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    claim_date DATE NOT NULL,
    day_number INT NOT NULL CHECK (day_number BETWEEN 1 AND 7),
    claimed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (player_id, claim_date)
);

CREATE TABLE IF NOT EXISTS public.missions (
    mission_id TEXT PRIMARY KEY,
    is_weekly BOOLEAN NOT NULL DEFAULT FALSE,
    target_count INT NOT NULL CHECK (target_count > 0),
    reward_coins INT NOT NULL DEFAULT 0,
    reward_xp INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS public.player_missions (
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    mission_id TEXT NOT NULL REFERENCES public.missions(mission_id),
    period_key TEXT NOT NULL,
    progress INT NOT NULL DEFAULT 0 CHECK (progress >= 0),
    claimed BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (player_id, mission_id, period_key)
);

CREATE TABLE IF NOT EXISTS public.achievement_catalog (
    achievement_id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    target_count INT NOT NULL CHECK (target_count > 0),
    reward_coins INT NOT NULL DEFAULT 0,
    reward_gems INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS public.player_achievements (
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    achievement_id TEXT NOT NULL REFERENCES public.achievement_catalog(achievement_id),
    progress INT NOT NULL DEFAULT 0 CHECK (progress >= 0),
    claimed BOOLEAN NOT NULL DEFAULT FALSE,
    unlocked_at TIMESTAMPTZ,
    PRIMARY KEY (player_id, achievement_id)
);

-- 5. COMPETITION, DAILY CHALLENGES, MONETIZATION & ADMIN
CREATE TABLE IF NOT EXISTS public.daily_challenges (
    challenge_date DATE PRIMARY KEY,
    puzzle_seed BIGINT NOT NULL,
    level_config JSONB NOT NULL
);

CREATE TABLE IF NOT EXISTS public.daily_challenge_attempts (
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    challenge_date DATE NOT NULL REFERENCES public.daily_challenges(challenge_date),
    score INT NOT NULL CHECK (score >= 0),
    time_taken INT NOT NULL CHECK (time_taken >= 0),
    completed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (player_id, challenge_date)
);

CREATE TABLE IF NOT EXISTS public.tournaments (
    tournament_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    starts_at TIMESTAMPTZ NOT NULL,
    ends_at TIMESTAMPTZ NOT NULL,
    status TEXT NOT NULL DEFAULT 'ACTIVE'
);

CREATE TABLE IF NOT EXISTS public.tournament_participants (
    tournament_id UUID NOT NULL REFERENCES public.tournaments(tournament_id) ON DELETE CASCADE,
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    verified_score INT NOT NULL DEFAULT 0 CHECK (verified_score >= 0),
    PRIMARY KEY (tournament_id, player_id)
);

CREATE TABLE IF NOT EXISTS public.leaderboard_snapshots (
    snapshot_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scope TEXT NOT NULL CHECK (scope IN ('GLOBAL','WEEKLY','DAILY','WORLD')),
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    display_name TEXT NOT NULL,
    avatar_emoji TEXT NOT NULL,
    rank_title TEXT NOT NULL,
    score INT NOT NULL CHECK (score >= 0),
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.purchase_records (
    purchase_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    product_id TEXT NOT NULL,
    purchase_token TEXT NOT NULL UNIQUE,
    status TEXT NOT NULL CHECK (status IN ('PENDING','VERIFIED','REFUNDED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.ad_reward_claims (
    claim_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    player_id UUID NOT NULL REFERENCES public.profiles(player_id) ON DELETE CASCADE,
    placement TEXT NOT NULL,
    verification_token TEXT NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.admin_roles (
    user_id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    role TEXT NOT NULL CHECK (role IN ('ADMIN','MODERATOR'))
);

CREATE TABLE IF NOT EXISTS public.game_settings (
    setting_key TEXT PRIMARY KEY,
    setting_value JSONB NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS public.security_audit_logs (
    log_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_id UUID,
    action TEXT NOT NULL,
    details JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- INDEXES
CREATE INDEX IF NOT EXISTS idx_level_attempts_player ON public.level_attempts (player_id, level_id);
CREATE INDEX IF NOT EXISTS idx_wallet_tx_player ON public.wallet_transactions (player_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_leaderboard_scope_score ON public.leaderboard_snapshots (scope, score DESC);

-- ============================================================================
-- ZERO-TRUST ROW LEVEL SECURITY (RLS)
-- Players can READ only their own private records and public leaderboards.
-- Privileged mutations (XP, ranks, wallets, level unlocks, rewards) are
-- exclusively executed by verified Supabase Edge Functions using service role.
-- ============================================================================

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.player_progress ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.player_sessions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.player_wallets ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.wallet_transactions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.player_inventory ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.level_attempts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.level_completions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.daily_reward_claims ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.player_missions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.player_achievements ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.daily_challenge_attempts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.leaderboard_snapshots ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.purchase_records ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.ad_reward_claims ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.admin_roles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.security_audit_logs ENABLE ROW LEVEL SECURITY;

-- Profiles: owner can read & update display name/avatar only
CREATE POLICY "profiles_select_own" ON public.profiles
    FOR SELECT USING (auth.uid() = player_id);

CREATE POLICY "profiles_update_own_identity" ON public.profiles
    FOR UPDATE USING (auth.uid() = player_id)
    WITH CHECK (auth.uid() = player_id);

-- Read-only own progress, wallet, completions, missions, achievements (mutations via Edge Functions only)
CREATE POLICY "progress_select_own" ON public.player_progress
    FOR SELECT USING (auth.uid() = player_id);

CREATE POLICY "wallet_select_own" ON public.player_wallets
    FOR SELECT USING (auth.uid() = player_id);

CREATE POLICY "wallet_tx_select_own" ON public.wallet_transactions
    FOR SELECT USING (auth.uid() = player_id);

CREATE POLICY "completions_select_own" ON public.level_completions
    FOR SELECT USING (auth.uid() = player_id);

CREATE POLICY "missions_select_own" ON public.player_missions
    FOR SELECT USING (auth.uid() = player_id);

CREATE POLICY "achievements_select_own" ON public.player_achievements
    FOR SELECT USING (auth.uid() = player_id);

CREATE POLICY "daily_claims_select_own" ON public.daily_reward_claims
    FOR SELECT USING (auth.uid() = player_id);

-- Public leaderboard read (no private email/PII exposed)
CREATE POLICY "leaderboard_public_read" ON public.leaderboard_snapshots
    FOR SELECT USING (true);
