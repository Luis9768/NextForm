-- V10: Índices críticos de performance para Dashboard, listagens ordenadas e agregações de critérios

CREATE INDEX IF NOT EXISTS idx_evaluations_evaluated_at ON evaluations(evaluated_at DESC);
CREATE INDEX IF NOT EXISTS idx_evaluations_sector_snapshot ON evaluations(analyst_sector_snapshot);
CREATE INDEX IF NOT EXISTS idx_eval_snapshots_eval_fatal ON evaluation_item_snapshots(evaluation_id, fatal_error_snapshot);
CREATE INDEX IF NOT EXISTS idx_users_role_active ON users(role, active);
