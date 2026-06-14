ALTER TABLE character_prompts DROP CONSTRAINT IF EXISTS character_prompts_character_id_fkey;

ALTER TABLE characters RENAME TO companions;
ALTER TABLE character_prompts RENAME TO companion_prompts;

ALTER TABLE companion_prompts RENAME COLUMN character_id TO companion_id;
ALTER TABLE chats RENAME COLUMN character_id TO companion_id;

ALTER TABLE companion_prompts ADD CONSTRAINT companion_prompts_companion_id_fkey
    FOREIGN KEY (companion_id) REFERENCES companions(id) ON DELETE CASCADE;

DROP INDEX IF EXISTS idx_chats_character_id;
CREATE INDEX idx_chats_companion_id ON chats (companion_id);
