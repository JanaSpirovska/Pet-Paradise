DO $$
DECLARE
    constraint_row RECORD;
BEGIN
    FOR constraint_row IN
        SELECT conname
        FROM pg_constraint
        WHERE contype = 'c'
          AND conrelid = 'appointment'::regclass
          AND pg_get_constraintdef(oid) ILIKE '%appointment_type%'
    LOOP
        EXECUTE format('ALTER TABLE appointment DROP CONSTRAINT %I', constraint_row.conname);
    END LOOP;
END $$;
