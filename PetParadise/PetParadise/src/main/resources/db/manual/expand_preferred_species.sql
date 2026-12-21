DO $$
DECLARE
    constraint_row RECORD;
BEGIN
    FOR constraint_row IN
        SELECT conname
        FROM pg_constraint
        WHERE contype = 'c'
          AND conrelid = 'customer'::regclass
          AND pg_get_constraintdef(oid) ILIKE '%preferred_species%'
    LOOP
        EXECUTE format('ALTER TABLE customer DROP CONSTRAINT %I', constraint_row.conname);
    END LOOP;
END $$;
