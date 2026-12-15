CREATE TABLE IF NOT EXISTS records (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    title       TEXT    NOT NULL,
    category    TEXT    NOT NULL,
    description TEXT,
    province    TEXT,
    tags        TEXT    NOT NULL DEFAULT '[]',
    created_at  TEXT    NOT NULL,
    updated_at  TEXT    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_records_category ON records (category);
CREATE INDEX IF NOT EXISTS idx_records_province ON records (province COLLATE NOCASE);

-- Cultural items shown by the Android and Flutter apps. `data` holds the whole item as JSON,
-- in the apps' own shape; the other columns are copies used for filtering and ordering.
CREATE TABLE IF NOT EXISTS items (
    id          TEXT    PRIMARY KEY COLLATE NOCASE,
    category    TEXT    NOT NULL,
    title       TEXT    NOT NULL,
    khmer_title TEXT,
    featured    INTEGER NOT NULL DEFAULT 0,
    position    INTEGER NOT NULL,
    data        TEXT    NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_items_category ON items (category);
